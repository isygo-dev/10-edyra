package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.request.*;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.i18n.service.LocaleService;
import eu.isygoit.model.*;
import eu.isygoit.repository.*;
import eu.isygoit.service.ITimeTableConfigurationService;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Function;

public final class PlanRequestAssembler {

    private final ITimeTableConfigurationService configurationService;
    private final SchoolYearRepository schoolYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final TeachingRequirementRepository requirementRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherPlanningProfileRepository profileRepository;
    private final RoomRepository roomRepository;
    private final LabelCatalog labels;
    private final SchoolPlanningData schoolPlanningData;
    /** Plan core load metric of the teacher daily limit; TICKS keeps the historic behaviour. */
    private String teacherLoadMetric = "TICKS";

    public PlanRequestAssembler(ITimeTableConfigurationService configurationService,
                                SchoolYearRepository schoolYearRepository,
                                SchoolClassRepository schoolClassRepository,
                                TeachingRequirementRepository requirementRepository,
                                TeacherRepository teacherRepository,
                                TeacherPlanningProfileRepository profileRepository,
                                RoomRepository roomRepository,
                                LocaleService localeService,
                                SchoolPlanningData schoolPlanningData) {
        this.configurationService = configurationService;
        this.schoolYearRepository = schoolYearRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.requirementRepository = requirementRepository;
        this.teacherRepository = teacherRepository;
        this.profileRepository = profileRepository;
        this.roomRepository = roomRepository;
        this.labels = new LabelCatalog(localeService);
        this.schoolPlanningData = schoolPlanningData;
    }

    /**
     * Sets the plan core load metric of the teacher daily limit (TICKS, NET_TICKS or NET_TICKS_SPLIT). Lessons carry
     * no breaks, so all three give the same limit today; the option lets a deployment align with other plan core
     * clients and be ready when lesson breaks are modelled. Unsupported values mean TICKS.
     */
    public void setTeacherLoadMetric(String teacherLoadMetric) {
        this.teacherLoadMetric = teacherLoadMetric == null ? "TICKS" : teacherLoadMetric;
    }

    /**
     * The metric of the teacher daily limit: the timetable configuration when it names a supported one, otherwise the
     * deployment default, otherwise TICKS (the historic behaviour).
     */
    static String resolveTeacherLoadMetric(String configured, String deploymentDefault) {
        if (configured != null && SchoolResourceBuilder.isSupportedLoadMetric(configured)) {
            return SchoolResourceBuilder.normalizeLoadMetric(configured);
        }
        return SchoolResourceBuilder.normalizeLoadMetric(deploymentDefault);
    }

    /**
     * What the weekly-template request leaves out, so the pre-check can say so instead of the user discovering it when
     * the post-hoc validation rejects the plan: teachers and rooms with no usable weekly availability are not offered to
     * the solver at all, and dated unavailability (specific dates) cannot be expressed in a one-week horizon.
     */
    private static List<eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto> availabilityNotes(
            Map<String, Teacher> teachersByCode, Map<String, TeacherPlanningProfile> profilesByTeacher,
            List<Room> rooms, SchoolResourceBuilder.BuiltResources built, LabelCatalog labels) {
        List<eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto> notes = new ArrayList<>();
        List<String> droppedTeachers = teachersByCode.values().stream()
                .filter(EligibilityBuilder::teacherEligibleForPlanning)
                .filter(teacher -> !built.teacherCalendarIds().containsKey(normalize(teacher.getCode())))
                .map(labels::teacherLabel).sorted(String.CASE_INSENSITIVE_ORDER).toList();
        addNote(notes, "TEACHER_NO_AVAILABILITY", "timetable.plan.precheck.check.teacherNoAvailability",
                droppedTeachers, "timetable.plan.precheck.note.dropped", "timetable.plan.precheck.fix.availability");
        List<String> droppedRooms = rooms.stream()
                .filter(room -> !built.roomCalendarIds().containsKey(normalize(room.getCode())))
                .map(room -> labels.label(room.getName(), room.getCode()))
                .sorted(String.CASE_INSENSITIVE_ORDER).toList();
        addNote(notes, "ROOM_NO_AVAILABILITY", "timetable.plan.precheck.check.roomNoAvailability",
                droppedRooms, "timetable.plan.precheck.note.dropped", "timetable.plan.precheck.fix.availability");
        List<String> dated = profilesByTeacher.values().stream()
                .filter(profile -> profile.getDatedUnavailabilities() != null
                        && !profile.getDatedUnavailabilities().isEmpty())
                .map(TeacherPlanningProfile::getTeacher).filter(Objects::nonNull)
                .sorted(String.CASE_INSENSITIVE_ORDER).toList();
        addNote(notes, "DATED_UNAVAILABILITY_NOT_APPLIED", "timetable.plan.precheck.check.datedUnavailability",
                dated, "timetable.plan.precheck.note.weeklyTemplate", "timetable.plan.precheck.fix.validate");
        return notes;
    }

    /**
     * Weekly capacity in minutes of every teacher resource (calendar windows minus breaks, capped by the weekly load
     * limit); a teacher whose capacity cannot be computed (dated windows) is left out, i.e. unlimited.
     */
    private static Map<String, Long> teacherCapacityMinutes(List<Resource> resources, List<Calendar> calendars,
                                                            int tickSeconds) {
        Map<String, Calendar> calendarsById = new LinkedHashMap<>();
        calendars.forEach(calendar -> calendarsById.putIfAbsent(calendar.id(), calendar));
        Map<String, Long> result = new LinkedHashMap<>();
        for (Resource resource : resources) {
            if (!"teacher".equalsIgnoreCase(resource.typeId())) {
                continue;
            }
            Long seconds = PlanPrecheck.weeklyCapacitySeconds(resource, calendarsById, tickSeconds);
            if (seconds != null) {
                result.put(resource.id(), seconds / 60);
            }
        }
        return result;
    }

    private static void addNote(List<eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto> notes, String code,
                                String labelKey, List<String> names, String detailKey, String fixKey) {
        if (names.isEmpty()) {
            return;
        }
        String scope = names.size() <= 5 ? String.join(", ", names)
                : String.join(", ", names.subList(0, 5)) + " … (+" + (names.size() - 5) + ")";
        notes.add(new eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto(code, "WARNING", labelKey, scope,
                (long) names.size(), null, detailKey, fixKey,
                eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto.UNIT_COUNT));
    }

    private static <T> Map<String, T> indexByCode(List<T> values, Function<T, String> code) {
        Map<String, T> result = new LinkedHashMap<>();
        values.forEach(value -> result.put(normalize(code.apply(value)), value));
        return result;
    }

    private static TimetablePlanException badRequest(String code, String message) {
        return new TimetablePlanException(HttpStatus.BAD_REQUEST, code, message);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    public AssembledRequest create(
            String tenant, eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto input, PlanMode mode) {
        java.util.Objects.requireNonNull(mode, "mode");
        if (mode == PlanMode.REOPTIMIZE) {
            throw badRequest("mode.reoptimizeUnsupported",
                    "Re-optimization mode is not available for timetable generation yet.");
        }
        if (input == null || !StringUtils.hasText(input.getSchoolYear())
                || !StringUtils.hasText(input.getClientRef())) {
            throw badRequest("request.invalid", "schoolYear and clientRef are required.");
        }
        if (StringUtils.hasText(input.getSite())) {
            throw badRequest("scope.siteSpecific",
                    "Year-wide timetable generation is not supported for a site-specific scope.");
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
            throw badRequest("config.required",
                    "A school-wide timetable configuration is required before generation.");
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
        int generationLevel = PlanGenerationPolicy.levelOf(configuration);
        PlanGenerationPolicy.Profile levelProfile = PlanGenerationPolicy.profile(generationLevel);
        boolean simplified = mode == PlanMode.ESSENTIAL || !levelProfile.comfort();
        Map<DayOfWeek, DayPlan> dayPlans = SchoolWeekBuilder.build(
                configuration, configuration.getSlotDurationMinutes());

        List<SchoolClass> yearClasses = schoolClassRepository.findByTenantAndSchoolYear(tenant, year.getCode()).stream()
                .filter(schoolClass -> schoolClass.getStatus() == IEnumClassStatus.Types.ACTIVE)
                .sorted(Comparator.comparing(SchoolClass::getCode, String.CASE_INSENSITIVE_ORDER))
                .toList();

        List<TeachingRequirement> yearRequirements = requirementRepository.findAllByTenantAndSchoolYear(tenant, year.getCode());

        Map<String, TeacherPlanningProfile> profilesByTeacher = indexByCode(profileRepository.findAllWithRulesByTenantAndSchoolYear(tenant, year.getCode()),
                TeacherPlanningProfile::getTeacher);

        Map<String, Teacher> teachersByCode = indexByCode(teacherRepository.findScheduleCandidatesByTenant(tenant), Teacher::getCode);

        List<Room> rooms = roomRepository.findScheduleCandidatesByTenant(tenant).stream()
                .filter(room -> room.getStatus() == IEnumRoomStatus.Types.AVAILABLE)
                .toList();

        SchoolPlanningData.Snapshot planningData = schoolPlanningData.load(tenant, yearClasses, yearRequirements);
        List<SchoolClass> classes = yearClasses.stream()
                .filter(schoolClass -> planningData.levelEnabledByCode()
                        .getOrDefault(normalize(schoolClass.getSchoolLevel()), true))
                .toList();
        if (classes.isEmpty()) {
            throw badRequest("classes.none", "The selected school year has no active classes.");
        }
        List<TeachingRequirement> requirements = yearRequirements.stream()
                .filter(requirement -> planningData.subjectActiveByCode()
                        .getOrDefault(normalize(requirement.getSubject()), true))
                .filter(requirement -> planningData.levelEnabledByCode()
                        .getOrDefault(normalize(requirement.getSchoolLevel()), true))
                .toList();
        if (requirements.isEmpty()) {
            throw badRequest("requirements.none",
                    "No teaching requirements are configured for the selected school year.");
        }

        LocalDate weekStartDate = year.getStartDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        Horizon horizon = PlanHorizonBuilder.build(weekStartDate, zone, configuration.getSlotDurationMinutes(),
                year.getCode(), dayPlans, requirements, profilesByTeacher.values(), rooms);
        SchoolSlotBuilder.BuiltSlots builtSlots = SchoolSlotBuilder.build(
                dayPlans, weekStartDate, zone, configuration.getSlotDurationMinutes());
        List<Slot> slots = builtSlots.all();
        SchoolResourceBuilder.BuiltResources builtResources = SchoolResourceBuilder.build(
                classes, teachersByCode, profilesByTeacher, rooms, dayPlans, weekStartDate, zone,
                horizon.tickSeconds(), year,
                labels, simplified, resolveTeacherLoadMetric(configuration.getTeacherLoadMetric(), teacherLoadMetric));
        List<Calendar> calendars = new ArrayList<>(builtResources.calendars());
        List<Resource> resources = new ArrayList<>(builtResources.resources());
        RequirementPlanBuilder.BuiltRequirements builtRequirements = RequirementPlanBuilder.build(
                requirements, classes, teachersByCode, rooms, builtResources.teacherCalendarIds(),
                builtResources.roomCalendarIds(), planningData.classSizes(), planningData.equipmentCodesByRoom(),
                dayPlans, builtSlots.byDay(), configuration, horizon, year, weekStartDate, zone, planningData,
                labels, simplified, levelProfile.strict(),
                // the simplified retry (ESSENTIAL) is the escape hatch: it restores the full room / teacher freedom
                mode != PlanMode.ESSENTIAL,
                true,
                // one teacher per (requirement, class) chosen up front: fast and balanced levels only
                mode != PlanMode.ESSENTIAL
                        && levelProfile.solverProfile() != eu.isygoit.dto.request.SolverOptions.SolverProfile.OPTIMAL_QUALITY,
                teacherCapacityMinutes(resources, calendars, horizon.tickSeconds()));
        List<Constraint> constraints = new ArrayList<>(builtResources.constraints());
        constraints.addAll(builtRequirements.constraints());
        RequirementPlanBuilder.throwIfInvalid(builtRequirements, planningData, horizon, slots,
                calendars, resources, constraints, labels);

        PlanningMeta meta = new PlanningMeta(input.getClientRef().trim(), "2.0", "school-timetable",
                labels.localeTag(), configuration.getTimeZone());
        List<Objective> objectives = ObjectiveBuilder.build(simplified, levelProfile.strict());
        int levelSeconds = PlanGenerationPolicy.timeLimitSeconds(input, levelProfile.seconds());
        int seconds = mode == PlanMode.ESSENTIAL ? PlanGenerationPolicy.retrySeconds(levelSeconds) : levelSeconds;
        double gap = mode == PlanMode.ESSENTIAL
                ? PlanGenerationPolicy.ESSENTIAL_GAP_TOLERANCE : levelProfile.gap();
        boolean reproducible = Boolean.TRUE.equals(configuration.getGenerationReproducible());
        SolverOptions options = new SolverOptions(SolverOptions.ENGINE_CP_SAT, seconds, 8, 42L,
                false, List.of(), reproducible, null, gap, null, null, null, null, false,
                levelProfile.feasibilityMode(), 0, levelProfile.solverProfile());
        PlanningRequest request = new PlanningRequest(meta, null, horizon, slots, calendars, List.of(), resources,
                builtRequirements.tasks(), constraints, objectives, options,
                // warm start: unlocked hint from a greedy heuristic (the solver repairs/ignores what is wrong)
                GreedyHintBuilder.build(builtRequirements.tasks(), slots, horizon.tickSeconds()));
        return new AssembledRequest(request, PlanGenerationPolicy.profileName(generationLevel),
                availabilityNotes(teachersByCode, profilesByTeacher, rooms, builtResources, labels));
    }

    public record AssembledRequest(PlanningRequest request, String profile,
                                   List<eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto> notes) {
        public AssembledRequest {
            notes = notes == null ? List.of() : List.copyOf(notes);
        }

        public AssembledRequest(PlanningRequest request, String profile) {
            this(request, profile, List.of());
        }
    }

}
