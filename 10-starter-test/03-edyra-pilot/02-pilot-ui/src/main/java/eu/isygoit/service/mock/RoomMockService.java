package eu.isygoit.service.mock;

import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.common.CriteriaFieldDto;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.dto.data.RoomAvailabilityPeriodDto;
import eu.isygoit.dto.data.RoomUtilizationReportDto;
import eu.isygoit.dto.data.RoomUtilizationRowDto;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class RoomMockService implements RoomServiceApi {

    private final MockStore store;

    private RoomDto saveInternal(RoomDto d) {
        if (d.getId() == null) {
            d.setId(store.getRoomIdGen().getAndIncrement());
            if (d.getStatus() == null) d.setStatus(IEnumRoomStatus.Types.AVAILABLE);
            store.getRooms().add(d);
        } else {
            store.findRoom(d.getId()).ifPresent(e ->
                    store.getRooms().set(store.getRooms().indexOf(e), d));
        }
        return d;
    }

    // ===== IMappedCrudFetchApi =====
    @Override
    public ResponseEntity<List<RoomMinDto>> findAllList() {
        return MockResponses.listCast(store.getRooms());
    }

    @Override
    public ResponseEntity<List<RoomDto>> findAllListFull() {
        return MockResponses.list(store.getRooms());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RoomMinDto>> findAll(Integer page, Integer size) {
        return MockResponses.paginateCast(store.getRooms(), page, size);
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RoomDto>> findAllFull(Integer page, Integer size) {
        return MockResponses.paginate(store.getRooms(), page, size);
    }

    @Override
    public ResponseEntity<RoomDto> findById(Long id) {
        return store.findRoom(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Long> getCount() {
        return MockResponses.count(store.getRooms().size());
    }

    @Override
    public ResponseEntity<PaginatedResponseDto<RoomDto>> findAllFilteredByCriteria(
            String criteria, Integer page, Integer size) {
        return MockResponses.paginate(store.getRooms(), page, size);
    }

    @Override
    public ResponseEntity<List<CriteriaFieldDto>> getAnnotatedCriteria() {
        return MockResponses.emptyCriteria();
    }

    @Override
    public RoomUtilizationReportDto utilization(LocalDate from, LocalDate to,
                                                IEnumRoomType.Types type, String site) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("A valid reporting period is required.");
        }

        Map<String, Usage> usageByRoom = new HashMap<>();
        Map<String, TimetableDto> timetablesByCode = new HashMap<>();
        for (TimetableDto timetable : store.timetables) {
            if (timetable.getCode() != null) {
                timetablesByCode.put(timetable.getCode(), timetable);
            }
        }
        for (TimetableSlotDto slot : store.timetableSlots) {
            if (slot == null || slot.getRoom() == null || slot.getRoom().isBlank()) {
                continue;
            }
            Usage usage = usageByRoom.computeIfAbsent(normalize(slot.getRoom()), ignored -> new Usage());
            if (slot.getStatus() == null) {
                usage.plannedHoursAvailable = false;
                continue;
            }
            if (slot.getStatus() != IEnumTimeSlotStatus.Types.SCHEDULED) {
                continue;
            }
            TimetableDto timetable = timetablesByCode.get(slot.getTimetable());
            if (timetable == null || timetable.getStatus() == null) {
                usage.plannedHoursAvailable = false;
                continue;
            }
            if (timetable.getStatus() != IEnumTimetableStatus.Types.ACTIVE
                    && timetable.getStatus() != IEnumTimetableStatus.Types.DRAFT) {
                continue;
            }
            boolean active = timetable.getStatus() == IEnumTimetableStatus.Types.ACTIVE;
            if (timetable.getStartDate() == null
                    || (timetable.getEndDate() != null
                    && timetable.getStartDate().isAfter(timetable.getEndDate()))
                    || slot.getDayOfWeek() == null || slot.getStartTime() == null
                    || slot.getEndTime() == null || !slot.getStartTime().isBefore(slot.getEndTime())) {
                usage.plannedHoursAvailable = false;
                continue;
            }
            LocalDate start = from.isAfter(timetable.getStartDate()) ? from : timetable.getStartDate();
            LocalDate end = timetable.getEndDate() == null || to.isBefore(timetable.getEndDate())
                    ? to : timetable.getEndDate();
            long occurrences = countOccurrences(start, end, slot.getDayOfWeek());
            long minutes = ChronoUnit.MINUTES.between(slot.getStartTime(), slot.getEndTime()) * occurrences;
            if (active) {
                usage.activeOccurrences += occurrences;
                usage.activeMinutes += minutes;
            } else {
                usage.draftOccurrences += occurrences;
                usage.draftMinutes += minutes;
            }
        }

        List<RoomUtilizationRowDto> rows = store.getRooms().stream()
                .filter(room -> type == null || room.getType() == type)
                .filter(room -> site == null || (room.getSite() != null
                        && room.getSite().equalsIgnoreCase(site.trim())))
                .map(room -> {
                    Usage usage = usageByRoom.getOrDefault(normalize(room.getCode()), new Usage());
                    long availableMinutes = availableMinutes(room, from, to);
                    return RoomUtilizationRowDto.builder()
                            .roomId(room.getId())
                            .code(room.getCode())
                            .name(room.getName())
                            .type(room.getType())
                            .roomStatus(room.getStatus())
                            .capacity(room.getCapacity())
                            .building(room.getBuilding())
                            .site(room.getSite())
                            .siteName(store.getSchoolSites().stream()
                                    .filter(schoolSite -> Objects.equals(schoolSite.getCode(), room.getSite()))
                                    .map(schoolSite -> schoolSite.getName())
                                    .findFirst().orElse(null))
                            .equipment(room.getEquipment())
                            .hasProjector(room.getHasProjector())
                            .hasWhiteboard(room.getHasWhiteboard())
                            .hasWiFi(room.getHasWiFi())
                            .activeOccurrences(usage.activeOccurrences)
                            .activePlannedHours(toHours(usage.activeMinutes))
                            .draftOccurrences(usage.draftOccurrences)
                            .draftPlannedHours(toHours(usage.draftMinutes))
                            .plannedHoursAvailable(usage.plannedHoursAvailable)
                            .availableHours(availableMinutes >= 0 ? toHours(availableMinutes) : null)
                            .availabilityAvailable(availableMinutes >= 0)
                            .activeTimeUtilizationPercent(availableMinutes > 0 && usage.plannedHoursAvailable
                                    ? percentage(usage.activeMinutes, availableMinutes) : null)
                            .timeUtilizationAvailable(availableMinutes > 0 && usage.plannedHoursAvailable)
                            .seatHourUtilizationAvailable(false)
                            .scheduledNow(null)
                            .build();
                })
                .toList();
        return RoomUtilizationReportDto.builder()
                .periodStart(from)
                .periodEnd(to)
                .siteFilterAvailable(store.getSchoolSites().size() > 1)
                .rooms(rows)
                .build();
    }

    // ===== IMappedCrudPersistApi =====
    @Override
    public ResponseEntity<RoomDto> create(RoomDto object) {
        object.setId(null);
        return MockResponses.created(saveInternal(object));
    }

    @Override
    public ResponseEntity<List<RoomDto>> createBatch(List<RoomDto> objects) {
        List<RoomDto> created = new ArrayList<>();
        for (RoomDto o : objects) {
            o.setId(null);
            created.add(saveInternal(o));
        }
        return MockResponses.created(created);
    }

    @Override
    public ResponseEntity<RoomDto> update(Long id, RoomDto object) {
        object.setId(id);
        return ResponseEntity.ok(saveInternal(object));
    }

    // ===== IMappedCrudDeleteApi =====
    @Override
    public ResponseEntity<?> delete(Long id) {
        store.getRooms().removeIf(r -> Objects.equals(r.getId(), id));
        return MockResponses.noContent();
    }

    @Override
    public ResponseEntity<?> deleteBatch(List<Long> ids) {
        store.getRooms().removeIf(r -> ids.contains(r.getId()));
        return MockResponses.noContent();
    }

    // =====================================================================
    // Domain helpers kept from the original mock
    // =====================================================================

    public RoomDto changeStatus(Long id, IEnumRoomStatus.Types newStatus) {
        RoomDto d = store.findRoom(id)
                .orElseThrow(() -> new NoSuchElementException("Salle non trouvée : " + id));
        d.setStatus(newStatus);
        return saveInternal(d);
    }

    public RoomDto duplicate(Long id) {
        RoomDto src = store.findRoom(id)
                .orElseThrow(() -> new NoSuchElementException("Salle non trouvée : " + id));
        return saveInternal(RoomDto.builder()
                .name(src.getName() + " (copie)")
                .code(src.getCode() + "_copy")
                .type(src.getType())
                .capacity(src.getCapacity())
                .floor(src.getFloor())
                .building(src.getBuilding())
                .description(src.getDescription() + " (copie)")
                .hasProjector(src.getHasProjector())
                .hasWhiteboard(src.getHasWhiteboard())
                .hasWiFi(src.getHasWiFi())
                .status(IEnumRoomStatus.Types.AVAILABLE)
                .build());
    }

    private long countOccurrences(LocalDate start, LocalDate end, DayOfWeek day) {
        if (start.isAfter(end)) {
            return 0;
        }
        long offset = Math.floorMod(day.getValue() - start.getDayOfWeek().getValue(), 7);
        LocalDate firstOccurrence = start.plusDays(offset);
        return firstOccurrence.isAfter(end) ? 0 : ChronoUnit.DAYS.between(firstOccurrence, end) / 7 + 1;
    }

    private BigDecimal toHours(long minutes) {
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private long availableMinutes(RoomDto room, LocalDate from, LocalDate to) {
        List<RoomAvailabilityPeriodDto> periods = room.getAvailabilityPeriods();
        if (periods == null || periods.isEmpty()) {
            long days = ChronoUnit.DAYS.between(from, to) + 1;
            long closedDays = room.getClosedDates() == null ? 0
                    : room.getClosedDates().stream()
                    .filter(date -> date != null && !date.isBefore(from) && !date.isAfter(to))
                    .distinct()
                    .count();
            return Math.max(0, days - closedDays) * 24 * 60;
        }
        for (RoomAvailabilityPeriodDto period : periods) {
            if (period == null || period.getDayOfWeek() == null || period.getStartTime() == null
                    || period.getEndTime() == null || !period.getStartTime().isBefore(period.getEndTime())
                    || (period.getValidFrom() != null && period.getValidUntil() != null
                    && period.getValidFrom().isAfter(period.getValidUntil()))) {
                return -1;
            }
        }

        long minutes = 0;
        List<LocalDate> closedDates = room.getClosedDates() == null ? List.of() : room.getClosedDates();
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            if (closedDates.contains(date)) {
                continue;
            }
            LocalDate currentDate = date;
            List<TimeRange> ranges = periods.stream()
                    .filter(period -> period.getDayOfWeek() == currentDate.getDayOfWeek())
                    .filter(period -> period.getValidFrom() == null
                            || !currentDate.isBefore(period.getValidFrom()))
                    .filter(period -> period.getValidUntil() == null
                            || !currentDate.isAfter(period.getValidUntil()))
                    .map(period -> new TimeRange(period.getStartTime(), period.getEndTime()))
                    .sorted((first, second) -> first.start().compareTo(second.start()))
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
        return minutes;
    }

    private BigDecimal percentage(long numerator, long denominator) {
        return BigDecimal.valueOf(numerator).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(denominator), 2, RoundingMode.HALF_UP);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private record TimeRange(LocalTime start, LocalTime end) {
    }

    private static class Usage {
        private long activeOccurrences;
        private long activeMinutes;
        private long draftOccurrences;
        private long draftMinutes;
        private boolean plannedHoursAvailable = true;
    }
}