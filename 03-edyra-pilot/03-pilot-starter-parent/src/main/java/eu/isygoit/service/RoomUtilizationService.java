package eu.isygoit.service;

import eu.isygoit.dto.data.RoomUtilizationReportDto;
import eu.isygoit.dto.data.RoomUtilizationRowDto;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.model.Room;
import eu.isygoit.model.RoomAvailabilityPeriod;
import eu.isygoit.model.RoomSchoolYearClosedDate;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolSiteRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class RoomUtilizationService {

    private final RoomRepository roomRepository;
    private final TimeTableSlotRepository slotRepository;
    private final SchoolSiteRepository siteRepository;
    private final SchoolYearRepository schoolYearRepository;

    public RoomUtilizationService(RoomRepository roomRepository,
                                  TimeTableSlotRepository slotRepository,
                                  SchoolSiteRepository siteRepository,
                                  SchoolYearRepository schoolYearRepository) {
        this.roomRepository = roomRepository;
        this.slotRepository = slotRepository;
        this.siteRepository = siteRepository;
        this.schoolYearRepository = schoolYearRepository;
    }

    public RoomUtilizationReportDto report(String tenant, LocalDate from, LocalDate to,
                                           IEnumRoomType.Types type, String site) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid reporting period is required.");
        }
        String siteCode = site == null || site.isBlank() ? null : site.trim();
        if (siteCode != null && siteRepository.countByTenantAndCode(tenant, siteCode) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected school site is unavailable.");
        }

        Map<String, Usage> usageByRoom = new HashMap<>();
        List<SchoolYear> schoolYears = schoolYearRepository.findAllByTenant(tenant).stream()
                .filter(year -> year.getStartDate() != null && year.getEndDate() != null)
                .sorted(Comparator.comparing(SchoolYear::getStartDate))
                .toList();
        for (TimeTableSlot slot : slotRepository.findAllWithTimetableByTenant(tenant)) {
            if (slot == null || !hasText(slot.getRoom())) {
                continue;
            }
            Usage usage = usageByRoom.computeIfAbsent(normalize(slot.getRoom()), ignored -> new Usage());
            if (slot.getStatus() == null) {
                usage.plannedHoursAvailable = false;
                usage.timeUtilizationAvailable = false;
                usage.seatHourUtilizationAvailable = false;
                usage.scheduledNowAvailable = false;
                continue;
            }
            if (slot.getStatus() != IEnumTimeSlotStatus.Types.SCHEDULED) {
                continue;
            }

            TimeTable timetable = slot.getTimeTableRef();
            if (timetable == null) {
                usage.markUnavailable();
                continue;
            }
            boolean active = timetable.getStatus() == IEnumTimetableStatus.Types.ACTIVE;
            boolean draft = timetable.getStatus() == IEnumTimetableStatus.Types.DRAFT;
            if (!active && !draft) {
                if (timetable.getStatus() == null) {
                    usage.markUnavailable();
                }
                continue;
            }
            if (timetable.getStartDate() == null
                    || (timetable.getEndDate() != null
                    && timetable.getStartDate().isAfter(timetable.getEndDate()))) {
                usage.plannedHoursAvailable = false;
                if (active) {
                    usage.timeUtilizationAvailable = false;
                    usage.seatHourUtilizationAvailable = false;
                    usage.scheduledNowAvailable = false;
                }
                continue;
            }
            if (slot.getDayOfWeek() == null || slot.getStartTime() == null
                    || slot.getEndTime() == null || !slot.getStartTime().isBefore(slot.getEndTime())) {
                usage.plannedHoursAvailable = false;
                if (active) {
                    usage.timeUtilizationAvailable = false;
                    usage.seatHourUtilizationAvailable = false;
                    usage.scheduledNowAvailable = false;
                }
                continue;
            }

            if (active) {
                usage.activeSlotsForNow.add(new ActiveSlot(timetable.getStartDate(),
                        timetable.getEndDate(), slot.getDayOfWeek(),
                        slot.getStartTime(), slot.getEndTime()));
            }
            LocalDate effectiveStart = max(from, timetable.getStartDate());
            LocalDate effectiveEnd = min(to, timetable.getEndDate() == null ? to : timetable.getEndDate());
            if (effectiveStart.isAfter(effectiveEnd)) {
                continue;
            }
            long occurrences = countOccurrences(effectiveStart, effectiveEnd, slot.getDayOfWeek());
            if (occurrences > 0) {
                long slotMinutes = ChronoUnit.MINUTES.between(slot.getStartTime(), slot.getEndTime());
                if (active) {
                    usage.activeOccurrences += occurrences;
                    usage.activePlannedMinutes += slotMinutes * occurrences;
                    if (slot.getExpectedHeadcount() == null || slot.getExpectedHeadcount() < 0) {
                        usage.seatHourUtilizationAvailable = false;
                    } else {
                        usage.activeSeatMinutes += slotMinutes * occurrences * slot.getExpectedHeadcount();
                    }
                } else {
                    usage.draftOccurrences += occurrences;
                    usage.draftPlannedMinutes += slotMinutes * occurrences;
                }
            }
        }

        ZonedDateTime now = ZonedDateTime.now();
        List<RoomUtilizationRowDto> rows = new ArrayList<>();
        for (Room room : roomRepository.findScheduleCandidatesByTenant(tenant)) {
            if ((type != null && room.getType() != type)
                    || (siteCode != null && !siteCode.equalsIgnoreCase(room.getSite()))) {
                continue;
            }

            Usage usage = usageByRoom.getOrDefault(normalize(room.getCode()), new Usage());
            Availability availability = calculateAvailability(room, from, to, schoolYears);
            BigDecimal availableHours = toHours(availability.minutes());
            boolean timeRateAvailable = availability.available()
                    && usage.timeUtilizationAvailable && availability.minutes() > 0;
            boolean seatRateAvailable = availability.available()
                    && usage.seatHourUtilizationAvailable && availability.minutes() > 0
                    && room.getCapacity() != null && room.getCapacity() > 0;

            Boolean scheduledNow = null;
            if (usage.scheduledNowAvailable) {
                scheduledNow = scheduledNow(room, usageByRoom, now);
            }

            rows.add(RoomUtilizationRowDto.builder()
                    .roomId(room.getId())
                    .code(room.getCode())
                    .name(room.getName())
                    .type(room.getType())
                    .roomStatus(room.getStatus())
                    .capacity(room.getCapacity())
                    .building(room.getBuilding())
                    .site(room.getSite())
                    .siteName(room.getSiteRef() == null ? null : room.getSiteRef().getName())
                    .equipment(room.getEquipment() == null ? null : List.copyOf(room.getEquipment()))
                    .hasProjector(room.getHasProjector())
                    .hasWhiteboard(room.getHasWhiteboard())
                    .hasWiFi(room.getHasWiFi())
                    .activeOccurrences(usage.activeOccurrences)
                    .activePlannedHours(toHours(usage.activePlannedMinutes))
                    .draftOccurrences(usage.draftOccurrences)
                    .draftPlannedHours(toHours(usage.draftPlannedMinutes))
                    .plannedHoursAvailable(usage.plannedHoursAvailable)
                    .availableHours(availability.available() ? availableHours : null)
                    .availabilityAvailable(availability.available())
                    .activeTimeUtilizationPercent(timeRateAvailable
                            ? percentage(usage.activePlannedMinutes, availability.minutes()) : null)
                    .timeUtilizationAvailable(timeRateAvailable)
                    .activeSeatHourUtilizationPercent(seatRateAvailable
                            ? percentage(usage.activeSeatMinutes,
                            (long) room.getCapacity() * availability.minutes()) : null)
                    .seatHourUtilizationAvailable(seatRateAvailable)
                    .scheduledNow(scheduledNow)
                    .build());
        }

        return RoomUtilizationReportDto.builder()
                .periodStart(from)
                .periodEnd(to)
                .siteFilterAvailable(siteRepository.countByTenant(tenant) > 1)
                .rooms(rows)
                .build();
    }

    private Boolean scheduledNow(Room room, Map<String, Usage> usageByRoom, ZonedDateTime instant) {
        if (room.getSiteRef() == null || !hasText(room.getSiteRef().getTimeZone())) {
            return null;
        }
        try {
            ZoneId zone = ZoneId.of(room.getSiteRef().getTimeZone());
            return usageByRoom.getOrDefault(normalize(room.getCode()), new Usage()).scheduledAt(
                    instant.withZoneSameInstant(zone).toLocalDate(),
                    instant.withZoneSameInstant(zone).toLocalTime());
        } catch (DateTimeException exception) {
            return null;
        }
    }

    private Availability calculateAvailability(Room room, LocalDate from, LocalDate to,
                                               List<SchoolYear> schoolYears) {
        List<RoomAvailabilityPeriod> periods = room.getAvailabilityPeriods();
        List<RoomAvailabilityPeriod> configuredPeriods = periods == null ? List.of() : periods;
        for (RoomAvailabilityPeriod period : configuredPeriods) {
            if (period == null || period.getDayOfWeek() == null || period.getStartTime() == null
                    || period.getEndTime() == null || !period.getStartTime().isBefore(period.getEndTime())
                    || (period.getValidFrom() != null && period.getValidUntil() != null
                    && period.getValidFrom().isAfter(period.getValidUntil()))) {
                return Availability.unavailable();
            }
        }

        long minutes = 0;
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            LocalDate currentDate = date;
            SchoolYear schoolYear = schoolYears.stream()
                    .filter(year -> !currentDate.isBefore(year.getStartDate())
                            && !currentDate.isAfter(year.getEndDate()))
                    .findFirst().orElse(null);
            String yearCode = schoolYear == null ? null : schoolYear.getCode();
            if (isClosed(room, currentDate, yearCode)) {
                continue;
            }
            if (configuredPeriods.isEmpty()) {
                minutes += 24 * 60;
                continue;
            }
            List<RoomAvailabilityPeriod> applicablePeriods = configuredPeriods.stream()
                    .filter(period -> period.getSchoolYear() != null && yearCode != null
                            && period.getSchoolYear().equalsIgnoreCase(yearCode))
                    .toList();
            List<TimeRange> ranges = applicablePeriods.stream()
                    .filter(period -> period.getDayOfWeek() == currentDate.getDayOfWeek())
                    .filter(period -> period.getValidFrom() == null || !currentDate.isBefore(period.getValidFrom()))
                    .filter(period -> period.getValidUntil() == null || !currentDate.isAfter(period.getValidUntil()))
                    .map(period -> new TimeRange(period.getStartTime(), period.getEndTime()))
                    .sorted(Comparator.comparing(TimeRange::start))
                    .toList();
            LocalTime rangeStart = null;
            LocalTime rangeEnd = null;
            for (TimeRange range : ranges) {
                if (rangeStart == null) {
                    rangeStart = range.start();
                    rangeEnd = range.end();
                } else if (!range.start().isAfter(rangeEnd)) {
                    if (range.end().isAfter(rangeEnd)) {
                        rangeEnd = range.end();
                    }
                } else {
                    minutes += ChronoUnit.MINUTES.between(rangeStart, rangeEnd);
                    rangeStart = range.start();
                    rangeEnd = range.end();
                }
            }
            if (rangeStart != null) {
                minutes += ChronoUnit.MINUTES.between(rangeStart, rangeEnd);
            }
        }
        return new Availability(true, minutes);
    }

    private boolean isClosed(Room room, LocalDate date, String schoolYear) {
        List<RoomSchoolYearClosedDate> scopedDates = room.getSchoolYearClosedDates();
        return scopedDates != null && scopedDates.stream()
                .anyMatch(closedDate -> closedDate != null && date.equals(closedDate.getDate())
                        && schoolYear != null && closedDate.getSchoolYear() != null
                        && schoolYear.equalsIgnoreCase(closedDate.getSchoolYear()));
    }

    private long countOccurrences(LocalDate start, LocalDate end, DayOfWeek day) {
        if (start.isAfter(end)) {
            return 0;
        }
        long offset = Math.floorMod(day.getValue() - start.getDayOfWeek().getValue(), 7);
        LocalDate firstOccurrence = start.plusDays(offset);
        if (firstOccurrence.isAfter(end)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(firstOccurrence, end) / 7 + 1;
    }

    private LocalDate max(LocalDate first, LocalDate second) {
        return first.isAfter(second) ? first : second;
    }

    private LocalDate min(LocalDate first, LocalDate second) {
        return first.isBefore(second) ? first : second;
    }

    private BigDecimal toHours(long minutes) {
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal percentage(long numerator, long denominator) {
        return BigDecimal.valueOf(numerator).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private record Availability(boolean available, long minutes) {
        private static Availability unavailable() {
            return new Availability(false, 0);
        }
    }

    private record TimeRange(LocalTime start, LocalTime end) {
    }

    private static class Usage {
        private final List<ActiveSlot> activeSlotsForNow = new ArrayList<>();
        private long activeOccurrences;
        private long activePlannedMinutes;
        private long activeSeatMinutes;
        private long draftOccurrences;
        private long draftPlannedMinutes;
        private boolean plannedHoursAvailable = true;
        private boolean timeUtilizationAvailable = true;
        private boolean seatHourUtilizationAvailable = true;
        private boolean scheduledNowAvailable = true;

        private void markUnavailable() {
            plannedHoursAvailable = false;
            timeUtilizationAvailable = false;
            seatHourUtilizationAvailable = false;
            scheduledNowAvailable = false;
        }

        private boolean scheduledAt(LocalDate date, LocalTime time) {
            return activeSlotsForNow.stream().anyMatch(slot -> slot.day() == date.getDayOfWeek()
                    && !date.isBefore(slot.validFrom())
                    && (slot.validUntil() == null || !date.isAfter(slot.validUntil()))
                    && !time.isBefore(slot.start()) && time.isBefore(slot.end()));
        }
    }

    private record ActiveSlot(LocalDate validFrom, LocalDate validUntil, DayOfWeek day,
                              LocalTime start, LocalTime end) {
    }
}
