package eu.isygoit.service;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Constraint;
import eu.isygoit.dto.request.ConstraintScope;
import eu.isygoit.dto.request.Horizon;
import eu.isygoit.dto.request.PlanningMeta;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.ResourceRequirement;
import eu.isygoit.dto.request.ResourceSelector;
import eu.isygoit.dto.request.Slot;
import eu.isygoit.dto.request.SolverOptions;
import eu.isygoit.dto.request.Task;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.model.Room;
import eu.isygoit.model.RoomAvailabilityPeriod;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.TeacherDatedUnavailability;
import eu.isygoit.model.TeacherPlanningProfile;
import eu.isygoit.model.TeacherWeeklyTimeRule;
import eu.isygoit.model.TeacherWorkingDay;
import eu.isygoit.model.TeachingGroup;
import eu.isygoit.model.TeachingRequirement;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.repository.TeacherPlanningProfileRepository;
import eu.isygoit.repository.TeacherRepository;
import eu.isygoit.repository.TeachingGroupRepository;
import eu.isygoit.repository.TeachingRequirementRepository;
import eu.isygoit.service.ITimeTableConfigurationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
public class TimetablePlanRequestFactory {

    private static final String TEACHER_RESOURCE = "teacher:";
    private static final String ROOM_RESOURCE = "room:";
    private static final String CLASS_RESOURCE = "class:";

    private final ITimeTableConfigurationService configurationService;
    private final SchoolYearRepository schoolYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final StudentRepository studentRepository;
    private final TeachingRequirementRepository requirementRepository;
    private final TeachingGroupRepository groupRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherPlanningProfileRepository profileRepository;
    private final RoomRepository roomRepository;

    public TimetablePlanRequestFactory(ITimeTableConfigurationService configurationService,
                                       SchoolYearRepository schoolYearRepository,
                                       SchoolClassRepository schoolClassRepository,
                                       StudentRepository studentRepository,
                                       TeachingRequirementRepository requirementRepository,
                                       TeachingGroupRepository groupRepository,
                                       TeacherRepository teacherRepository,
                                       TeacherPlanningProfileRepository profileRepository,
                                       RoomRepository roomRepository) {
        this.configurationService = configurationService;
        this.schoolYearRepository = schoolYearRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.studentRepository = studentRepository;
        this.requirementRepository = requirementRepository;
        this.groupRepository = groupRepository;
        this.teacherRepository = teacherRepository;
        this.profileRepository = profileRepository;
        this.roomRepository = roomRepository;
    }

    public PlanningRequest create(String tenant, TimeTablePlanGenerationRequestDto input) {
        if (input == null || !StringUtils.hasText(input.getSchoolYear())
                || !StringUtils.hasText(input.getClientRef())) {
            throw badRequest("request.invalid", "schoolYear and clientRef are required.");
        }
        if (StringUtils.hasText(input.getSite())) {
            throw badRequest("scope.siteSpecific", "Year-wide timetable generation is not supported for a site-specific scope.");
        }

        SchoolYear year = schoolYearRepository.findByTenantAndCode(tenant, input.getSchoolYear().trim())
                .orElseThrow(() -> badRequest("year.unknown", "The selected school year does not exist."));
        if (year.getStartDate() == null || year.getEndDate() == null
                || year.getStartDate().isAfter(year.getEndDate())) {
            throw badRequest("year.dates", "The selected school year must have a valid start and end date.");
        }

        TimeTableConfigurationDto configuration;
        try {
            configuration = configurationService.findByScope(tenant, year.getCode(), null);
        } catch (ObjectNotFoundException exception) {
            throw badRequest("config.required", "A school-wide timetable configuration is required before generation.");
        }
        if (configuration == null) {
            throw badRequest("config.required", "A school-wide timetable configuration is required before generation.");
        }
        if (configuration.getExceptions() != null
                && configuration.getExceptions().stream().anyMatch(exception ->
                exception != null
                        && exception.getType() == TimeTableConfigurationDto.CalendarExceptionType.SPECIAL_HOURS)) {
            throw badRequest("exceptions.specialHours", "DEFAULT week generation cannot represent one-off special school hours.");
        }
        if (!StringUtils.hasText(configuration.getTimeZone())) {
            throw badRequest("timezone.missing", "The school-wide timetable configuration has no valid time zone.");
        }
        ZoneId zone;
        try {
            zone = ZoneId.of(configuration.getTimeZone());
        } catch (DateTimeException exception) {
            throw badRequest("timezone.invalid", "The school-wide timetable configuration has an invalid time zone.");
        }
        if (configuration.getSlotDurationMinutes() == null || configuration.getSlotDurationMinutes() < 1) {
            throw badRequest("slot.invalid", "The school-wide timetable configuration has no valid slot duration.");
        }
        Map<DayOfWeek, DayPlan> dayPlans = dayPlans(configuration);
        if (dayPlans.isEmpty()) {
            throw badRequest("week.noActiveDay", "The DEFAULT week pattern has no active school days.");
        }

        List<SchoolClass> classes = schoolClassRepository.findByTenantAndSchoolYear(tenant, year.getCode()).stream()
                .filter(schoolClass -> schoolClass.getStatus() == IEnumClassStatus.Types.ACTIVE)
                .sorted(Comparator.comparing(SchoolClass::getCode, String.CASE_INSENSITIVE_ORDER))
                .toList();
        if (classes.isEmpty()) {
            throw badRequest("classes.none", "The selected school year has no active classes.");
        }
        Map<String, SchoolClass> classesByCode = indexByCode(classes, SchoolClass::getCode);
        Map<String, TeachingGroup> groupsByCode = indexByCode(
                groupRepository.findAllWithMembersByTenantAndSchoolYear(tenant, year.getCode()),
                TeachingGroup::getCode);

        List<TeachingRequirement> requirements = requirementRepository
                .findAllByTenantAndSchoolYear(tenant, year.getCode());
        if (requirements.isEmpty()) {
            throw badRequest("requirements.none", "No teaching requirements are configured for the selected school year.");
        }
        Map<String, Integer> classSizes = new HashMap<>();
        Map<String, TeacherPlanningProfile> profilesByTeacher = indexByCode(
                profileRepository.findAllWithRulesByTenantAndSchoolYear(tenant, year.getCode()),
                TeacherPlanningProfile::getTeacher);
        validateSupportedPlanningRules(requirements, profilesByTeacher.values(), dayPlans.size());
        Map<String, Teacher> teachersByCode = indexByCode(
                teacherRepository.findScheduleCandidatesByTenant(tenant), Teacher::getCode);
        List<Room> rooms = roomRepository.findScheduleCandidatesByTenant(tenant).stream()
                .filter(room -> room.getStatus() == IEnumRoomStatus.Types.AVAILABLE)
                .filter(this::roomAvailabilityValid)
                .toList();

        LocalDate weekStartDate = year.getStartDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        Instant horizonStart = weekStartDate.atStartOfDay(zone).toInstant();
        Instant horizonEnd = weekStartDate.plusWeeks(1).atStartOfDay(zone).toInstant();
        Horizon horizon = new Horizon(horizonStart, horizonEnd, 60);
        List<Calendar> calendars = new ArrayList<>();
        List<Resource> resources = new ArrayList<>();
        List<Slot> slots = new ArrayList<>();
        Map<DayOfWeek, List<Slot>> slotsByDay = createSchoolSlots(dayPlans, weekStartDate, zone,
                configuration.getSlotDurationMinutes(), slots);

        for (SchoolClass schoolClass : classes) {
            String resourceId = CLASS_RESOURCE + schoolClass.getCode();
            String calendarId = "calendar-class-" + safeId(schoolClass.getCode());
            calendars.add(calendar(calendarId, "Class " + schoolClass.getCode(), zone,
                    dayPlansToRecurringWindows(dayPlans, Set.of())));
            resources.add(resource(resourceId, "class", schoolClass.getName(), calendarId,
                    null, null, Set.of("class")));
        }

        Map<String, String> teacherCalendarIds = new HashMap<>();
        for (Teacher teacher : teachersByCode.values()) {
            if (!teacherEligibleForPlanning(teacher)) {
                continue;
            }
            TeacherPlanningProfile profile = profilesByTeacher.get(normalize(teacher.getCode()));
            List<RecurringWindow> windows = teacherWindows(profile, dayPlans, year, zone);
            if (windows.isEmpty()) {
                continue;
            }
            String resourceId = TEACHER_RESOURCE + teacher.getCode();
            String calendarId = "calendar-teacher-" + safeId(teacher.getCode());
            calendars.add(calendar(calendarId, "Teacher " + teacher.getCode(), zone, windows));
            teacherCalendarIds.put(normalize(teacher.getCode()), calendarId);
            Integer maxWeeklyTicks = profile == null ? null : profile.getMaxWeeklyMinutes();
            resources.add(resource(resourceId, "teacher", teacher.getCode(), calendarId,
                    maxWeeklyTicks, null, Set.of("teacher")));
        }

        Map<String, String> roomCalendarIds = new HashMap<>();
        Map<String, Integer> sizeCache = classSizes(classes, tenant);
        for (Room room : rooms) {
            List<RecurringWindow> windows = roomWindows(room, dayPlans, year, zone);
            if (windows.isEmpty()) {
                continue;
            }
            String resourceId = ROOM_RESOURCE + room.getCode();
            String calendarId = "calendar-room-" + safeId(room.getCode());
            calendars.add(calendar(calendarId, "Room " + room.getCode(), zone, windows));
            roomCalendarIds.put(normalize(room.getCode()), calendarId);
            resources.add(resource(resourceId, "room", room.getName(), calendarId,
                    null, null, Set.of("room")));
        }

        List<Task> tasks = new ArrayList<>();
        List<Constraint> constraints = new ArrayList<>();
        Set<String> scheduledClassCodes = new HashSet<>();
        for (TeacherPlanningProfile profile : profilesByTeacher.values()) {
            if (profile.getMaxDailyMinutes() != null) {
                String teacherId = TEACHER_RESOURCE + profile.getTeacher();
                if (teacherCalendarIds.containsKey(normalize(profile.getTeacher()))) {
                    constraints.add(new Constraint(
                            "daily-load-" + safeId(profile.getTeacher()),
                            "max_load_per_period",
                            null,
                            new ConstraintScope("resource", teacherId),
                            Map.of("period", Map.of("unit", "DAY"),
                                    "metric", "TICKS",
                                    "max", profile.getMaxDailyMinutes()),
                            null,
                            0,
                            null));
                }
            }
        }

        for (TeachingRequirement requirement : requirements) {
            List<SchoolClass> targetClasses = targetClasses(requirement, classesByCode, groupsByCode);
            if (targetClasses.isEmpty()) {
                throw badRequest("requirement.noClass", new Object[]{requirement.getCode()}, "Teaching requirement " + requirement.getCode()
                        + " does not target an active class in the selected year.");
            }
            targetClasses.forEach(schoolClass -> scheduledClassCodes.add(normalize(schoolClass.getCode())));
            Integer expectedHeadcount = requirementHeadcount(requirement, targetClasses, groupsByCode,
                    sizeCache);
            List<String> teacherIds = eligibleTeachers(requirement, targetClasses, teachersByCode,
                    teacherCalendarIds);
            if (teacherIds.isEmpty()) {
                throw badRequest("requirement.noTeacher", new Object[]{requirement.getCode()}, "No available qualified teacher matches teaching requirement "
                        + requirement.getCode() + ".");
            }
            List<String> roomIds = eligibleRooms(requirement, expectedHeadcount, rooms, roomCalendarIds);
            if (roomIds.isEmpty()) {
                throw badRequest("requirement.noRoom", new Object[]{requirement.getCode()}, "No available room matches teaching requirement "
                        + requirement.getCode() + ".");
            }
            for (int session = 1; session <= requirement.getSessionsPerWeek(); session++) {
                String taskId = "requirement-" + requirement.getId() + "-session-" + session;
                int duration = requirement.getSessionDurationMinutes();
                List<String> eligibleSlots = slotsByDay.values().stream().flatMap(Collection::stream)
                        .filter(slot -> ChronoUnit.SECONDS.between(slot.start(), slot.end()) >= duration * 60L)
                        .map(Slot::id)
                        .toList();
                if (eligibleSlots.isEmpty()) {
                    throw badRequest("requirement.noSlot", new Object[]{requirement.getCode()}, "No school-day slot can fit the duration of teaching requirement "
                            + requirement.getCode() + ".");
                }
                List<ResourceRequirement> taskRequirements = new ArrayList<>();
                taskRequirements.add(new ResourceRequirement("teacher",
                        new ResourceSelector(teacherIds, null, null, null, null, null), 1, null));
                taskRequirements.add(new ResourceRequirement("room",
                        new ResourceSelector(roomIds, null, null, null, null, null), 1, null));
                for (SchoolClass targetClass : targetClasses) {
                    taskRequirements.add(new ResourceRequirement("class-" + targetClass.getCode(),
                            new ResourceSelector(List.of(CLASS_RESOURCE + targetClass.getCode()),
                                    null, null, null, null, null), 1, null));
                }
                Map<String, Object> attributes = new LinkedHashMap<>();
                attributes.put("requirementCode", requirement.getCode());
                attributes.put("subjectCode", requirement.getSubject());
                attributes.put("subjectName", requirement.getName());
                attributes.put("classes", targetClasses.stream().map(SchoolClass::getCode).toList());
                attributes.put("expectedHeadcount", expectedHeadcount);
                tasks.add(new Task(taskId, "lesson", requirement.getName(), duration, null,
                        1, 0, true, null, taskRequirements, null, null, null,
                        eligibleSlots, null, List.of(), null, Set.of("school-lesson"),
                        List.of(), attributes));
            }
        }
        List<String> missingClassCodes = classes.stream().map(SchoolClass::getCode)
                .filter(code -> !scheduledClassCodes.contains(normalize(code))).toList();
        if (!missingClassCodes.isEmpty()) {
            throw badRequest("classes.uncovered", new Object[]{String.join(", ", missingClassCodes)}, "Every active class needs at least one teaching requirement before generation. "
                    + "Missing: " + String.join(", ", missingClassCodes));
        }

        PlanningMeta meta = new PlanningMeta(input.getClientRef().trim(), "2.0", "school-timetable", "en",
                configuration.getTimeZone());
        SolverOptions options = new SolverOptions(SolverOptions.ENGINE_CP_SAT, 120, 8, 42L,
                false, List.of(), true, null, null, null, null, null, null, false);
        return new PlanningRequest(meta, null, horizon, slots, calendars, List.of(), resources, tasks,
                constraints, List.of(), options, null);
    }

    /**
     * Refuses the planning rules the generated week cannot honor, naming the offenders so they can be fixed.
     * Rules that cannot change the outcome are accepted: one consecutive slot, a daily limit that is not below the
     * weekly session count, and a weekly day limit that covers every school day. The default suggestions use exactly
     * those values.
     */
    private void validateSupportedPlanningRules(List<TeachingRequirement> requirements,
                                                Collection<TeacherPlanningProfile> profiles,
                                                int schoolDays) {
        List<String> requirementCodes = requirements.stream()
                .filter(requirement -> requirement.getConsecutiveSlots() != null && requirement.getConsecutiveSlots() > 1
                        || requirement.getPreferredPeriod() != null
                        || requirement.getMaxSessionsPerDay() != null && requirement.getSessionsPerWeek() != null
                        && requirement.getMaxSessionsPerDay() < requirement.getSessionsPerWeek())
                .map(TeachingRequirement::getCode)
                .toList();
        List<String> teacherCodes = profiles.stream()
                .filter(profile -> profile.getMaxDaysPerWeek() != null && profile.getMaxDaysPerWeek() < schoolDays
                        || profile.getMaxConsecutiveSessions() != null
                        || profile.getWeeklyRules() != null
                        && profile.getWeeklyRules().stream().anyMatch(rule -> rule != null
                        && rule.getType() == TeacherWeeklyTimeRule.Type.PREFERRED))
                .map(TeacherPlanningProfile::getTeacher)
                .toList();
        if (!requirementCodes.isEmpty() || !teacherCodes.isEmpty()) {
            throw badRequest("rules.unsupported", new Object[]{requirementCodes.isEmpty() ? "-" : String.join(", ", requirementCodes), teacherCodes.isEmpty() ? "-" : String.join(", ", teacherCodes)}, "Plan generation cannot honor consecutive-session, preferred-period, daily-session, "
                    + "max-days or preference rules; clear them before generating."
                    + (requirementCodes.isEmpty() ? "" : " Teaching requirements: "
                    + String.join(", ", requirementCodes) + ".")
                    + (teacherCodes.isEmpty() ? "" : " Teacher planning profiles: "
                    + String.join(", ", teacherCodes) + "."));
        }
    }

    private Map<DayOfWeek, DayPlan> dayPlans(TimeTableConfigurationDto configuration) {
        Map<DayOfWeek, DayPlan> result = new LinkedHashMap<>();
        for (TimeTableConfigurationDto.DaySchedule schedule : configuration.getDaySchedules()) {
            if (!Boolean.TRUE.equals(schedule.getActive())
                    || !"DEFAULT".equalsIgnoreCase(defaultPattern(schedule.getWeekPattern()))) {
                continue;
            }
            if (schedule.getDayOfWeek() == null || schedule.getStartTime() == null
                    || schedule.getEndTime() == null || !schedule.getStartTime().isBefore(schedule.getEndTime())) {
                throw badRequest("week.invalidDay", "The DEFAULT week pattern contains an invalid active day schedule.");
            }
            List<TimeRange> windows = splitAroundBreaks(schedule.getStartTime(), schedule.getEndTime(),
                    schedule.getBreaks());
            if (!windows.isEmpty()) {
                result.put(schedule.getDayOfWeek(), new DayPlan(schedule.getStartTime(),
                        schedule.getEndTime(), windows));
            }
        }
        return result;
    }

    private boolean roomAvailabilityValid(Room room) {
        List<RoomAvailabilityPeriod> periods = room.getAvailabilityPeriods();
        if (periods != null && periods.stream().anyMatch(period -> period == null
                || period.getDayOfWeek() == null || period.getStartTime() == null || period.getEndTime() == null
                || !period.getStartTime().isBefore(period.getEndTime())
                || period.getValidFrom() != null && period.getValidUntil() != null
                && period.getValidFrom().isAfter(period.getValidUntil()))) {
            return false;
        }
        return room.getClosedDates() == null || room.getClosedDates().stream().noneMatch(Objects::isNull);
    }

    private int studentCount(String tenant, SchoolClass schoolClass) {
        List<String> students = studentRepository.findCodesInClass(tenant, schoolClass.getCode());
        return students == null ? 0 : students.size();
    }

    private List<TimeRange> splitAroundBreaks(LocalTime start, LocalTime end,
                                              List<TimeTableConfigurationDto.BreakPeriod> breaks) {
        List<TimeRange> result = new ArrayList<>();
        LocalTime cursor = start;
        List<TimeTableConfigurationDto.BreakPeriod> ordered = breaks == null ? List.of()
                : breaks.stream().filter(Objects::nonNull)
                .sorted(Comparator.comparing(TimeTableConfigurationDto.BreakPeriod::getStartTime)).toList();
        for (TimeTableConfigurationDto.BreakPeriod period : ordered) {
            if (cursor.isBefore(period.getStartTime())) {
                result.add(new TimeRange(cursor, period.getStartTime()));
            }
            cursor = period.getEndTime();
        }
        if (cursor.isBefore(end)) {
            result.add(new TimeRange(cursor, end));
        }
        return result;
    }

    private Map<DayOfWeek, List<Slot>> createSchoolSlots(Map<DayOfWeek, DayPlan> dayPlans,
                                                         LocalDate weekStartDate, ZoneId zone,
                                                         Integer slotMinutes, List<Slot> allSlots) {
        Map<DayOfWeek, List<Slot>> result = new LinkedHashMap<>();
        for (Map.Entry<DayOfWeek, DayPlan> entry : dayPlans.entrySet()) {
            LocalDate date = weekStartDate.plusDays(Math.floorMod(entry.getKey().getValue()
                    - DayOfWeek.SUNDAY.getValue(), 7));
            List<Slot> daySlots = new ArrayList<>();
            for (TimeRange range : entry.getValue().windows()) {
                for (LocalTime start = range.start(); !start.isAfter(range.end().minusMinutes(slotMinutes));
                     start = start.plusMinutes(slotMinutes)) {
                    Instant instantStart = date.atTime(start).atZone(zone).toInstant();
                    Instant instantEnd = date.atTime(range.end()).atZone(zone).toInstant();
                    String id = entry.getKey().name().toLowerCase(Locale.ROOT) + "-"
                            + start.toString().replace(":", "");
                    Slot slot = new Slot(id, "lesson-start", start + " " + entry.getKey(),
                            instantStart, instantEnd, 0.0, Map.of());
                    daySlots.add(slot);
                    allSlots.add(slot);
                }
            }
            result.put(entry.getKey(), daySlots);
        }
        return result;
    }

    private List<RecurringWindow> dayPlansToRecurringWindows(Map<DayOfWeek, DayPlan> dayPlans,
                                                               Set<DayOfWeek> onlyDays) {
        List<RecurringWindow> result = new ArrayList<>();
        dayPlans.forEach((day, plan) -> {
            if (!onlyDays.isEmpty() && !onlyDays.contains(day)) {
                return;
            }
            plan.windows().forEach(window -> result.add(recurring(day, window)));
        });
        return result;
    }

    private List<RecurringWindow> teacherWindows(TeacherPlanningProfile profile,
                                                  Map<DayOfWeek, DayPlan> dayPlans,
                                                  SchoolYear year, ZoneId zone) {
        List<RecurringWindow> result = new ArrayList<>();
        for (Map.Entry<DayOfWeek, DayPlan> entry : dayPlans.entrySet()) {
            DayOfWeek day = entry.getKey();
            if (profile != null && !workingDay(profile, day)) {
                continue;
            }
            List<TimeRange> available = new ArrayList<>(entry.getValue().windows());
            if (profile != null) {
                List<TimeRange> blocked = new ArrayList<>();
                if (profile.getWeeklyRules() != null) {
                    profile.getWeeklyRules().stream()
                            .filter(rule -> rule.getType() == TeacherWeeklyTimeRule.Type.UNAVAILABLE
                                    && rule.getDayOfWeek() == day && "DEFAULT".equalsIgnoreCase(rule.getWeekPattern()))
                            .map(rule -> new TimeRange(rule.getStartTime(), rule.getEndTime()))
                            .forEach(blocked::add);
                }
                for (LocalDate occurrence : occurrences(year, day)) {
                    if (profile.getDatedUnavailabilities() == null) {
                        continue;
                    }
                    for (TeacherDatedUnavailability unavailable : profile.getDatedUnavailabilities()) {
                        if (!occurrence.isBefore(unavailable.getDateFrom())
                                && !occurrence.isAfter(unavailable.getDateUntil())) {
                            blocked.add(new TimeRange(
                                    unavailable.getStartTime() == null ? LocalTime.MIN : unavailable.getStartTime(),
                                    unavailable.getEndTime() == null ? LocalTime.MAX : unavailable.getEndTime()));
                        }
                    }
                }
                available = subtract(available, blocked);
            }
            available.forEach(window -> result.add(recurring(day, window)));
        }
        return result;
    }

    private List<RecurringWindow> roomWindows(Room room, Map<DayOfWeek, DayPlan> dayPlans,
                                               SchoolYear year, ZoneId zone) {
        List<RecurringWindow> result = new ArrayList<>();
        List<RoomAvailabilityPeriod> configuredPeriods = room.getAvailabilityPeriods() == null
                ? List.of() : room.getAvailabilityPeriods();
        List<RoomAvailabilityPeriod> periods = configuredPeriods.stream()
                .filter(period -> period.getSchoolYear() != null
                        && period.getSchoolYear().equalsIgnoreCase(year.getCode()))
                .toList();
        Set<LocalDate> closedDates = new HashSet<>();
        if (room.getSchoolYearClosedDates() != null) {
            room.getSchoolYearClosedDates().stream()
                    .filter(closedDate -> closedDate != null && closedDate.getDate() != null
                            && closedDate.getSchoolYear() != null
                            && closedDate.getSchoolYear().equalsIgnoreCase(year.getCode()))
                    .map(eu.isygoit.model.RoomSchoolYearClosedDate::getDate)
                    .forEach(closedDates::add);
        }
        for (Map.Entry<DayOfWeek, DayPlan> entry : dayPlans.entrySet()) {
            DayOfWeek day = entry.getKey();
            List<TimeRange> common = new ArrayList<>(entry.getValue().windows());
            for (LocalDate occurrence : occurrences(year, day)) {
                if (closedDates.contains(occurrence)) {
                    common.clear();
                    break;
                }
                if (!configuredPeriods.isEmpty()) {
                    List<TimeRange> dailyAvailability = periods.stream()
                            .filter(period -> period.getDayOfWeek() == day
                                    && (period.getValidFrom() == null || !occurrence.isBefore(period.getValidFrom()))
                                    && (period.getValidUntil() == null || !occurrence.isAfter(period.getValidUntil())))
                            .map(period -> new TimeRange(period.getStartTime(), period.getEndTime()))
                            .toList();
                    common = intersect(common, dailyAvailability);
                }
            }
            common.forEach(window -> result.add(recurring(day, window)));
        }
        return result;
    }

    private List<LocalDate> occurrences(SchoolYear year, DayOfWeek day) {
        List<LocalDate> dates = new ArrayList<>();
        for (LocalDate date = year.getStartDate().with(TemporalAdjusters.nextOrSame(day));
             !date.isAfter(year.getEndDate()); date = date.plusWeeks(1)) {
            dates.add(date);
        }
        return dates;
    }

    private List<TimeRange> intersect(List<TimeRange> first, List<TimeRange> second) {
        List<TimeRange> result = new ArrayList<>();
        for (TimeRange a : first) {
            for (TimeRange b : second) {
                LocalTime start = a.start().isAfter(b.start()) ? a.start() : b.start();
                LocalTime end = a.end().isBefore(b.end()) ? a.end() : b.end();
                if (start.isBefore(end)) {
                    result.add(new TimeRange(start, end));
                }
            }
        }
        return result;
    }

    private List<TimeRange> subtract(List<TimeRange> source, List<TimeRange> blocked) {
        List<TimeRange> available = new ArrayList<>(source);
        for (TimeRange unavailable : blocked) {
            List<TimeRange> next = new ArrayList<>();
            for (TimeRange window : available) {
                if (!unavailable.start().isBefore(window.end()) || !window.start().isBefore(unavailable.end())) {
                    next.add(window);
                    continue;
                }
                if (window.start().isBefore(unavailable.start())) {
                    next.add(new TimeRange(window.start(), unavailable.start()));
                }
                if (unavailable.end().isBefore(window.end())) {
                    next.add(new TimeRange(unavailable.end(), window.end()));
                }
            }
            available = next;
        }
        return available;
    }

    private boolean workingDay(TeacherPlanningProfile profile, DayOfWeek day) {
        Collection<TeacherWorkingDay> days = profile.getWorkingDays() == null
                ? List.of() : profile.getWorkingDays();
        if (days.isEmpty()) {
            return true;
        }
        TeacherWorkingDay defaultDay = days.stream()
                .filter(rule -> rule.getDayOfWeek() == day && "DEFAULT".equalsIgnoreCase(rule.getWeekPattern()))
                .findFirst().orElse(null);
        return defaultDay == null || Boolean.TRUE.equals(defaultDay.getWorking());
    }

    private List<SchoolClass> targetClasses(TeachingRequirement requirement,
                                            Map<String, SchoolClass> classesByCode,
                                            Map<String, TeachingGroup> groupsByCode) {
        if (StringUtils.hasText(requirement.getSchoolClass())) {
            SchoolClass target = classesByCode.get(normalize(requirement.getSchoolClass()));
            return target == null ? List.of() : List.of(target);
        }
        if (StringUtils.hasText(requirement.getTeachingGroup())) {
            TeachingGroup group = groupsByCode.get(normalize(requirement.getTeachingGroup()));
            if (group == null || group.getSchoolClasses() == null || group.getSchoolClasses().isEmpty()) {
                return List.of();
            }
            List<SchoolClass> result = group.getSchoolClasses().stream()
                    .map(schoolClass -> classesByCode.get(normalize(schoolClass.getCode())))
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            return result.size() == group.getSchoolClasses().size() ? result : List.of();
        }
        return List.of();
    }

    private Integer requirementHeadcount(TeachingRequirement requirement, List<SchoolClass> targetClasses,
                                         Map<String, TeachingGroup> groupsByCode,
                                         Map<String, Integer> classSizes) {
        if (!StringUtils.hasText(requirement.getTeachingGroup())) {
            return classSizes.get(normalize(targetClasses.get(0).getCode()));
        }
        TeachingGroup group = groupsByCode.get(normalize(requirement.getTeachingGroup()));
        if (group != null && group.getStudents() != null && !group.getStudents().isEmpty()) {
            return group.getStudents().size();
        }
        return targetClasses.stream().map(schoolClass -> classSizes.get(normalize(schoolClass.getCode())))
                .filter(Objects::nonNull).reduce(0, Integer::sum);
    }

    private List<String> eligibleTeachers(TeachingRequirement requirement, List<SchoolClass> targetClasses,
                                          Map<String, Teacher> teachersByCode,
                                          Map<String, String> teacherCalendarIds) {
        Set<String> requested = requirement.getCandidateTeacherCodes() == null
                ? Set.of() : requirement.getCandidateTeacherCodes().stream().map(this::normalize)
                .collect(java.util.stream.Collectors.toSet());
        return teachersByCode.values().stream()
                .filter(teacher -> teacherCalendarIds.containsKey(normalize(teacher.getCode())))
                .filter(this::teacherEligibleForPlanning)
                .filter(teacher -> requested.isEmpty() || requested.contains(normalize(teacher.getCode())))
                .filter(teacher -> canTeachSubject(teacher, requirement.getSubject()))
                .filter(teacher -> targetClasses.stream()
                        .allMatch(schoolClass -> canTeachLevel(teacher, schoolClass.getSchoolLevel())))
                .map(teacher -> TEACHER_RESOURCE + teacher.getCode())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    private List<String> eligibleRooms(TeachingRequirement requirement, Integer headcount, List<Room> rooms,
                                       Map<String, String> roomCalendarIds) {
        Set<String> requiredFeatures = requirement.getRequiredRoomFeatures() == null
                ? Set.of() : requirement.getRequiredRoomFeatures().stream().filter(StringUtils::hasText)
                .map(this::normalizeFeature).collect(java.util.stream.Collectors.toSet());
        return rooms.stream()
                .filter(room -> roomCalendarIds.containsKey(normalize(room.getCode())))
                .filter(room -> room.getCapacity() != null && headcount != null && room.getCapacity() >= headcount)
                .filter(room -> !StringUtils.hasText(requirement.getRequiredRoomType())
                        || room.getType() != null
                        && room.getType().name().equalsIgnoreCase(requirement.getRequiredRoomType()))
                .filter(room -> !Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom())
                        || Boolean.TRUE.equals(room.getAccessible()))
                .filter(room -> roomFeatures(room).containsAll(requiredFeatures))
                .map(room -> ROOM_RESOURCE + room.getCode())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    private Map<String, Integer> classSizes(List<SchoolClass> classes, String tenant) {
        Map<String, Integer> result = new HashMap<>();
        for (SchoolClass schoolClass : classes) {
            int size = schoolClass.getMaxStudents() != null
                    ? schoolClass.getMaxStudents()
                    : studentCount(tenant, schoolClass);
            result.put(normalize(schoolClass.getCode()), size);
        }
        return result;
    }

    private boolean teacherEligibleForPlanning(Teacher teacher) {
        return teacher.getStatus() == IEnumTeacherStatus.Types.ACTIVE
                && teacher.getStaffRef() != null
                && teacher.getStaffRef().getStatus() != null
                && Set.of("ACTIVE", "PROBATION").contains(teacher.getStaffRef().getStatus().name());
    }

    private boolean canTeachSubject(Teacher teacher, String subject) {
        return same(teacher.getMainSubject(), subject)
                || teacher.getSecondarySubjects() != null && teacher.getSecondarySubjects().stream()
                .anyMatch(item -> same(item.getCode(), subject));
    }

    private boolean canTeachLevel(Teacher teacher, String level) {
        return !StringUtils.hasText(level) || teacher.getTeachingLevels() == null
                || teacher.getTeachingLevels().isEmpty()
                || teacher.getTeachingLevels().stream().anyMatch(item -> same(item.getCode(), level));
    }

    private Set<String> roomFeatures(Room room) {
        Set<String> result = new HashSet<>();
        if (room.getEquipment() != null) {
            room.getEquipment().stream().filter(StringUtils::hasText)
                    .map(this::normalizeFeature).forEach(result::add);
        }
        if (Boolean.TRUE.equals(room.getHasProjector())) {
            result.add("projector");
        }
        if (Boolean.TRUE.equals(room.getHasWhiteboard())) {
            result.add("whiteboard");
        }
        if (Boolean.TRUE.equals(room.getHasWiFi())) {
            result.add("wifi");
            result.add("wi_fi");
        }
        if (Boolean.TRUE.equals(room.getAccessible())) {
            result.add("accessible");
            result.add("wheelchair_accessible");
        }
        return result;
    }

    private Calendar calendar(String id, String name, ZoneId zone, List<RecurringWindow> windows) {
        return new Calendar(id, name, zone.getId(), List.of(), windows, List.of(), List.of());
    }

    private Resource resource(String id, String type, String name, String calendarId,
                              Integer maxLoadTicks, Integer capacity, Set<String> tags) {
        return new Resource(id, type, name, capacity, Set.of(), tags, calendarId, List.of(),
                null, null, maxLoadTicks, null, Map.of());
    }

    private RecurringWindow recurring(DayOfWeek day, TimeRange range) {
        return new RecurringWindow(Set.of(day), range.start(), range.end(), null, null);
    }

    private String normalizeFeature(String feature) {
        return feature.trim().toLowerCase(Locale.ROOT).replaceAll("[\\s-]+", "_");
    }

    private String defaultPattern(String pattern) {
        return StringUtils.hasText(pattern) ? pattern.trim() : "DEFAULT";
    }

    private String safeId(String value) {
        return value.replaceAll("[^A-Za-z0-9_-]", "_");
    }

    private boolean same(String first, String second) {
        return first != null && second != null && first.equalsIgnoreCase(second);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private <T> Map<String, T> indexByCode(List<T> values, java.util.function.Function<T, String> code) {
        Map<String, T> result = new LinkedHashMap<>();
        values.forEach(value -> result.put(normalize(code.apply(value)), value));
        return result;
    }

    private TimetablePlanException badRequest(String code, String message) {
        return new TimetablePlanException(HttpStatus.BAD_REQUEST, code, message);
    }

    private TimetablePlanException badRequest(String code, Object[] args, String message) {
        return new TimetablePlanException(HttpStatus.BAD_REQUEST, code, message, args);
    }

    private record TimeRange(LocalTime start, LocalTime end) {
    }

    private record DayPlan(LocalTime start, LocalTime end, List<TimeRange> windows) {
    }
}
