package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.dto.data.StudentLookupDto;
import eu.isygoit.dto.data.TeacherCoverRosterDto;
import eu.isygoit.dto.data.TeacherBreakDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherEventDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.dto.data.TeacherScheduleConflictDto;
import eu.isygoit.dto.data.TeacherScheduleConflictOptionsDto;
import eu.isygoit.dto.data.TeacherScheduleConflictRequestDto;
import eu.isygoit.dto.data.TeacherScheduleConflictResultDto;
import eu.isygoit.dto.data.TeacherWeekDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumTeacherAbsenceStatus;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableChangeType;
import eu.isygoit.enums.IEnumTimetableReplacementStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.model.TeacherAbsenceRequest;
import eu.isygoit.model.TimeTableBreak;
import eu.isygoit.model.TimeTableDaySchedule;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.model.TimetableReplacementRequest;
import eu.isygoit.model.TimetableChangeHistory;
import eu.isygoit.model.Room;
import eu.isygoit.model.RoomAvailabilityPeriod;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.repository.CalendarEventRepository;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.TimeTableConfigurationRepository;
import eu.isygoit.repository.TimeTableDayScheduleRepository;
import eu.isygoit.repository.TimeTableRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import eu.isygoit.repository.TeacherAbsenceRequestRepository;
import eu.isygoit.repository.TimetableReplacementRequestRepository;
import eu.isygoit.repository.TimetableChangeHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The signed-in teacher's agenda (US-010): lessons of a day from the published timetables, and own calendar events.
 *
 * <p>Rules:
 * <ul>
 *   <li>only {@code ACTIVE} (published) timetables and {@code SCHEDULED} slots count: drafts and cancelled slots
 *       never appear;</li>
 *   <li>a slot applies on {@code date} when the day of week matches and the date lies within the timetable's
 *       start/end dates (an absent bound is open);</li>
 *   <li>week pattern: {@code DEFAULT} always applies; {@code A}/{@code B} alternate by week, week 1 (the Monday-based
 *       week of the timetable's start date) being {@code A}. Without a start date the pattern cannot be resolved: the
 *       lesson is kept and flagged;</li>
 *   <li>events are those the teacher owns (owner = staff code): participant strings are not interpreted.</li>
 * </ul>
 * The teacher is resolved through {@link TeacherContextService}; nothing is copied.
 */
@Service
@RequiredArgsConstructor
public class TeacherScheduleService {

    static final int NEXT_TEACHING_LOOKAHEAD_DAYS = 14;
    static final int DEFAULT_EVENT_DAYS = 7;
    static final int MAX_EVENT_DAYS = 31;

    private final TeacherContextService teacherContextService;
    private final TimeTableSlotRepository slotRepository;
    private final CalendarEventRepository eventRepository;
    private final TimeTableRepository timetableRepository;
    private final TimetableChangeHistoryRepository changeHistoryRepository;
    private final TimeTableConfigurationRepository configurationRepository;
    private final TimeTableDayScheduleRepository dayScheduleRepository;
    private final RoomRepository roomRepository;
    private final SchoolYearRepository schoolYearRepository;
    private final TeacherAbsenceRequestRepository absenceRepository;
    private final TimetableReplacementRequestRepository replacementRepository;
    private final IStudentService studentService;

    /**
     * @return the day, or empty when the user is not linked to an active teacher
     */
    @Transactional(readOnly = true)
    public Optional<TeacherDayDto> getDay(String tenant, String user, LocalDate date) {
        return linkedTeacher(tenant, user).map(teacher -> {
            List<TimeTableSlot> slots = publishedSlots(tenant, teacher.getTeacherCode());
            List<TeacherAbsenceRequest> absences = absenceRepository.findApprovedForTeacherBetween(
                    tenant, teacher.getTeacherCode(), date, date.plusDays(NEXT_TEACHING_LOOKAHEAD_DAYS),
                    IEnumTeacherAbsenceStatus.Types.APPROVED);
            List<TeacherLessonDto> lessons = applyApprovedCovers(tenant, teacher.getTeacherCode(), date,
                    lessonsOn(slots, date),
                    replacementRepository.findApprovedForTeacherAndDate(tenant, teacher.getTeacherCode(), date,
                            IEnumTimetableReplacementStatus.Types.APPROVED));
            lessons = withoutApprovedAbsence(lessons, date, absences);
            addReplacementHistory(tenant, lessons);
            return TeacherDayDto.builder()
                    .date(date)
                    .lessons(lessons)
                    .breaks(breaksOn(tenant, slots, date))
                    .nextTeachingDate(lessons.isEmpty() ? nextTeachingDate(slots, date, absences) : null)
                    .timetableUpdatePending(hasDraftUpdate(tenant, slots))
                    .generatedAt(LocalDateTime.now())
                    .build();
        });
    }

    @Transactional(readOnly = true)
    public boolean teachesClass(String tenant, String user, String classCode) {
        if (!hasText(classCode)) {
            return false;
        }
        return linkedTeacher(tenant, user)
                .map(teacher -> publishedSlots(tenant, teacher.getTeacherCode()).stream()
                        .anyMatch(slot -> sameCode(classCode, slot.getTimeTableRef().getSchoolClass())))
                .orElse(false);
    }

    /**
     * @return the published week containing {@code date}, or empty when the user is not linked to an active teacher
     */
    @Transactional(readOnly = true)
    public Optional<TeacherWeekDto> getWeek(String tenant, String user, LocalDate date) {
        return linkedTeacher(tenant, user).map(teacher -> {
            LocalDate from = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate to = from.plusDays(6);
            List<TimeTableSlot> slots = publishedSlots(tenant, teacher.getTeacherCode());
            List<TimetableReplacementRequest> covers = replacementRepository.findApprovedForTeacherBetween(
                    tenant, teacher.getTeacherCode(), from, to,
                    IEnumTimetableReplacementStatus.Types.APPROVED);
            List<TeacherAbsenceRequest> absences = absenceRepository.findApprovedForTeacherBetween(
                    tenant, teacher.getTeacherCode(), from, to, IEnumTeacherAbsenceStatus.Types.APPROVED);
            List<TeacherDayDto> days = new java.util.ArrayList<>(7);
            for (int offset = 0; offset < 7; offset++) {
                LocalDate dayDate = from.plusDays(offset);
                List<TeacherLessonDto> lessons = applyApprovedCovers(tenant, teacher.getTeacherCode(), dayDate,
                        lessonsOn(slots, dayDate), covers);
                lessons = withoutApprovedAbsence(lessons, dayDate, absences);
                days.add(TeacherDayDto.builder()
                        .date(dayDate)
                        .lessons(lessons)
                        .breaks(breaksOn(tenant, slots, dayDate))
                        .build());
            }
            addReplacementHistory(tenant, days.stream()
                    .flatMap(day -> day.getLessons().stream())
                    .toList());
            return TeacherWeekDto.builder()
                    .from(from)
                    .to(to)
                    .days(days)
                    .timetableUpdatePending(hasDraftUpdate(tenant, slots))
                    .generatedAt(LocalDateTime.now())
                    .build();
        });
    }

    @Transactional(readOnly = true)
    public Optional<TeacherCoverRosterDto> getCoverRoster(String tenant, String user, Long slotId, LocalDate date) {
        if (slotId == null || date == null) {
            return Optional.empty();
        }
        return linkedTeacher(tenant, user)
                .filter(teacher -> absenceRepository.findApprovedForTeacherAndDate(tenant,
                        teacher.getTeacherCode(), date, IEnumTeacherAbsenceStatus.Types.APPROVED).isEmpty())
                .flatMap(teacher -> replacementRepository.findApprovedCover(
                        tenant, teacher.getTeacherCode(), slotId, date,
                        IEnumTimetableReplacementStatus.Types.APPROVED)
                .flatMap(request -> slotRepository.findForCover(tenant, request.getTimetableCode(), slotId,
                        IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED)
                        .filter(slot -> !lessonsOn(List.of(slot), date).isEmpty())
                        .filter(slot -> rosterAccessOpen(date, slot.getEndTime()))
                        .filter(slot -> slot.getTimeTableRef().getSchoolClassRef() != null)
                        .filter(slot -> hasText(slot.getTimeTableRef().getSchoolClass()))
                        .map(slot -> {
                            String classCode = slot.getTimeTableRef().getSchoolClass();
                            List<StudentLookupDto> students = studentService.lookupByClasses(tenant,
                                    List.of(classCode));
                            return TeacherCoverRosterDto.builder()
                                    .slotId(slotId)
                                    .date(date)
                                    .classCode(classCode)
                                    .className(slot.getTimeTableRef().getSchoolClassRef().getName())
                                    .subjectName(slot.getSubjectRef() == null
                                            ? slot.getSubject() : slot.getSubjectRef().getName())
                                    .roomName(roomName(tenant, request.getNewRoom()))
                                    .startTime(slot.getStartTime())
                                    .endTime(slot.getEndTime())
                                    .students(students)
                                    .build();
                        })));
    }

    @Transactional(readOnly = true)
    public Optional<TeacherLessonDto> getCoverPlanLesson(String tenant, String user, Long slotId, LocalDate date) {
        if (slotId == null || date == null) {
            return Optional.empty();
        }
        return linkedTeacher(tenant, user)
                .filter(teacher -> absenceRepository.findApprovedForTeacherAndDate(tenant,
                        teacher.getTeacherCode(), date, IEnumTeacherAbsenceStatus.Types.APPROVED).isEmpty())
                .flatMap(teacher -> replacementRepository
                .findApprovedForTeacherAndDate(tenant, teacher.getTeacherCode(), date,
                        IEnumTimetableReplacementStatus.Types.APPROVED).stream()
                .filter(request -> slotId.equals(request.getSlotId()))
                .filter(request -> sameCode(request.getPreviousTeacher(), teacher.getTeacherCode()))
                .findFirst()
                .flatMap(request -> slotRepository.findForCover(tenant, request.getTimetableCode(), slotId,
                                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED)
                        .filter(slot -> sameCode(slot.getTeacher(), teacher.getTeacherCode()))
                        .filter(slot -> !lessonsOn(List.of(slot), date).isEmpty())
                        .map(slot -> toLesson(slot, date))));
    }

    private List<TeacherLessonDto> applyApprovedCovers(String tenant, String teacherCode, LocalDate date,
                                                       List<TeacherLessonDto> lessons,
                                                       List<TimetableReplacementRequest> requests) {
        List<TeacherLessonDto> result = new ArrayList<>(lessons);
        for (TimetableReplacementRequest request : requests) {
            if (!date.equals(request.getReplacementDate())) {
                continue;
            }
            if (sameCode(request.getPreviousTeacher(), teacherCode)) {
                result.removeIf(lesson -> request.getSlotId().equals(lesson.getSlotId())
                        && sameCode(request.getTimetableCode(), lesson.getTimetableCode()));
            }
            if (!sameCode(request.getNewTeacher(), teacherCode)) {
                continue;
            }
            TimeTableSlot slot = slotRepository.findForCover(tenant, request.getTimetableCode(),
                    request.getSlotId(), IEnumTimetableStatus.Types.ACTIVE,
                    IEnumTimeSlotStatus.Types.SCHEDULED).orElse(null);
            if (slot == null) {
                continue;
            }
            TeacherLessonDto coverLesson = toLesson(slot, date);
            if (coverLesson == null) {
                continue;
            }
            coverLesson.setRoomCode(request.getNewRoom());
            coverLesson.setRoomName(roomName(tenant, request.getNewRoom()));
            coverLesson.setCoverLesson(true);
            coverLesson.setCoverForTeacher(hasText(slot.getOwner())
                    ? slot.getOwner() : request.getPreviousTeacher());
            coverLesson.setCoverWork(request.getCoverWork());
            result.add(coverLesson);
        }
        return result.stream()
                .sorted(Comparator.comparing(TeacherLessonDto::getStartTime)
                        .thenComparing(TeacherLessonDto::getEndTime))
                .toList();
    }

    private static List<TeacherLessonDto> withoutApprovedAbsence(List<TeacherLessonDto> lessons, LocalDate date,
                                                                  List<TeacherAbsenceRequest> absences) {
        boolean absent = absences.stream().anyMatch(request ->
                !date.isBefore(request.getDateFrom()) && !date.isAfter(request.getDateUntil()));
        return absent ? List.of() : lessons;
    }

    private static LocalDate nextTeachingDate(List<TimeTableSlot> slots, LocalDate after,
                                              List<TeacherAbsenceRequest> absences) {
        for (int i = 1; i <= NEXT_TEACHING_LOOKAHEAD_DAYS; i++) {
            LocalDate candidate = after.plusDays(i);
            boolean absent = absences.stream().anyMatch(request ->
                    !candidate.isBefore(request.getDateFrom()) && !candidate.isAfter(request.getDateUntil()));
            if (!absent && !lessonsOn(slots, candidate).isEmpty()) {
                return candidate;
            }
        }
        return null;
    }

    private String roomName(String tenant, String roomCode) {
        if (!hasText(roomCode)) {
            return roomCode;
        }
        return roomRepository.findScheduleCandidatesByTenant(tenant).stream()
                .filter(room -> sameCode(room.getCode(), roomCode))
                .map(Room::getName)
                .findFirst()
                .orElse(roomCode);
    }

    private static boolean rosterAccessOpen(LocalDate date, LocalTime endTime) {
        LocalDate today = LocalDate.now();
        return !date.isBefore(today)
                && (!date.equals(today) || endTime == null || !LocalTime.now().isAfter(endTime));
    }

    private List<TimeTableSlot> publishedSlots(String tenant, String teacherCode) {
        return slotRepository.findForTeacher(tenant, teacherCode,
                    IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED);
    }

    private boolean hasDraftUpdate(String tenant, List<TimeTableSlot> publishedSlots) {
        List<String> classes = publishedSlots.stream()
                .map(TimeTableSlot::getTimeTableRef)
                .filter(java.util.Objects::nonNull)
                .map(TimeTable::getSchoolClass)
                .filter(code -> code != null && !code.isBlank())
                .distinct()
                .toList();
        return !classes.isEmpty() && timetableRepository.countDraftsForClasses(tenant, classes) > 0;
    }

    private void addReplacementHistory(String tenant, List<TeacherLessonDto> lessons) {
        Map<String, Map<Long, TimetableChangeHistory>> historyByTimetable = new LinkedHashMap<>();
        for (String timetableCode : lessons.stream()
                .map(TeacherLessonDto::getTimetableCode)
                .filter(code -> code != null && !code.isBlank())
                .distinct()
                .toList()) {
            Map<Long, TimetableChangeHistory> bySlot = new LinkedHashMap<>();
            changeHistoryRepository.findByTenantAndTimetableCode(tenant, timetableCode).stream()
                    .filter(history -> history.getChangeType()
                            == IEnumTimetableChangeType.Types.REPLACEMENT_APPROVED)
                    .filter(history -> history.getSlotId() != null)
                    .forEach(history -> bySlot.putIfAbsent(history.getSlotId(), history));
            historyByTimetable.put(timetableCode, bySlot);
        }
        for (TeacherLessonDto lesson : lessons) {
            TimetableChangeHistory history = historyByTimetable
                    .getOrDefault(lesson.getTimetableCode(), Map.of())
                    .get(lesson.getSlotId());
            if (history != null) {
                lesson.setChanged(true);
                lesson.setPreviousTeacher(history.getPreviousTeacher());
                lesson.setPreviousRoom(history.getPreviousRoom());
                lesson.setChangedAt(history.getChangedAt());
            }
        }
    }

    private List<TeacherBreakDto> breaksOn(String tenant, List<TimeTableSlot> slots, LocalDate date) {
        Map<String, Set<String>> patternsBySchoolYear = new LinkedHashMap<>();
        for (TimeTableSlot slot : slots) {
            if (slot.getDayOfWeek() != date.getDayOfWeek()
                    || slot.getTimeTableRef() == null
                    || slot.getTimeTableRef().getSchoolClassRef() == null) {
                continue;
            }
            TeacherLessonDto lesson = toLesson(slot, date);
            if (lesson == null) {
                continue;
            }
            String schoolYear = slot.getTimeTableRef().getSchoolClassRef().getSchoolYear();
            if (schoolYear == null || schoolYear.isBlank()) {
                continue;
            }
            Set<String> patterns = patternsBySchoolYear.computeIfAbsent(schoolYear, key -> new LinkedHashSet<>());
            if (lesson.isWeekPatternResolved()) {
                patterns.add(lesson.getWeekPattern());
            } else {
                patterns.addAll(Set.of("A", "B"));
            }
        }

        Map<String, TeacherBreakDto> breaks = new LinkedHashMap<>();
        patternsBySchoolYear.forEach((schoolYear, patterns) ->
                configurationRepository.findSchoolWideByScope(tenant, schoolYear).ifPresent(configuration ->
                        dayScheduleRepository.findAllForConfiguration(tenant, configuration.getCode()).stream()
                                .filter(schedule -> Boolean.TRUE.equals(schedule.getActive()))
                                .filter(schedule -> schedule.getDayOfWeek() == date.getDayOfWeek())
                                .filter(schedule -> "DEFAULT".equalsIgnoreCase(schedule.getWeekPattern())
                                        || patterns.contains(schedule.getWeekPattern()))
                                .flatMap(schedule -> (schedule.getBreaks() == null
                                        ? List.<TimeTableBreak>of() : schedule.getBreaks()).stream())
                                .filter(dayBreak -> dayBreak.getStartTime() != null && dayBreak.getEndTime() != null)
                                .forEach(dayBreak -> {
                                    String key = dayBreak.getStartTime() + ":" + dayBreak.getEndTime()
                                            + ":" + dayBreak.getType();
                                    breaks.putIfAbsent(key, TeacherBreakDto.builder()
                                            .date(date)
                                            .startTime(dayBreak.getStartTime())
                                            .endTime(dayBreak.getEndTime())
                                            .type(dayBreak.getType() == null
                                                    ? "OTHER" : dayBreak.getType().name())
                                            .build());
                                })));
        return breaks.values().stream()
                .sorted(Comparator.comparing(TeacherBreakDto::getStartTime))
                .toList();
    }

    /**
     * @return the events, or empty when the user is not linked to an active teacher
     */
    @Transactional(readOnly = true)
    public Optional<TeacherEventsDto> getEvents(String tenant, String user, LocalDate from, Integer days) {
        return linkedTeacher(tenant, user).map(teacher -> {
            int span = days == null ? DEFAULT_EVENT_DAYS : Math.max(1, Math.min(MAX_EVENT_DAYS, days));
            LocalDate to = from.plusDays(span - 1L);
            List<TeacherEventDto> events = eventRepository
                    .findOwnedBetween(tenant, teacher.getStaffCode(), from.atStartOfDay(), to.plusDays(1).atStartOfDay())
                    .stream()
                    .map(TeacherScheduleService::toDto)
                    .toList();
            return TeacherEventsDto.builder().from(from).to(to).events(events).generatedAt(LocalDateTime.now()).build();
        });
    }

    @Transactional(readOnly = true)
    public Optional<TeacherScheduleConflictOptionsDto> getConflictOptions(String tenant, String user) {
        return linkedTeacher(tenant, user).map(teacher -> {
            Map<String, TeacherScheduleConflictOptionsDto.Option> classes = new LinkedHashMap<>();
            publishedSlots(tenant, teacher.getTeacherCode()).stream()
                    .map(TimeTableSlot::getTimeTableRef)
                    .filter(java.util.Objects::nonNull)
                    .filter(timetable -> hasText(timetable.getSchoolClass()))
                    .forEach(timetable -> classes.putIfAbsent(
                            timetable.getSchoolClass().toLowerCase(java.util.Locale.ROOT),
                            TeacherScheduleConflictOptionsDto.Option.builder()
                                    .code(timetable.getSchoolClass())
                                    .name(timetable.getSchoolClassRef() == null
                                            ? timetable.getSchoolClass()
                                            : timetable.getSchoolClassRef().getName())
                                    .build()));
            List<TeacherScheduleConflictOptionsDto.Option> roomOptions =
                    roomRepository.findScheduleCandidatesByTenant(tenant).stream()
                            .filter(room -> room.getStatus() == IEnumRoomStatus.Types.AVAILABLE)
                            .map(room -> TeacherScheduleConflictOptionsDto.Option.builder()
                                    .code(room.getCode())
                                    .name(room.getName())
                                    .build())
                            .sorted(Comparator.comparing(TeacherScheduleConflictOptionsDto.Option::getName,
                                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                            .toList();
            return TeacherScheduleConflictOptionsDto.builder()
                    .classes(classes.values().stream()
                            .sorted(Comparator.comparing(TeacherScheduleConflictOptionsDto.Option::getName,
                                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                            .toList())
                    .rooms(roomOptions)
                    .build();
        });
    }

    @Transactional(readOnly = true)
    public Optional<TeacherScheduleConflictResultDto> checkConflicts(
            String tenant, String user, TeacherScheduleConflictRequestDto request) {
        validateConflictRequest(request);
        LocalDate date = request.getDate();
        LocalDateTime candidateStart = LocalDateTime.of(date, request.getStartTime());
        LocalDateTime candidateEnd = LocalDateTime.of(date, request.getEndTime());

        return linkedTeacher(tenant, user).map(teacher -> {
            List<TeacherScheduleConflictDto> conflicts = new ArrayList<>();
            List<TimeTableSlot> teacherSlots = publishedSlots(tenant, teacher.getTeacherCode());
            if (request.getCategory() == IEnumEventCategory.Types.EXAM
                    && teacherSlots.stream()
                    .map(TimeTableSlot::getTimeTableRef)
                    .filter(java.util.Objects::nonNull)
                    .map(TimeTable::getSchoolClass)
                    .noneMatch(classCode -> sameCode(classCode, request.getClassCode()))) {
                throw new IllegalArgumentException("The selected class is not assigned to this teacher.");
            }
            List<TeacherLessonDto> teacherLessons = lessonsOn(teacherSlots, date);
            for (TeacherLessonDto lesson : teacherLessons) {
                if (overlaps(request.getStartTime(), request.getEndTime(),
                        lesson.getStartTime(), lesson.getEndTime())) {
                    conflicts.add(conflict("TEACHER_TIMETABLE", false, teacher.getTeacherCode(),
                            lesson.getClassCode(), lesson.getStartTime(), lesson.getEndTime()));
                }
            }

            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
            List<CalendarEvent> dayEvents = eventRepository.findRelevantForDailyBrief(tenant, dayStart, dayEnd);
            for (CalendarEvent event : dayEvents) {
                if (sameCode(event.getOwner(), teacher.getStaffCode())
                        && eventOverlaps(event, date, candidateStart, candidateEnd)) {
                    conflicts.add(conflict("TEACHER_EVENT", false, eventOwner(event),
                            event.getTitle(), eventStart(event, date), eventEnd(event, date)));
                }
            }

            int existingDailyAssessments = 0;
            Integer maxDailyAssessments = null;
            if (request.getCategory() == IEnumEventCategory.Types.EXAM
                    && hasText(request.getClassCode())) {
                List<CalendarEvent> classExams = dayEvents.stream()
                        .filter(event -> event.getCategory() == IEnumEventCategory.Types.EXAM)
                        .filter(event -> sameCode(event.getClassCode(), request.getClassCode()))
                        .filter(event -> eventOccursOn(event, date))
                        .toList();
                existingDailyAssessments = classExams.size();
                classExams.forEach(event -> conflicts.add(conflict("CLASS_EXAM_SAME_DAY", false,
                        eventOwner(event), event.getTitle(), eventStart(event, date), eventEnd(event, date))));

                String schoolYear = schoolYearRepository.findAllByTenant(tenant).stream()
                        .filter(year -> year.getStartDate() != null && !date.isBefore(year.getStartDate()))
                        .filter(year -> year.getEndDate() == null || !date.isAfter(year.getEndDate()))
                        .map(SchoolYear::getCode)
                        .findFirst().orElse(null);
                if (schoolYear != null) {
                    maxDailyAssessments = configurationRepository.findSchoolWideByScope(tenant, schoolYear)
                            .map(configuration -> configuration.getMaxDailyAssessments())
                            .orElse(null);
                }
                if (maxDailyAssessments != null && existingDailyAssessments + 1 > maxDailyAssessments) {
                    conflicts.add(conflict("DAILY_ASSESSMENT_LIMIT", false, null,
                            existingDailyAssessments + 1 + "/" + maxDailyAssessments, null, null));
                }
            }

            if (hasText(request.getRoomCode())) {
                Room room = roomRepository.findByTenantAndCode(tenant, request.getRoomCode()).orElse(null);
                if (room == null || !roomAvailable(room, date, request.getStartTime(), request.getEndTime(), tenant)) {
                    conflicts.add(conflict("ROOM_UNAVAILABLE", true, request.getRoomCode(),
                            request.getRoomCode(), null, null));
                } else {
                    slotRepository.findAllWithTimetableByTenantAndStatus(
                                    tenant, IEnumTimeSlotStatus.Types.SCHEDULED).stream()
                            .filter(slot -> sameCode(slot.getRoom(), room.getCode()))
                            .filter(slot -> slotAppliesOn(slot, date))
                            .filter(slot -> overlaps(request.getStartTime(), request.getEndTime(),
                                    slot.getStartTime(), slot.getEndTime()))
                            .forEach(slot -> conflicts.add(conflict("ROOM_OCCUPIED_TIMETABLE", true,
                                    slot.getTeacher(), slot.getTitle(), slot.getStartTime(), slot.getEndTime())));

                    dayEvents.stream()
                            .filter(event -> sameCode(event.getRoomCode(), room.getCode()))
                            .filter(event -> eventOverlaps(event, date, candidateStart, candidateEnd))
                            .forEach(event -> conflicts.add(conflict("ROOM_OCCUPIED_EVENT", true,
                                    eventOwner(event), event.getTitle(), eventStart(event, date),
                                    eventEnd(event, date))));
                }
            }

            conflicts.sort(Comparator.comparing(TeacherScheduleConflictDto::isBlocking).reversed()
                    .thenComparing(TeacherScheduleConflictDto::getStartTime,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(TeacherScheduleConflictDto::getCode));
            boolean noConflicts = conflicts.isEmpty();
            boolean canProceed = conflicts.stream().noneMatch(TeacherScheduleConflictDto::isBlocking);
            return TeacherScheduleConflictResultDto.builder()
                    .date(date)
                    .startTime(request.getStartTime())
                    .endTime(request.getEndTime())
                    .existingDailyAssessments(existingDailyAssessments)
                    .maxDailyAssessments(maxDailyAssessments)
                    .noConflicts(noConflicts)
                    .canProceed(canProceed)
                    .conflicts(conflicts)
                    .build();
        });
    }

    private static void validateConflictRequest(TeacherScheduleConflictRequestDto request) {
        if (request == null || request.getDate() == null || request.getStartTime() == null
                || request.getEndTime() == null || request.getCategory() == null
                || !request.getStartTime().isBefore(request.getEndTime())) {
            throw new IllegalArgumentException("A valid date, category, and increasing time range are required.");
        }
        if (request.getCategory() == IEnumEventCategory.Types.EXAM
                && (!hasText(request.getClassCode()) || !hasText(request.getRoomCode()))) {
            throw new IllegalArgumentException("An exam conflict check requires a class and room.");
        }
    }

    private boolean roomAvailable(Room room, LocalDate date, LocalTime start, LocalTime end, String tenant) {
        if (room.getStatus() != IEnumRoomStatus.Types.AVAILABLE
                || (room.getClosedDates() != null && room.getClosedDates().contains(date))) {
            return false;
        }
        List<SchoolYear> years = schoolYearRepository.findAllByTenant(tenant);
        SchoolYear schoolYear = years.stream()
                .filter(year -> year.getStartDate() != null && !date.isBefore(year.getStartDate()))
                .filter(year -> year.getEndDate() == null || !date.isAfter(year.getEndDate()))
                .findFirst().orElse(null);
        if (room.getSchoolYearClosedDates() != null && room.getSchoolYearClosedDates().stream()
                .anyMatch(closed -> closed != null && date.equals(closed.getDate())
                        && schoolYear != null && sameCode(closed.getSchoolYear(), schoolYear.getCode()))) {
            return false;
        }

        List<RoomAvailabilityPeriod> periods = room.getAvailabilityPeriods();
        if (periods == null || periods.isEmpty()) {
            return true;
        }
        if (schoolYear == null) {
            return false;
        }
        List<RoomAvailabilityPeriod> applicable = periods.stream()
                .filter(period -> period != null && period.getDayOfWeek() == date.getDayOfWeek())
                .filter(period -> sameCode(period.getSchoolYear(), schoolYear.getCode()))
                .filter(period -> period.getValidFrom() == null || !date.isBefore(period.getValidFrom()))
                .filter(period -> period.getValidUntil() == null || !date.isAfter(period.getValidUntil()))
                .filter(period -> period.getStartTime() != null && period.getEndTime() != null
                        && period.getStartTime().isBefore(period.getEndTime()))
                .sorted(Comparator.comparing(RoomAvailabilityPeriod::getStartTime))
                .toList();
        LocalTime rangeStart = null;
        LocalTime rangeEnd = null;
        for (RoomAvailabilityPeriod period : applicable) {
            if (rangeStart == null) {
                rangeStart = period.getStartTime();
                rangeEnd = period.getEndTime();
            } else if (!period.getStartTime().isAfter(rangeEnd)) {
                if (period.getEndTime().isAfter(rangeEnd)) {
                    rangeEnd = period.getEndTime();
                }
            } else {
                if (within(start, end, rangeStart, rangeEnd)) {
                    return true;
                }
                rangeStart = period.getStartTime();
                rangeEnd = period.getEndTime();
            }
        }
        return rangeStart != null && within(start, end, rangeStart, rangeEnd);
    }

    private static boolean slotAppliesOn(TimeTableSlot slot, LocalDate date) {
        if (slot.getStatus() != IEnumTimeSlotStatus.Types.SCHEDULED
                || slot.getDayOfWeek() != date.getDayOfWeek()
                || slot.getStartTime() == null || slot.getEndTime() == null
                || !slot.getStartTime().isBefore(slot.getEndTime())
                || slot.getTimeTableRef() == null
                || slot.getTimeTableRef().getStatus() != IEnumTimetableStatus.Types.ACTIVE
                || !withinTimetable(slot.getTimeTableRef(), date)) {
            return false;
        }
        return toLesson(slot, date) != null;
    }

    private static boolean eventOverlaps(CalendarEvent event, LocalDate date,
                                         LocalDateTime candidateStart, LocalDateTime candidateEnd) {
        if (event.getStartTime() == null) {
            return false;
        }
        if (Boolean.TRUE.equals(event.getAllDay())) {
            return eventOccursOn(event, date);
        }
        if (event.getEndTime() == null) {
            return event.getStartTime().toLocalDate().equals(date);
        }
        return event.getStartTime().isBefore(candidateEnd) && event.getEndTime().isAfter(candidateStart);
    }

    private static boolean eventOccursOn(CalendarEvent event, LocalDate date) {
        if (event.getStartTime() == null) {
            return false;
        }
        LocalDate start = event.getStartTime().toLocalDate();
        LocalDate end = event.getEndTime() == null ? start : event.getEndTime().toLocalDate();
        return !date.isBefore(start) && !date.isAfter(end);
    }

    private static LocalTime eventStart(CalendarEvent event, LocalDate date) {
        return event.getStartTime() == null || !event.getStartTime().toLocalDate().equals(date)
                ? null : event.getStartTime().toLocalTime();
    }

    private static LocalTime eventEnd(CalendarEvent event, LocalDate date) {
        return event.getEndTime() == null || !event.getEndTime().toLocalDate().equals(date)
                ? null : event.getEndTime().toLocalTime();
    }

    private static boolean overlaps(LocalTime candidateStart, LocalTime candidateEnd,
                                    LocalTime existingStart, LocalTime existingEnd) {
        return existingStart != null && existingEnd != null
                && candidateStart.isBefore(existingEnd) && candidateEnd.isAfter(existingStart);
    }

    private static boolean within(LocalTime start, LocalTime end, LocalTime rangeStart, LocalTime rangeEnd) {
        return !start.isBefore(rangeStart) && !end.isAfter(rangeEnd);
    }

    private static TeacherScheduleConflictDto conflict(String code, boolean blocking, String owner,
                                                       String description, LocalTime start, LocalTime end) {
        return TeacherScheduleConflictDto.builder()
                .code(code)
                .blocking(blocking)
                .owner(owner)
                .description(description)
                .startTime(start)
                .endTime(end)
                .build();
    }

    private static String eventOwner(CalendarEvent event) {
        return hasText(event.getOwner()) ? event.getOwner() : null;
    }

    private static boolean sameCode(String first, String second) {
        return first != null && second != null && first.trim().equalsIgnoreCase(second.trim());
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private Optional<TeacherContextDto> linkedTeacher(String tenant, String user) {
        TeacherContextDto context = teacherContextService.resolve(tenant, user);
        return context.getStatus() == IEnumTeacherLinkStatus.Types.LINKED ? Optional.of(context) : Optional.empty();
    }

    // ------------------------------------------------------------------ pure rules (unit tested)

    static List<TeacherLessonDto> lessonsOn(List<TimeTableSlot> slots, LocalDate date) {
        return slots.stream()
                .filter(slot -> slot.getDayOfWeek() == date.getDayOfWeek())
                .filter(slot -> slot.getTimeTableRef() != null && withinTimetable(slot.getTimeTableRef(), date))
                .filter(slot -> slot.getStartTime() != null && slot.getEndTime() != null)
                .map(slot -> toLesson(slot, date))
                .filter(java.util.Objects::nonNull)
                .sorted(Comparator.comparing(TeacherLessonDto::getStartTime)
                        .thenComparing(TeacherLessonDto::getEndTime))
                .toList();
    }

    static LocalDate nextTeachingDate(List<TimeTableSlot> slots, LocalDate after) {
        for (int i = 1; i <= NEXT_TEACHING_LOOKAHEAD_DAYS; i++) {
            LocalDate candidate = after.plusDays(i);
            if (!lessonsOn(slots, candidate).isEmpty()) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean withinTimetable(TimeTable timetable, LocalDate date) {
        return (timetable.getStartDate() == null || !date.isBefore(timetable.getStartDate()))
                && (timetable.getEndDate() == null || !date.isAfter(timetable.getEndDate()));
    }

    /** {@code null} when the slot does not apply on {@code date} (the other week of an A/B pattern). */
    private static TeacherLessonDto toLesson(TimeTableSlot slot, LocalDate date) {
        String pattern = slot.getWeekPattern() == null || slot.getWeekPattern().isBlank()
                ? "DEFAULT" : slot.getWeekPattern().trim().toUpperCase();
        boolean resolved = true;
        if (!"DEFAULT".equals(pattern)) {
            LocalDate anchor = slot.getTimeTableRef().getStartDate();
            if (anchor == null) {
                resolved = false;
            } else {
                boolean weekA = weekIndex(anchor, date) % 2 == 0;
                if (("A".equals(pattern) && !weekA) || ("B".equals(pattern) && weekA)) {
                    return null;
                }
            }
        }
        TimeTable timetable = slot.getTimeTableRef();
        return TeacherLessonDto.builder()
                .slotId(slot.getId())
                .timetableCode(timetable.getCode())
                .classCode(timetable.getSchoolClass())
                .className(timetable.getSchoolClassRef() == null ? null : timetable.getSchoolClassRef().getName())
                .subjectCode(slot.getSubject())
                .subjectName(slot.getSubjectRef() == null ? null : slot.getSubjectRef().getName())
                .roomCode(slot.getRoom())
                .roomName(slot.getRoomRef() == null ? null : slot.getRoomRef().getName())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .weekPattern(pattern)
                .weekPatternResolved(resolved)
                .build();
    }

    /** Whole Monday-based weeks between the week of {@code anchor} and the week of {@code date}. */
    static long weekIndex(LocalDate anchor, LocalDate date) {
        LocalDate anchorMonday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate dateMonday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return ChronoUnit.WEEKS.between(anchorMonday, dateMonday);
    }

    private static TeacherEventDto toDto(CalendarEvent event) {
        return TeacherEventDto.builder()
                .code(event.getCode())
                .title(event.getTitle())
                .category(event.getCategory())
                .startTime(event.getStartTime())
                .endTime(event.getEndTime())
                .allDay(Boolean.TRUE.equals(event.getAllDay()))
                .location(event.getLocation())
                .classCode(event.getClassCode())
                .roomCode(event.getRoomCode())
                .recurring(event.getRecurrenceRule() != null && !event.getRecurrenceRule().isBlank())
                .build();
    }
}
