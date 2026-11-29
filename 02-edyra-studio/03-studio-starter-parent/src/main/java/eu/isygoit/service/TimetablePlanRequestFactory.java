package eu.isygoit.service;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.request.*;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.params.PreferredWindowsParams;
import eu.isygoit.enums.*;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.model.*;
import eu.isygoit.repository.*;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Component
public class TimetablePlanRequestFactory {

    /**
     * Id prefix of the relaxable rule "one teacher per class and requirement".
     */
    static final String SAME_TEACHER_PREFIX = "same-teacher-";
    static final String OBJECTIVE_EARLY_COMPACT_DAYS = "early-compact-days";
    /**
     * Objective id of the strict level: its request is never retried in a simplified form.
     */
    static final String OBJECTIVE_EARLY_COMPACT_DAYS_STRICT = "early-compact-days-strict";
    static final int DEFAULT_LEVEL = 2;
    static final int DEFAULT_TIME_LIMIT_SECONDS = 600;
    static final int MIN_TIME_LIMIT_SECONDS = 10;
    static final int MAX_TIME_LIMIT_SECONDS = 3600;
    private static final String TEACHER_RESOURCE = "teacher:";
    private static final String ROOM_RESOURCE = "room:";
    private static final String CLASS_RESOURCE = "class:";
    /**
     * Soft preferences and relaxations live in tier 0 and below: comfort objectives come after them.
     */
    private static final int OBJECTIVE_TIER_COMFORT = 1;
    private static final double SOLVER_GAP_TOLERANCE = 0.01;
    /**
     * Cost of one rank in the day of a start slot; the objective scale (100) turns it into 10 per rank.
     */
    private static final double SLOT_RANK_COST = 0.1;
    private static final int CAPACITY_LISTED_NAMES = 12;
    private static final int CAPACITY_LISTED_SUBJECTS = 6;

    private final ITimeTableConfigurationService configurationService;
    private final SchoolYearRepository schoolYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final StudentRepository studentRepository;
    private final TeachingRequirementRepository requirementRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherPlanningProfileRepository profileRepository;
    private final RoomRepository roomRepository;
    private final ResourceRepository resourceRepository;
    /**
     * Only used to show names in refusals; absent (null) means the code is shown alone.
     */
    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private eu.isygoit.repository.SubjectRepository subjectRepository;
    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private eu.isygoit.repository.SchoolLevelRepository schoolLevelRepository;

    public TimetablePlanRequestFactory(ITimeTableConfigurationService configurationService,
                                       SchoolYearRepository schoolYearRepository,
                                       SchoolClassRepository schoolClassRepository,
                                       StudentRepository studentRepository,
                                       TeachingRequirementRepository requirementRepository,
                                       TeacherRepository teacherRepository,
                                       TeacherPlanningProfileRepository profileRepository,
                                       RoomRepository roomRepository,
                                       ResourceRepository resourceRepository) {
        this.configurationService = configurationService;
        this.schoolYearRepository = schoolYearRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.studentRepository = studentRepository;
        this.requirementRepository = requirementRepository;
        this.teacherRepository = teacherRepository;
        this.profileRepository = profileRepository;
        this.roomRepository = roomRepository;
        this.resourceRepository = resourceRepository;
    }

    /**
     * "Name (CODE)" when the object has a name, the code alone otherwise: names speak to users, codes do not.
     */
    private static String label(String name, String code) {
        if (!StringUtils.hasText(name)) {
            return Objects.toString(code, "—");
        }
        return StringUtils.hasText(code) && !name.trim().equalsIgnoreCase(code.trim())
                ? name.trim() + " (" + code.trim() + ")" : name.trim();
    }

    private static String teacherLabel(Teacher teacher) {
        String name = teacher.getStaffRef() == null ? "" : (Objects.toString(teacher.getStaffRef().getFirstName(), "")
                + " " + Objects.toString(teacher.getStaffRef().getLastName(), "")).trim();
        return label(name, teacher.getCode());
    }

    private static String teacherStep(List<Teacher> teachers) {
        return step(teachers.stream().map(TimetablePlanRequestFactory::teacherLabel).toList());
    }

    private static String roomStep(List<Room> rooms) {
        return step(rooms.stream().map(room -> label(room.getName(), room.getCode())).toList());
    }

    /**
     * "0" when nothing is left, otherwise "N — CODE1, CODE2" (codes sorted): readable in every language.
     */
    private static String step(List<String> codes) {
        return codes.isEmpty() ? "0" : codes.size() + " — " + codes.stream()
                .sorted(String.CASE_INSENSITIVE_ORDER).collect(java.util.stream.Collectors.joining(", "));
    }

    private static String codeList(List<String> codes) {
        return codes == null || codes.isEmpty() ? "all qualified" : String.join(", ", codes);
    }

    private static String teacherCodes(List<Teacher> teachers) {
        return teachers.isEmpty() ? "none" : teachers.stream()
                .map(Teacher::getCode)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(java.util.stream.Collectors.joining(", "));
    }

    private static String roomCodes(List<Room> rooms) {
        return rooms.isEmpty() ? "none" : rooms.stream()
                .map(Room::getCode)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(java.util.stream.Collectors.joining(", "));
    }

    /**
     * 1 flexible: hard rules only, fast. 2 balanced (default): preferences, comfort objective, relaxable one-teacher
     * rule. 3 demanding: same as 2 with a longer search that proves optimality. 4 strict: the one-teacher rule is
     * mandatory, long search, no simplified retry (a failure is explained instead).
     */
    static Profile profile(int level) {
        return switch (level) {
            case 1 -> new Profile(false, false, false, 300, 0.05);
            case 3 -> new Profile(true, true, false, 1200, 0.0);
            case 4 -> new Profile(true, true, true, 1800, 0.0);
            default -> new Profile(true, true, false, DEFAULT_TIME_LIMIT_SECONDS, SOLVER_GAP_TOLERANCE);
        };
    }

    private static int levelOf(TimeTableConfigurationDto configuration) {
        Integer level = configuration.getGenerationLevel();
        return level == null || level < 1 || level > 4 ? DEFAULT_LEVEL : level;
    }

    /**
     * A request that a simplified one may replace when it finds no timetable in time: it carries the comfort objective
     * of the levels 2 and 3 (not the strict one of the level 4).
     */
    static boolean retryable(PlanningRequest request) {
        return request != null && request.objectives().stream()
                .anyMatch(objective -> OBJECTIVE_EARLY_COMPACT_DAYS.equals(objective.id()));
    }

    /**
     * The time limit asked for, kept between {@link #MIN_TIME_LIMIT_SECONDS} and {@link #MAX_TIME_LIMIT_SECONDS}.
     */
    static int timeLimitSeconds(TimeTablePlanGenerationRequestDto input) {
        return timeLimitSeconds(input, DEFAULT_TIME_LIMIT_SECONDS);
    }

    static int timeLimitSeconds(TimeTablePlanGenerationRequestDto input, int levelDefault) {
        Integer asked = input == null ? null : input.getMaxTimeSeconds();
        if (asked == null) {
            return levelDefault;
        }
        return Math.max(MIN_TIME_LIMIT_SECONDS, Math.min(MAX_TIME_LIMIT_SECONDS, asked));
    }

    private static String duration(String language, long totalMinutes) {
        String hour = translated(language, "h", "h", "س");
        String minute = translated(language, "min", "min", "د");
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        if (hours == 0) {
            return minutes + " " + minute;
        }
        return hours + " " + hour + (minutes > 0 ? " " + minutes + " " + minute : "");
    }

    private static String requestLanguage() {
        String language = LocaleContextHolder.getLocale().getLanguage();
        return language.startsWith("fr") ? "fr" : language.startsWith("ar") ? "ar" : "en";
    }

    private static String translated(String language, String english, String french, String arabic) {
        return switch (language) {
            case "fr" -> french;
            case "ar" -> arabic;
            default -> english;
        };
    }

    public PlanningRequest create(String tenant, TimeTablePlanGenerationRequestDto input) {
        return create(tenant, input, false);
    }

    /**
     * @param essential {@code true} builds the simplified request used when the full one found no timetable in time:
     *                  only the hard rules remain (no comfort objective, no soft preference, no relaxable rule) and the
     *                  search may last twice as long. A request without objective is how a job is recognised as simplified.
     */
    public PlanningRequest create(String tenant, TimeTablePlanGenerationRequestDto input, boolean essential) {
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
        if (!StringUtils.hasText(configuration.getTimeZone())) {
            throw badRequest("timezone.missing", "The school-wide timetable configuration has no valid time zone.");
        }
        ZoneId zone;
        try {
            zone = ZoneId.of(configuration.getTimeZone());
        } catch (DateTimeException exception) {
            throw badRequest("timezone.invalid", "The school-wide timetable configuration has an invalid time zone.");
        }
        if (configuration.getSlotDurationMinutes() == null
                || configuration.getSlotDurationMinutes() < 1
                || configuration.getSlotDurationMinutes() > 1440) {
            throw badRequest("slot.invalid", "The school-wide timetable configuration has no valid slot duration.");
        }
        Profile levelProfile = profile(levelOf(configuration));
        // the retry replaces the comfort of the level by the bare hard rules
        boolean simplified = essential || !levelProfile.comfort();
        Map<DayOfWeek, DayPlan> dayPlans = dayPlans(configuration, configuration.getSlotDurationMinutes());
        if (dayPlans.isEmpty()) {
            throw badRequest("week.noActiveDay", "The DEFAULT week pattern has no active school days.");
        }

        // Only active objects take part: classes, subjects and school levels here; rooms, teachers and equipment below.
        Map<String, Boolean> subjectActiveCache = new HashMap<>();
        Map<String, Boolean> levelEnabledCache = new HashMap<>();
        List<SchoolClass> classes = schoolClassRepository.findByTenantAndSchoolYear(tenant, year.getCode()).stream()
                .filter(schoolClass -> schoolClass.getStatus() == IEnumClassStatus.Types.ACTIVE)
                .filter(schoolClass -> levelEnabled(tenant, schoolClass.getSchoolLevel(), levelEnabledCache))
                .sorted(Comparator.comparing(SchoolClass::getCode, String.CASE_INSENSITIVE_ORDER))
                .toList();
        if (classes.isEmpty()) {
            throw badRequest("classes.none", "The selected school year has no active classes.");
        }
        List<TeachingRequirement> requirements = requirementRepository
                .findAllByTenantAndSchoolYear(tenant, year.getCode()).stream()
                .filter(requirement -> subjectActive(tenant, requirement.getSubject(), subjectActiveCache))
                .filter(requirement -> levelEnabled(tenant, requirement.getSchoolLevel(), levelEnabledCache))
                .toList();
        if (requirements.isEmpty()) {
            throw badRequest("requirements.none", "No teaching requirements are configured for the selected school year.");
        }
        Map<String, Integer> classSizes = new HashMap<>();
        Map<String, TeacherPlanningProfile> profilesByTeacher = indexByCode(
                profileRepository.findAllWithRulesByTenantAndSchoolYear(tenant, year.getCode()),
                TeacherPlanningProfile::getTeacher);
        Map<String, Teacher> teachersByCode = indexByCode(
                teacherRepository.findScheduleCandidatesByTenant(tenant), Teacher::getCode);
        List<Room> rooms = roomRepository.findScheduleCandidatesByTenant(tenant).stream()
                .filter(room -> room.getStatus() == IEnumRoomStatus.Types.AVAILABLE)
                .toList();
        Map<Long, Set<String>> equipmentCodesByRoom = roomEquipmentCodesByRoom(tenant);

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
            resources.add(resource(resourceId, "class", label(schoolClass.getName(), schoolClass.getCode()), calendarId,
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
            resources.add(resource(resourceId, "teacher", teacherLabel(teacher), calendarId,
                    maxWeeklyTicks, null, Set.of("teacher")));
        }

        Map<String, String> roomCalendarIds = new HashMap<>();
        Map<String, Integer> sizeCache = classSizes(classes, tenant);
        for (Room room : rooms) {
            List<RecurringWindow> windows = roomWindows(room, dayPlans, year);
            if (windows.isEmpty()) {
                continue;
            }
            String resourceId = ROOM_RESOURCE + room.getCode();
            String calendarId = "calendar-room-" + safeId(room.getCode());
            calendars.add(calendar(calendarId, "Room " + room.getCode(), zone, windows));
            roomCalendarIds.put(normalize(room.getCode()), calendarId);
            resources.add(resource(resourceId, "room", label(room.getName(), room.getCode()), calendarId,
                    null, null, Set.of("room")));
        }

        List<Task> tasks = new ArrayList<>();
        List<Constraint> constraints = new ArrayList<>();
        Set<String> scheduledClassCodes = new HashSet<>();
        for (TeacherPlanningProfile profile : profilesByTeacher.values()) {
            String teacherId = TEACHER_RESOURCE + profile.getTeacher();
            if (teacherCalendarIds.containsKey(normalize(profile.getTeacher()))) {
                if (profile.getMaxDailyMinutes() != null) {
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
                if (profile.getMaxDaysPerWeek() != null) {
                    constraints.add(new Constraint(
                            "max-days-" + safeId(profile.getTeacher()),
                            "max_worked_periods",
                            null,
                            new ConstraintScope("resource", teacherId),
                            Map.of("period", Map.of("unit", "DAY"), "max", profile.getMaxDaysPerWeek()),
                            null,
                            0,
                            null));
                }
                if (profile.getMaxConsecutiveSessions() != null) {
                    constraints.add(new Constraint(
                            "max-adjacent-sessions-" + safeId(profile.getTeacher()),
                            "max_adjacent_tasks",
                            null,
                            new ConstraintScope("resource", teacherId),
                            Map.of("max", profile.getMaxConsecutiveSessions()),
                            null,
                            0,
                            null));
                }
                if (!simplified) {
                    addTeacherPreferredWindowConstraints(profile, teacherId, dayPlans, weekStartDate, zone, constraints);
                }
            }
        }

        // Every problem of the requirements is collected and reported together: fixing them one run at a time is slow.
        List<TimetablePlanException> problems = new ArrayList<>();
        for (TeachingRequirement requirement : requirements) {
            if (requirement.getSessionsPerWeek() == null || requirement.getSessionsPerWeek() < 1
                    || requirement.getSessionDurationMinutes() == null
                    || requirement.getSessionDurationMinutes() < 1
                    || requirement.getConsecutiveSlots() != null
                    && requirement.getConsecutiveSlots() > requirement.getSessionsPerWeek()
                    || requirement.getMaxSessionsPerDay() != null
                    && requirement.getMaxSessionsPerDay() > requirement.getSessionsPerWeek()) {
                problems.add(badRequest("requirement.invalid",
                        new Object[]{label(requirement.getName(), requirement.getCode())},
                        "Teaching requirement " + requirement.getCode()
                                + " has invalid weekly session counts or duration."));
                continue;
            }
            String requirementTag = "requirement-" + safeId(requirement.getCode());
            if (!simplified && requirement.getPreferredPeriod() != null) {
                List<PreferredWindowsParams.Window> windows = preferredPeriodWindows(
                        requirement.getPreferredPeriod(), configuration, dayPlans, weekStartDate, zone);
                if (!windows.isEmpty()) {
                    constraints.add(new Constraint(
                            "preferred-period-" + safeId(requirement.getCode()),
                            "preferred_windows",
                            IEnumEnforcement.Types.SOFT,
                            new ConstraintScope("tag", requirementTag),
                            Map.of("windows", windowParams(windows)),
                            null,
                            1,
                            0));
                }
            }
            List<SchoolClass> targetClasses = classes.stream()
                    .filter(schoolClass -> same(schoolClass.getSchoolLevel(), requirement.getSchoolLevel()))
                    .toList();
            if (targetClasses.isEmpty()) {
                problems.add(badRequest("requirement.noClass",
                        new Object[]{label(requirement.getName(), requirement.getCode()),
                                levelLabel(tenant, requirement.getSchoolLevel()), label(year.getName(), year.getCode())},
                        "Teaching requirement " + requirement.getCode()
                                + " does not target an active class at school level "
                                + requirement.getSchoolLevel() + " in the selected year."));
                continue;
            }
            targetClasses.forEach(schoolClass -> scheduledClassCodes.add(normalize(schoolClass.getCode())));
            for (SchoolClass targetClass : targetClasses) {
                Integer expectedHeadcount = sizeCache.get(normalize(targetClass.getCode()));
                List<String> teacherIds = eligibleTeachers(requirement, List.of(targetClass), teachersByCode,
                        teacherCalendarIds);
                if (teacherIds.isEmpty()) {
                    problems.add(badRequest("requirement.noTeacher",
                            teacherEligibilityArgs(tenant, requirement, targetClass, teachersByCode, teacherCalendarIds),
                            "No available qualified teacher matches teaching requirement "
                                    + requirement.getCode() + " for class " + targetClass.getCode() + "."));
                    continue;
                }
                List<String> roomIds = eligibleRooms(requirement, expectedHeadcount, rooms, roomCalendarIds,
                        equipmentCodesByRoom);
                if (roomIds.isEmpty()) {
                    problems.add(badRequest("requirement.noRoom",
                            roomEligibilityArgs(tenant, requirement, targetClass, expectedHeadcount, rooms, roomCalendarIds,
                                    equipmentCodesByRoom),
                            "No available room matches teaching requirement " + requirement.getCode()
                                    + " for class " + targetClass.getCode() + "."));
                    continue;
                }
                int duration = requirement.getSessionDurationMinutes();
                List<String> eligibleSlots = slotsByDay.values().stream().flatMap(Collection::stream)
                        .filter(slot -> ChronoUnit.SECONDS.between(slot.start(), slot.end()) >= duration * 60L)
                        .map(Slot::id)
                        .toList();
                if (eligibleSlots.isEmpty()) {
                    long longestSlotMinutes = slotsByDay.values().stream().flatMap(Collection::stream)
                            .mapToLong(slot -> ChronoUnit.SECONDS.between(slot.start(), slot.end()) / 60)
                            .max().orElse(0);
                    problems.add(badRequest("requirement.noSlot",
                            new Object[]{label(requirement.getName(), requirement.getCode()),
                                    label(targetClass.getName(), targetClass.getCode()), duration,
                                    longestSlotMinutes},
                            "No school-day slot can fit the duration of teaching requirement "
                                    + requirement.getCode() + "."));
                    continue;
                }
                String pairTag = requirementTag + "-class-" + safeId(targetClass.getCode());
                addPairConstraints(requirement, targetClass, pairTag, constraints, simplified, levelProfile.strict());
                for (int session = 1; session <= requirement.getSessionsPerWeek(); session++) {
                    String taskId = "requirement-" + requirement.getId() + "-session-" + session
                            + "-class-" + safeId(targetClass.getCode());
                    List<PrecedenceRef> predecessors = consecutiveSessionPredecessors(
                            requirement, session, targetClass.getCode());
                    List<ResourceRequirement> taskRequirements = new ArrayList<>();
                    taskRequirements.add(new ResourceRequirement("teacher",
                            new ResourceSelector(teacherIds, null, null, null, null, null), 1, null));
                    taskRequirements.add(new ResourceRequirement("room",
                            new ResourceSelector(roomIds, null, null, null, null, null), 1, null));
                    taskRequirements.add(new ResourceRequirement("class-" + targetClass.getCode(),
                            new ResourceSelector(List.of(CLASS_RESOURCE + targetClass.getCode()),
                                    null, null, null, null, null), 1, null));
                    Map<String, Object> attributes = new LinkedHashMap<>();
                    attributes.put("requirementCode", requirement.getCode());
                    attributes.put("subjectCode", requirement.getSubject());
                    attributes.put("subjectName", requirement.getName());
                    attributes.put("requirementLabel", label(requirement.getName(), requirement.getCode()));
                    attributes.put("classLabel", label(targetClass.getName(), targetClass.getCode()));
                    attributes.put("classes", List.of(targetClass.getCode()));
                    attributes.put("expectedHeadcount", expectedHeadcount);
                    tasks.add(new Task(taskId, "lesson", requirement.getName(), duration, null,
                            1, 0, true, null, taskRequirements, null, null, null,
                            eligibleSlots, null, predecessors, null, Set.of("school-lesson", requirementTag, pairTag),
                            List.of(), attributes));
                }
            }
        }
        List<String> missingClasses = classes.stream()
                .filter(schoolClass -> !scheduledClassCodes.contains(normalize(schoolClass.getCode())))
                .map(schoolClass -> label(schoolClass.getName(), schoolClass.getCode()) + " — "
                        + levelLabel(tenant, schoolClass.getSchoolLevel()))
                .toList();
        if (!missingClasses.isEmpty()) {
            problems.add(badRequest("classes.uncovered", new Object[]{String.join("\n- ", missingClasses)}, "Every active class needs at least one teaching requirement before generation. "
                    + "Missing class codes and levels: " + String.join(", ", missingClasses)));
        }
        if (problems.isEmpty()) {
            problems.addAll(capacityProblems(tenant, horizon, slots, calendars, resources, tasks, constraints));
        }
        if (problems.size() == 1) {
            throw problems.get(0);
        }
        if (!problems.isEmpty()) {
            throw TimetablePlanException.problems(problems);
        }

        PlanningMeta meta = new PlanningMeta(input.getClientRef().trim(), "2.0", "school-timetable",
                requestLanguage(),
                configuration.getTimeZone());
        // Quality of the timetable: among the valid ones prefer short, early, evenly spread school days. The cost of a
        // start slot grows with its rank in the day (see createSchoolSlots), so a lesson moves to an earlier free
        // slot, which both removes the gaps and spreads the lessons over the days. It sits in a lower tier than the
        // soft preferences and the relaxations: it never wins over a preference of a teacher or a requirement.
        List<Objective> objectives = simplified ? List.of()
                : List.of(new Objective(levelProfile.strict() ? OBJECTIVE_EARLY_COMPACT_DAYS_STRICT
                : OBJECTIVE_EARLY_COMPACT_DAYS, "minimize_slot_cost", 1,
                OBJECTIVE_TIER_COMFORT, null, null, Map.of()));
        // The gap tolerance stops the search once the timetable is proven within 1% of the best possible one:
        // proving the very last percent can take the whole time limit for no visible gain.
        // Reproducible only when the school asks for it: the reproducible mode of CP-SAT runs a single interleaved
        // search bounded by a deterministic time; on a tight timetable it often ends with no solution at all (UNKNOWN).
        // The default full parallel search finds a valid timetable much more reliably, at the price of two runs that
        // may give two different (equally valid) timetables.
        int levelSeconds = timeLimitSeconds(input, levelProfile.seconds());
        int seconds = essential ? Math.min(MAX_TIME_LIMIT_SECONDS, 2 * levelSeconds) : levelSeconds;
        double gap = essential ? SOLVER_GAP_TOLERANCE : levelProfile.gap();
        boolean reproducible = Boolean.TRUE.equals(configuration.getGenerationReproducible());
        SolverOptions options = new SolverOptions(SolverOptions.ENGINE_CP_SAT, seconds, 8, 42L,
                false, List.of(), reproducible, null, gap, null, null, null, null, false);
        return new PlanningRequest(meta, null, horizon, slots, calendars, List.of(), resources, tasks,
                constraints, objectives, options, null);
    }

    /**
     * The rules of one class for one requirement: at most N sessions a day when the requirement says so (a hard
     * rule, for that class only: the scope is the pair, not the requirement, which spans many classes) and the same
     * teacher for all the sessions of the class (relaxable: kept whenever possible, dropped only when no timetable
     * exists with it, in which case the explanation reports it).
     */
    private void addPairConstraints(TeachingRequirement requirement, SchoolClass schoolClass, String pairTag,
                                    List<Constraint> constraints, boolean simplified, boolean strict) {
        String suffix = safeId(requirement.getCode()) + "-" + safeId(schoolClass.getCode());
        if (requirement.getMaxSessionsPerDay() != null) {
            constraints.add(new Constraint(
                    "max-sessions-per-day-" + suffix,
                    "max_tasks_per_period",
                    null,
                    new ConstraintScope("tag", pairTag),
                    Map.of("period", Map.of("unit", "DAY"), "max", requirement.getMaxSessionsPerDay()),
                    null,
                    0,
                    null));
        }
        if (!simplified && requirement.getSessionsPerWeek() != null && requirement.getSessionsPerWeek() > 1) {
            constraints.add(new Constraint(
                    SAME_TEACHER_PREFIX + suffix,
                    "same_resource",
                    strict ? IEnumEnforcement.Types.STRICTLY_REQUIRED
                            : IEnumEnforcement.Types.RELAXABLE_WITH_AUTHORIZATION,
                    new ConstraintScope("tag", pairTag),
                    Map.of("role", "teacher"),
                    strict ? null : new RelaxationPolicy(true, 0, 1.0),
                    0,
                    null));
        }
    }

    private void addTeacherPreferredWindowConstraints(TeacherPlanningProfile profile, String teacherId,
                                                      Map<DayOfWeek, DayPlan> dayPlans,
                                                      LocalDate weekStartDate, ZoneId zone,
                                                      List<Constraint> constraints) {
        if (profile.getWeeklyRules() == null) {
            return;
        }

        int ruleIndex = 0;
        for (TeacherWeeklyTimeRule rule : profile.getWeeklyRules()) {
            if (rule == null || rule.getType() != TeacherWeeklyTimeRule.Type.PREFERRED
                    || !"DEFAULT".equalsIgnoreCase(defaultPattern(rule.getWeekPattern()))
                    || rule.getDayOfWeek() == null || rule.getStartTime() == null || rule.getEndTime() == null
                    || !workingDay(profile, rule.getDayOfWeek())
                    || !dayPlans.containsKey(rule.getDayOfWeek())) {
                ruleIndex++;
                continue;
            }
            DayPlan dayPlan = dayPlans.get(rule.getDayOfWeek());
            List<TimeRange> preference = intersect(dayPlan.windows(),
                    List.of(new TimeRange(rule.getStartTime(), rule.getEndTime())));
            List<PreferredWindowsParams.Window> windows = absoluteWindows(
                    rule.getDayOfWeek(), preference, weekStartDate, zone);
            if (!windows.isEmpty()) {
                constraints.add(new Constraint(
                        "teacher-preferred-" + safeId(profile.getTeacher()) + "-" + ruleIndex,
                        "preferred_windows",
                        IEnumEnforcement.Types.SOFT,
                        ConstraintScope.all(),
                        Map.of("windows", windowParams(windows), "resourceId", teacherId),
                        null,
                        rule.getWeight() == null ? 1 : rule.getWeight(),
                        0));
            }
            ruleIndex++;
        }
    }

    List<PrecedenceRef> consecutiveSessionPredecessors(TeachingRequirement requirement, int session,
                                                       String classCode) {
        if (requirement.getConsecutiveSlots() == null || session <= 1
                || session > requirement.getConsecutiveSlots()) {
            return List.of();
        }
        return List.of(new PrecedenceRef(
                "requirement-" + requirement.getId() + "-session-" + (session - 1)
                        + "-class-" + safeId(classCode),
                PrecedenceRef.Type.FINISH_START, 0, 0, null));
    }

    private List<PreferredWindowsParams.Window> preferredPeriodWindows(
            TeachingRequirement.PreferredPeriod preferredPeriod,
            TimeTableConfigurationDto configuration, Map<DayOfWeek, DayPlan> dayPlans,
            LocalDate weekStartDate, ZoneId zone) {
        List<PreferredWindowsParams.Window> result = new ArrayList<>();
        for (Map.Entry<DayOfWeek, DayPlan> entry : dayPlans.entrySet()) {
            TimeTableConfigurationDto.DaySchedule schedule = configuration.getDaySchedules().stream()
                    .filter(item -> Boolean.TRUE.equals(item.getActive())
                            && item.getDayOfWeek() == entry.getKey()
                            && "DEFAULT".equalsIgnoreCase(defaultPattern(item.getWeekPattern())))
                    .findFirst().orElse(null);
            if (schedule == null) {
                continue;
            }
            TimeTableConfigurationDto.BreakPeriod lunch = schedule.getBreaks() == null ? null
                    : schedule.getBreaks().stream().filter(Objects::nonNull)
                    .filter(item -> item.getType() == TimeTableConfigurationDto.BreakType.LUNCH)
                    .min(Comparator.comparing(TimeTableConfigurationDto.BreakPeriod::getStartTime))
                    .orElse(null);
            LocalTime boundary = lunch == null
                    ? schedule.getStartTime().plus(Duration.between(schedule.getStartTime(),
                    schedule.getEndTime()).dividedBy(2))
                    : preferredPeriod == TeachingRequirement.PreferredPeriod.MORNING
                    ? lunch.getStartTime() : lunch.getEndTime();
            TimeRange preferred = preferredPeriod == TeachingRequirement.PreferredPeriod.MORNING
                    ? new TimeRange(schedule.getStartTime(), boundary)
                    : new TimeRange(boundary, schedule.getEndTime());
            List<TimeRange> dailyWindows = intersect(entry.getValue().windows(), List.of(preferred));
            result.addAll(absoluteWindows(entry.getKey(), dailyWindows, weekStartDate, zone));
        }
        return result;
    }

    private List<PreferredWindowsParams.Window> absoluteWindows(
            DayOfWeek day, List<TimeRange> ranges, LocalDate weekStartDate, ZoneId zone) {
        LocalDate date = weekStartDate.with(TemporalAdjusters.nextOrSame(day));
        return ranges.stream().filter(range -> range.start().isBefore(range.end()))
                .map(range -> new PreferredWindowsParams.Window(
                        date.atTime(range.start()).atZone(zone).toInstant(),
                        date.atTime(range.end()).atZone(zone).toInstant()))
                .toList();
    }

    private List<Map<String, Object>> windowParams(List<PreferredWindowsParams.Window> windows) {
        return windows.stream().map(window -> Map.<String, Object>of(
                "start", window.start(), "end", window.end())).toList();
    }

    private Object[] teacherEligibilityArgs(String tenant, TeachingRequirement requirement, SchoolClass schoolClass,
                                            Map<String, Teacher> teachersByCode,
                                            Map<String, String> teacherCalendarIds) {
        List<Teacher> teachers = new ArrayList<>(teachersByCode.values());
        List<Teacher> active = teachers.stream().filter(this::teacherEligibleForPlanning).toList();
        List<Teacher> subjectQualified = active.stream()
                .filter(teacher -> canTeachSubject(teacher, requirement.getSubject())).toList();
        List<Teacher> levelQualified = subjectQualified.stream()
                .filter(teacher -> canTeachLevel(teacher, schoolClass.getSchoolLevel())).toList();
        List<Teacher> candidateMatched = levelQualified.stream()
                .filter(teacher -> requirement.getCandidateTeacherCodes() == null
                        || requirement.getCandidateTeacherCodes().isEmpty()
                        || requirement.getCandidateTeacherCodes().stream()
                        .anyMatch(code -> same(code, teacher.getCode())))
                .toList();
        List<Teacher> available = candidateMatched.stream()
                .filter(teacher -> teacherCalendarIds.containsKey(normalize(teacher.getCode())))
                .toList();
        // Placeholders of timetable.plan.error.requirement.noTeacher: every check narrows the previous list.
        return new Object[]{label(requirement.getName(), requirement.getCode()),
                label(schoolClass.getName(), schoolClass.getCode()), subjectLabel(tenant, requirement.getSubject()),
                levelLabel(tenant, schoolClass.getSchoolLevel()), teachers.size(),
                teacherStep(active), teacherStep(subjectQualified), teacherStep(levelQualified),
                requirement.getCandidateTeacherCodes() == null || requirement.getCandidateTeacherCodes().isEmpty()
                        ? "—" : requirement.getCandidateTeacherCodes().stream()
                        .map(code -> teachersByCode.containsKey(normalize(code))
                                ? teacherLabel(teachersByCode.get(normalize(code))) : code)
                        .sorted(String.CASE_INSENSITIVE_ORDER).collect(java.util.stream.Collectors.joining(", ")),
                teacherStep(candidateMatched), teacherStep(available)};
    }

    private Object[] roomEligibilityArgs(String tenant, TeachingRequirement requirement, SchoolClass schoolClass,
                                         Integer headcount, List<Room> rooms,
                                         Map<String, String> roomCalendarIds,
                                         Map<Long, Set<String>> equipmentCodesByRoom) {
        List<Room> scheduled = rooms.stream()
                .filter(room -> roomCalendarIds.containsKey(normalize(room.getCode()))).toList();
        List<Room> capacityMatched = scheduled.stream()
                .filter(room -> room.getCapacity() != null && headcount != null
                        && room.getCapacity() >= headcount).toList();
        List<Room> typeMatched = capacityMatched.stream()
                .filter(room -> !StringUtils.hasText(requirement.getRequiredRoomType())
                        || room.getType() != null
                        && room.getType().name().equalsIgnoreCase(requirement.getRequiredRoomType())).toList();
        List<Room> accessibilityMatched = typeMatched.stream()
                .filter(room -> !Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom())
                        || Boolean.TRUE.equals(room.getAccessible())).toList();
        Set<String> requiredEquipment = requirement.getRequiredEquipmentCodes() == null
                ? Set.of() : requirement.getRequiredEquipmentCodes().stream().filter(StringUtils::hasText)
                .map(this::normalize).collect(java.util.stream.Collectors.toSet());
        List<Room> equipmentMatched = accessibilityMatched.stream()
                .filter(room -> equipmentCodesByRoom.getOrDefault(room.getId(), Set.of())
                        .containsAll(requiredEquipment)).toList();
        // Placeholders of timetable.plan.error.requirement.noRoom: every check narrows the previous list.
        return new Object[]{label(requirement.getName(), requirement.getCode()),
                label(schoolClass.getName(), schoolClass.getCode()), rooms.size(), roomStep(scheduled),
                Objects.toString(headcount, "—"), roomStep(capacityMatched),
                StringUtils.hasText(requirement.getRequiredRoomType())
                        ? "i18n:room.type." + requirement.getRequiredRoomType().trim().toUpperCase(Locale.ROOT) : "—",
                roomStep(typeMatched),
                Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom()) ? "✓" : "—",
                roomStep(accessibilityMatched),
                equipmentLabels(tenant, requirement.getRequiredEquipmentCodes()),
                roomStep(equipmentMatched)};
    }

    private String subjectLabel(String tenant, String code) {
        if (!StringUtils.hasText(code) || subjectRepository == null) {
            return Objects.toString(code, "—");
        }
        return subjectRepository.findByTenantAndCode(tenant, code.trim())
                .map(subject -> label(subject.getName(), subject.getCode())).orElse(code);
    }

    private String levelLabel(String tenant, String code) {
        if (!StringUtils.hasText(code)) {
            return "—";
        }
        if (schoolLevelRepository == null) {
            return code;
        }
        return schoolLevelRepository.findByTenantAndCode(tenant, code.trim())
                .map(level -> label(level.getName(), level.getCode())).orElse(code);
    }

    /**
     * A subject takes part unless it is archived or inactive (unknown or unreachable subjects are kept).
     */
    private boolean subjectActive(String tenant, String code, Map<String, Boolean> cache) {
        if (!StringUtils.hasText(code) || subjectRepository == null) {
            return true;
        }
        return cache.computeIfAbsent(code.trim().toLowerCase(Locale.ROOT),
                key -> subjectRepository.findByTenantAndCode(tenant, code.trim())
                        .map(subject -> subject.getStatus() == null
                                || subject.getStatus() == eu.isygoit.enums.IEnumSubjectStatus.Types.ACTIVE)
                        .orElse(true));
    }

    /**
     * A school level takes part unless it is disabled (unknown or unreachable levels are kept).
     */
    private boolean levelEnabled(String tenant, String code, Map<String, Boolean> cache) {
        if (!StringUtils.hasText(code) || schoolLevelRepository == null) {
            return true;
        }
        return cache.computeIfAbsent(code.trim().toLowerCase(Locale.ROOT),
                key -> schoolLevelRepository.findByTenantAndCode(tenant, code.trim())
                        .map(level -> level.getStatus() == null
                                || level.getStatus() == eu.isygoit.enums.IEnumEnabledBinaryStatus.Types.ENABLED)
                        .orElse(true));
    }

    /**
     * "Name (CODE)" of each required equipment, sorted; the code alone when the resource is not found.
     */
    private String equipmentLabels(String tenant, List<String> codes) {
        List<String> wanted = codes == null ? List.of() : codes.stream().filter(StringUtils::hasText)
                .map(String::trim).distinct().toList();
        if (wanted.isEmpty()) {
            return "—";
        }
        Map<String, String> byCode = new HashMap<>();
        resourceRepository.findByTenantAndLowerCodes(tenant,
                        wanted.stream().map(code -> code.toLowerCase(Locale.ROOT)).toList())
                .forEach(resource -> byCode.put(normalize(resource.getCode()),
                        label(resource.getName(), resource.getCode())));
        return wanted.stream().map(code -> byCode.getOrDefault(normalize(code), code))
                .sorted(String.CASE_INSENSITIVE_ORDER).collect(java.util.stream.Collectors.joining(", "));
    }

    private Map<DayOfWeek, DayPlan> dayPlans(TimeTableConfigurationDto configuration, int slotMinutes) {
        Map<DayOfWeek, DayPlan> result = new LinkedHashMap<>();
        List<TimeTableConfigurationDto.DaySchedule> schedules = configuration.getDaySchedules();
        if (schedules == null || schedules.isEmpty()) {
            throw badRequest("week.invalidDay", "The school-wide timetable configuration has no weekly schedules.");
        }
        Set<DayOfWeek> configuredDays = EnumSet.noneOf(DayOfWeek.class);
        for (TimeTableConfigurationDto.DaySchedule schedule : schedules) {
            if (schedule == null || schedule.getDayOfWeek() == null) {
                throw badRequest("week.invalidDay", "Every weekly schedule must specify a day of week.");
            }
            if (!"DEFAULT".equalsIgnoreCase(defaultPattern(schedule.getWeekPattern()))) {
                throw badRequest("week.patternUnsupported",
                        "Plan generation supports only the DEFAULT weekly pattern; " + schedule.getWeekPattern()
                                + " requires alternating-week planning.");
            }
            if (!configuredDays.add(schedule.getDayOfWeek())) {
                throw badRequest("week.invalidDay", "The DEFAULT week pattern contains more than one schedule for "
                        + schedule.getDayOfWeek() + ".");
            }
            if (schedule.getActive() == null) {
                throw badRequest("week.invalidDay", "The DEFAULT schedule for " + schedule.getDayOfWeek()
                        + " must specify whether the day is active.");
            }
            if (!schedule.getActive()) {
                if (schedule.getStartTime() != null || schedule.getEndTime() != null
                        || schedule.getBreaks() != null && !schedule.getBreaks().isEmpty()) {
                    throw badRequest("week.invalidDay", "Inactive DEFAULT day " + schedule.getDayOfWeek()
                            + " has configured hours or breaks.");
                }
                continue;
            }
            if (schedule.getStartTime() == null
                    || schedule.getEndTime() == null || !schedule.getStartTime().isBefore(schedule.getEndTime())) {
                throw badRequest("week.invalidDay", "Active DEFAULT day " + schedule.getDayOfWeek()
                        + " must have start and end times with start before end; configured "
                        + schedule.getStartTime() + "–" + schedule.getEndTime() + ".");
            }
            List<TimeRange> windows = splitAroundBreaks(schedule.getDayOfWeek(),
                    schedule.getStartTime(), schedule.getEndTime(),
                    schedule.getBreaks());
            int longestWindow = windows.stream()
                    .mapToInt(window -> (int) ChronoUnit.MINUTES.between(window.start(), window.end()))
                    .max().orElse(0);
            if (longestWindow < slotMinutes) {
                throw badRequest("week.noSlot", "No teaching period on " + schedule.getDayOfWeek()
                        + " is long enough for a " + slotMinutes + "-minute slot.");
            }
            result.put(schedule.getDayOfWeek(), new DayPlan(schedule.getStartTime(),
                    schedule.getEndTime(), windows));
        }
        if (configuredDays.size() != DayOfWeek.values().length) {
            Set<DayOfWeek> missingDays = EnumSet.allOf(DayOfWeek.class);
            missingDays.removeAll(configuredDays);
            throw badRequest("week.invalidDay",
                    "The DEFAULT week pattern is missing day schedules for " + missingDays + ".");
        }
        if (result.isEmpty()) {
            throw badRequest("week.noActiveDay", "The DEFAULT week pattern has no active school days.");
        }
        return result;
    }

    private int studentCount(String tenant, SchoolClass schoolClass) {
        List<String> students = studentRepository.findCodesInClass(tenant, schoolClass.getCode());
        return students == null ? 0 : students.size();
    }

    private List<TimeRange> splitAroundBreaks(DayOfWeek day, LocalTime start, LocalTime end,
                                              List<TimeTableConfigurationDto.BreakPeriod> breaks) {
        List<TimeRange> result = new ArrayList<>();
        LocalTime cursor = start;
        List<TimeTableConfigurationDto.BreakPeriod> ordered = breaks == null ? List.of()
                : breaks.stream().sorted(Comparator.comparing(
                TimeTableConfigurationDto.BreakPeriod::getStartTime,
                Comparator.nullsFirst(Comparator.naturalOrder()))).toList();
        for (int index = 0; index < ordered.size(); index++) {
            TimeTableConfigurationDto.BreakPeriod period = ordered.get(index);
            if (period == null || period.getType() == null
                    || period.getStartTime() == null || period.getEndTime() == null
                    || !period.getStartTime().isBefore(period.getEndTime())
                    || period.getStartTime().isBefore(start) || period.getEndTime().isAfter(end)
                    || period.getStartTime().isBefore(cursor)) {
                throw badRequest("week.invalidDay", "Break " + (index + 1) + " on DEFAULT day " + day
                        + " is invalid or overlaps another interval: "
                        + (period == null ? "missing break data"
                        : Objects.toString(period.getStartTime(), "missing start") + "–"
                        + Objects.toString(period.getEndTime(), "missing end"))
                        + " within " + start + "–" + end + ".");
            }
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
            int rank = 0;
            for (TimeRange range : entry.getValue().windows()) {
                for (LocalTime start = range.start(); !start.isAfter(range.end().minusMinutes(slotMinutes));
                     start = start.plusMinutes(slotMinutes)) {
                    Instant instantStart = date.atTime(start).atZone(zone).toInstant();
                    Instant instantEnd = date.atTime(range.end()).atZone(zone).toInstant();
                    String id = entry.getKey().name().toLowerCase(Locale.ROOT) + "-"
                            + start.toString().replace(":", "");
                    Slot slot = new Slot(id, "lesson-start", start + " " + entry.getKey(),
                            instantStart, instantEnd, rank++ * SLOT_RANK_COST, Map.of());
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
                // Dated unavailabilities (leave, absence) are not part of the recurring weekly template.
                available = subtract(available, blocked);
            }
            available.forEach(window -> result.add(recurring(day, window)));
        }
        return result;
    }

    /**
     * The timetable is a recurring weekly template: a room follows its configured weekly ranges (day, start, end)
     * of the school year. Without any range the room is available on every active school day. Validity dates,
     * closed dates and public holidays are deliberately not part of the weekly plan.
     */
    private List<RecurringWindow> roomWindows(Room room, Map<DayOfWeek, DayPlan> dayPlans, SchoolYear year) {
        List<RoomAvailabilityPeriod> periods = room.getAvailabilityPeriods() == null ? List.of()
                : room.getAvailabilityPeriods().stream()
                .filter(period -> period != null && period.getDayOfWeek() != null
                        && period.getStartTime() != null && period.getEndTime() != null
                        && period.getStartTime().isBefore(period.getEndTime())
                        && period.getSchoolYear() != null
                        && period.getSchoolYear().equalsIgnoreCase(year.getCode()))
                .toList();
        List<RecurringWindow> result = new ArrayList<>();
        dayPlans.forEach((day, plan) -> {
            List<TimeRange> windows = plan.windows();
            if (!periods.isEmpty()) {
                windows = intersect(windows, periods.stream()
                        .filter(period -> period.getDayOfWeek() == day)
                        .map(period -> new TimeRange(period.getStartTime(), period.getEndTime()))
                        .toList());
            }
            windows.forEach(window -> result.add(recurring(day, window)));
        });
        return result;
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
        return defaultDay == null || !Boolean.FALSE.equals(defaultDay.getWorking());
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
                                       Map<String, String> roomCalendarIds,
                                       Map<Long, Set<String>> equipmentCodesByRoom) {
        Set<String> requiredEquipmentCodes = requirement.getRequiredEquipmentCodes() == null
                ? Set.of() : requirement.getRequiredEquipmentCodes().stream().filter(StringUtils::hasText)
                .map(this::normalize).collect(java.util.stream.Collectors.toSet());
        return rooms.stream()
                .filter(room -> roomCalendarIds.containsKey(normalize(room.getCode())))
                .filter(room -> room.getCapacity() != null && headcount != null && room.getCapacity() >= headcount)
                .filter(room -> !StringUtils.hasText(requirement.getRequiredRoomType())
                        || room.getType() != null
                        && room.getType().name().equalsIgnoreCase(requirement.getRequiredRoomType()))
                .filter(room -> !Boolean.TRUE.equals(requirement.getRequiresAccessibleRoom())
                        || Boolean.TRUE.equals(room.getAccessible()))
                .filter(room -> equipmentCodesByRoom.getOrDefault(room.getId(), Set.of())
                        .containsAll(requiredEquipmentCodes))
                .map(room -> ROOM_RESOURCE + room.getCode())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    private Map<Long, Set<String>> roomEquipmentCodesByRoom(String tenant) {
        List<IEnumResourceCategory.Types> categories = List.of(
                IEnumResourceCategory.Types.EQUIPEMENT_PEDAGOGIQUE,
                IEnumResourceCategory.Types.MATERIEL_PEDAGOGIQUE,
                IEnumResourceCategory.Types.INFORMATIQUE,
                IEnumResourceCategory.Types.AUDIOVISUEL,
                IEnumResourceCategory.Types.MOBILIER);
        List<IEnumResourceStatus.Types> statuses = List.of(
                IEnumResourceStatus.Types.AVAILABLE, IEnumResourceStatus.Types.ASSIGNED);
        Map<Long, Set<String>> result = new HashMap<>();
        resourceRepository.findRoomEquipmentByTenant(tenant, categories, statuses).stream()
                .filter(resource -> resource.getRoomId() != null && StringUtils.hasText(resource.getCode()))
                .forEach(resource -> result.computeIfAbsent(resource.getRoomId(), key -> new HashSet<>())
                        .add(normalize(resource.getCode())));
        return result;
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

    /**
     * Teachers or rooms that are the only candidates of more lessons than they can give in a week: each lesson has
     * a candidate and every resource looks free enough on its own, yet the group cannot hold them all.
     */
    private List<TimetablePlanException> capacityProblems(String tenant, Horizon horizon, List<Slot> slots,
                                                          List<Calendar> calendars, List<Resource> resources,
                                                          List<Task> tasks, List<Constraint> constraints) {
        List<TimetableGroupCapacity.Shortage> shortages = TimetableGroupCapacity.find(
                horizon, slots, calendars, resources, tasks, constraints);
        if (shortages.isEmpty()) {
            return List.of();
        }
        String language = requestLanguage();
        Map<String, Resource> resourcesById = new HashMap<>();
        resources.forEach(resource -> resourcesById.put(resource.id(), resource));
        Map<String, String> subjectLabels = new HashMap<>();
        List<TimetablePlanException> problems = new ArrayList<>();
        for (TimetableGroupCapacity.Shortage shortage : shortages) {
            boolean teachers = TimetableGroupCapacity.TEACHER_ROLE.equals(shortage.role());
            List<String> names = shortage.resourceIds().stream()
                    .map(id -> {
                        Resource resource = resourcesById.get(id);
                        return resource != null && StringUtils.hasText(resource.name()) ? resource.name() : id;
                    })
                    .sorted().toList();
            Map<String, Long> sessionsBySubject = new TreeMap<>();
            for (Task task : shortage.tasks()) {
                Object code = task.attributes().get("subjectCode");
                String subject = code == null ? Objects.toString(task.name(), task.id())
                        : subjectLabels.computeIfAbsent(code.toString(), key -> subjectLabel(tenant, key));
                sessionsBySubject.merge(subject, 1L, Long::sum);
            }
            List<String> subjects = sessionsBySubject.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry::getKey))
                    .limit(CAPACITY_LISTED_SUBJECTS)
                    .map(entry -> entry.getKey() + " × " + entry.getValue()).toList();
            long deficit = Math.max(1, shortage.deficitMinutes());
            int sessions = shortage.tasks().size();
            double averageSession = (double) shortage.demandMinutes() / sessions;
            double averageSupply = (double) shortage.supplyMinutes() / names.size();
            long missingSessions = Math.max(1, (long) Math.ceil(deficit / averageSession));
            long missingResources = averageSupply > 0 ? Math.max(1, (long) Math.ceil(deficit / averageSupply)) : 1;
            String listedNames = String.join(", ", names.subList(0, Math.min(names.size(), CAPACITY_LISTED_NAMES)))
                    + (names.size() > CAPACITY_LISTED_NAMES ? ", … (+" + (names.size() - CAPACITY_LISTED_NAMES) + ")" : "");
            String listedSubjects = String.join("\n- ", subjects)
                    + (sessionsBySubject.size() > subjects.size() ? "\n- …" : "");
            Object[] args = {String.valueOf(names.size()), listedNames, listedSubjects, String.valueOf(sessions),
                    duration(language, shortage.demandMinutes()), duration(language, shortage.supplyMinutes()),
                    duration(language, deficit), String.valueOf(missingSessions), String.valueOf(missingResources)};
            String code = teachers ? "capacity.teachers" : "capacity.rooms";
            problems.add(badRequest(code, args, (teachers ? "Not enough teacher time: " : "Not enough room time: ")
                    + names.size() + (teachers ? " teachers" : " rooms") + " can host these " + sessions
                    + " lessons, which need " + args[4] + " per week, but offer only " + args[5]
                    + " (" + args[6] + " short, about " + missingSessions + " lessons): " + listedNames + "."));
        }
        return problems;
    }

    private TimetablePlanException badRequest(String code, String message) {
        return new TimetablePlanException(HttpStatus.BAD_REQUEST, code, withCorrection(code, message));
    }

    private TimetablePlanException badRequest(String code, Object[] args, String message) {
        return new TimetablePlanException(HttpStatus.BAD_REQUEST, code, withCorrection(code, message), args);
    }

    private String withCorrection(String code, String message) {
        String language = requestLanguage();
        String correction = switch (code) {
            case "request.invalid" -> translated(language, "Provide a schoolYear and a unique clientRef, then retry.",
                    "Renseignez schoolYear et une référence client (clientRef) unique, puis réessayez.",
                    "أدخل schoolYear ومرجع عميل فريداً (clientRef)، ثم أعد المحاولة.");
            case "scope.siteSpecific" -> translated(language,
                    "Select the school-wide scope; site-specific timetable generation is not supported.",
                    "Sélectionnez le périmètre de l'établissement ; la génération par site n'est pas prise en charge.",
                    "اختر نطاق المدرسة بالكامل؛ إنشاء الجداول لنطاق موقع محدد غير مدعوم.");
            case "year.unknown" -> translated(language, "Choose an existing school year belonging to this school.",
                    "Choisissez une année scolaire existante de cet établissement.",
                    "اختر سنة دراسية موجودة تابعة لهذه المدرسة.");
            case "year.dates" -> translated(language, "Set valid start and end dates for the school year.",
                    "Renseignez des dates de début et de fin valides pour l'année scolaire.",
                    "حدّد تاريخي بداية ونهاية صالحين للسنة الدراسية.");
            case "config.required" -> translated(language,
                    "Create and save the school-wide recurring timetable configuration first.",
                    "Créez et enregistrez d'abord la configuration hebdomadaire récurrente de l'établissement.",
                    "أنشئ واحفظ أولاً إعداد الجدول الأسبوعي المتكرر للمدرسة.");
            case "timezone.missing", "timezone.invalid" -> translated(language,
                    "Set a valid IANA time-zone identifier on the school-wide configuration.",
                    "Renseignez un identifiant de fuseau horaire IANA valide dans la configuration de l'établissement.",
                    "عيّن معرّف منطقة زمنية صالحاً وفق IANA في إعداد المدرسة.");
            case "slot.invalid" -> translated(language,
                    "Set the slot duration to a whole number of minutes from 1 through 1440.",
                    "Définissez une durée de créneau entière comprise entre 1 et 1440 minutes.",
                    "حدّد مدة فترة بعدد صحيح من الدقائق بين 1 و1440.");
            case "week.patternUnsupported" -> translated(language,
                    "Use a single DEFAULT weekly pattern; alternating A/B patterns require a separate planning cycle.",
                    "Utilisez un seul modèle hebdomadaire DEFAULT ; les semaines A/B nécessitent un cycle de planification distinct.",
                    "استخدم نمطاً أسبوعياً واحداً من نوع DEFAULT؛ يتطلب التناوب A/B دورة تخطيط منفصلة.");
            case "week.invalidDay" -> translated(language,
                    "Define each DEFAULT weekday exactly once and correct its active hours and non-overlapping breaks.",
                    "Définissez chaque jour DEFAULT une seule fois et corrigez ses horaires actifs et pauses sans chevauchement.",
                    "عرّف كل يوم ضمن DEFAULT مرة واحدة، وصحّح ساعات العمل والاستراحات دون تداخل.");
            case "week.noActiveDay" -> translated(language,
                    "Mark at least one DEFAULT weekday as active and give it valid teaching hours.",
                    "Activez au moins un jour DEFAULT et renseignez des horaires de cours valides.",
                    "فعّل يوماً واحداً على الأقل ضمن DEFAULT وحدّد ساعات تدريس صالحة.");
            case "week.noSlot" -> translated(language,
                    "Lengthen a teaching window, shorten its breaks, or reduce the configured slot duration.",
                    "Allongez une plage de cours, raccourcissez ses pauses ou réduisez la durée de créneau configurée.",
                    "وسّع فترة التدريس أو قصّر الاستراحات أو قلّل مدة الفترة المحددة.");
            case "classes.none" ->
                    translated(language, "Add or activate at least one class in the selected school year.",
                            "Ajoutez ou activez au moins une classe pour l'année scolaire sélectionnée.",
                            "أضف أو فعّل صفاً واحداً على الأقل في السنة الدراسية المحددة.");
            case "requirements.none" -> translated(language,
                    "Add at least one valid teaching requirement for the selected school year.",
                    "Ajoutez au moins une exigence d'enseignement valide pour l'année scolaire sélectionnée.",
                    "أضف متطلب تدريس صالحاً واحداً على الأقل للسنة الدراسية المحددة.");
            case "requirement.invalid" -> translated(language,
                    "Set positive weekly session counts and a positive session duration; session limits must not exceed the weekly count.",
                    "Renseignez un nombre hebdomadaire et une durée de séance positifs ; les limites ne doivent pas dépasser le nombre hebdomadaire.",
                    "حدّد عدداً أسبوعياً ومدة حصة موجبين؛ يجب ألا تتجاوز الحدود العدد الأسبوعي.");
            case "requirement.noClass" -> translated(language,
                    "Add an active class at the requirement's school level or correct the requirement's level.",
                    "Ajoutez une classe active au niveau scolaire de l'exigence ou corrigez le niveau de celle-ci.",
                    "أضف صفاً نشطاً في المستوى الدراسي للمتطلب أو صحّح مستوى المتطلب.");
            case "requirement.noTeacher" -> translated(language,
                    "Activate a qualified teacher, match the subject and school level, and check teacher candidates and recurring availability.",
                    "Activez un enseignant qualifié, vérifiez la matière et le niveau, puis contrôlez les candidats et disponibilités récurrentes.",
                    "فعّل معلماً مؤهلاً، وطابق المادة والمستوى، وتحقق من المرشحين والتوافر المتكرر.");
            case "requirement.noRoom" -> translated(language,
                    "Provide an available room matching the required type, capacity, accessibility, equipment, and recurring availability.",
                    "Mettez à disposition une salle correspondant au type, à la capacité, à l'accessibilité, aux équipements et aux disponibilités récurrentes requis.",
                    "وفّر قاعة متاحة تطابق النوع والسعة وإمكانية الوصول والتجهيزات والتوافر المتكرر المطلوب.");
            case "requirement.noSlot" -> translated(language,
                    "Increase the teaching window or reduce the requirement's session duration so at least one slot can contain it.",
                    "Allongez la plage de cours ou réduisez la durée de séance afin qu'au moins un créneau puisse la contenir.",
                    "وسّع فترة التدريس أو قلّل مدة الحصة ليتمكن نطاق زمني واحد على الأقل من استيعابها.");
            case "classes.uncovered" -> translated(language,
                    "Add a teaching requirement for every active class at its school level.",
                    "Ajoutez une exigence d'enseignement pour chaque classe active, au niveau scolaire correspondant.",
                    "أضف متطلب تدريس لكل صف نشط في مستواه الدراسي.");
            case "capacity.teachers" -> translated(language,
                    "Qualify more teachers for these subjects, widen their working days and hours, or reduce the weekly sessions of the requirements concerned.",
                    "Qualifiez davantage d'enseignants pour ces matières, élargissez leurs jours et horaires de travail, ou réduisez les séances hebdomadaires des exigences concernées.",
                    "أهّل مزيداً من المعلمين لهذه المواد، أو وسّع أيام عملهم وساعاته، أو قلّل الحصص الأسبوعية للمتطلبات المعنية.");
            case "capacity.rooms" -> translated(language,
                    "Make more rooms of the required type available, widen their weekly availability, or reduce the weekly sessions of the requirements concerned.",
                    "Mettez à disposition davantage de salles du type requis, élargissez leurs disponibilités hebdomadaires, ou réduisez les séances hebdomadaires des exigences concernées.",
                    "وفّر مزيداً من القاعات من النوع المطلوب، أو وسّع توافرها الأسبوعي، أو قلّل الحصص الأسبوعية للمتطلبات المعنية.");
            default -> translated(language,
                    "Correct the indicated value and review the field path and constraints in the error detail.",
                    "Corrigez la valeur indiquée et vérifiez le chemin du champ et les contraintes dans le détail.",
                    "صحّح القيمة المشار إليها وراجع مسار الحقل والقيود في تفاصيل الخطأ.");
        };
        return message + "\n#> " + translated(language, "How to fix", "Comment corriger", "طريقة التصحيح")
                + "\n- " + correction;
    }

    /**
     * What a demand level of the configuration means for the request (see {@link #profile(int)}).
     *
     * @param comfort     the comfort objective and the soft preferences are sent
     * @param sameTeacher one teacher for all the sessions of a class and requirement
     * @param strict      that rule is mandatory instead of relaxable, and the request is never simplified afterwards
     * @param seconds     default time limit
     * @param gap         relative gap at which the search stops
     */
    record Profile(boolean comfort, boolean sameTeacher, boolean strict, int seconds, double gap) {
    }

    private record TimeRange(LocalTime start, LocalTime end) {
    }

    private record DayPlan(LocalTime start, LocalTime end, List<TimeRange> windows) {
    }
}
