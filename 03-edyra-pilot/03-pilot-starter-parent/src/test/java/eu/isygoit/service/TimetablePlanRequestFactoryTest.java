package eu.isygoit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.PrecedenceRef;
import eu.isygoit.dto.request.SolverOptions;
import eu.isygoit.enums.*;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.i18n.service.LocaleService;
import eu.isygoit.model.*;
import eu.isygoit.repository.*;
import eu.isygoit.service.plan.request.PlanMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimetablePlanRequestFactoryTest {

    private Locale originalLocale;

    @BeforeEach
    void useEnglishLocale() {
        originalLocale = LocaleContextHolder.getLocale();
        LocaleContextHolder.setLocale(Locale.ENGLISH);
    }

    @AfterEach
    void restoreLocale() {
        LocaleContextHolder.setLocale(originalLocale);
    }

    private static TimeTablePlanGenerationRequestDto request(int seconds) {
        return new TimeTablePlanGenerationRequestDto("Y", null, "r", seconds);
    }

    private TimetablePlanRequestFactory factory() {
        return new TimetablePlanRequestFactory(
                mock(ITimeTableConfigurationService.class),
                mock(SchoolYearRepository.class),
                mock(SchoolClassRepository.class),
                mock(StudentRepository.class),
                mock(TeachingRequirementRepository.class),
                mock(TeacherRepository.class),
                mock(TeacherPlanningProfileRepository.class),
                mock(RoomRepository.class),
                mock(ResourceRepository.class),
                localeService());
    }

    private LocaleService localeService() {
        LocaleService service = mock(LocaleService.class);
        when(service.getMessage(anyString(), any(Locale.class))).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return key.endsWith(".hour") ? "h" : key.endsWith(".minute") ? "min" : key;
        });
        return service;
    }

    @Test
    void consecutiveSessionsFormOnlyTheConfiguredAdjacentBlock() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(42L);
        requirement.setConsecutiveSlots(2);
        TimetablePlanRequestFactory factory = factory();

        assertEquals(List.of(), factory.consecutiveSessionPredecessors(requirement, 1, "7A"));
        assertEquals(List.of(new PrecedenceRef("requirement-42-session-1-class-7A",
                        PrecedenceRef.Type.FINISH_START, 0, 0, null)),
                factory.consecutiveSessionPredecessors(requirement, 2, "7A"));
        assertEquals(List.of(), factory.consecutiveSessionPredecessors(requirement, 3, "7A"));
    }

    @Test
    void oneConsecutiveSlotDoesNotAddPrecedenceEdges() {
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(42L);
        requirement.setConsecutiveSlots(1);

        assertEquals(List.of(), factory().consecutiveSessionPredecessors(requirement, 2, "7A"));
    }

    @Test
    void reoptimizationModeFailsWithLocalizedUnsupportedModeError() {
        TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                () -> factory().create("school-a", request(30), PlanMode.REOPTIMIZE));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getHttpStatus());
        assertTrue(exception.getMsgLocale().endsWith("mode.reoptimizeUnsupported"));
    }

    @Test
    void schoolResourcesAndSerializedPlanningRequestRemainEquivalentForTheSameMockInput() throws Exception {
        ITimeTableConfigurationService configurationService = mock(ITimeTableConfigurationService.class);
        SchoolYearRepository schoolYears = mock(SchoolYearRepository.class);
        SchoolClassRepository schoolClasses = mock(SchoolClassRepository.class);
        StudentRepository students = mock(StudentRepository.class);
        TeachingRequirementRepository requirements = mock(TeachingRequirementRepository.class);
        TeacherRepository teachers = mock(TeacherRepository.class);
        TeacherPlanningProfileRepository profiles = mock(TeacherPlanningProfileRepository.class);
        RoomRepository rooms = mock(RoomRepository.class);
        ResourceRepository resources = mock(ResourceRepository.class);

        SchoolYear schoolYear = new SchoolYear();
        schoolYear.setCode("YEAR-1");
        schoolYear.setStartDate(LocalDate.of(2026, 1, 5));
        schoolYear.setEndDate(LocalDate.of(2026, 1, 5));
        when(schoolYears.findByTenantAndCode("school-a", "YEAR-1")).thenReturn(Optional.of(schoolYear));

        TimeTableConfigurationDto configuration = new TimeTableConfigurationDto();
        configuration.setTimeZone("UTC");
        configuration.setSlotDurationMinutes(60);
        configuration.setDaySchedules(List.of(
                inactiveDay(DayOfWeek.SUNDAY),
                new TimeTableConfigurationDto.DaySchedule(null, "DEFAULT", DayOfWeek.MONDAY, true,
                        LocalTime.of(9, 0), LocalTime.of(11, 0), List.of()),
                inactiveDay(DayOfWeek.TUESDAY),
                inactiveDay(DayOfWeek.WEDNESDAY),
                inactiveDay(DayOfWeek.THURSDAY),
                inactiveDay(DayOfWeek.FRIDAY),
                inactiveDay(DayOfWeek.SATURDAY)));
        configuration.setExceptions(List.of(
                new TimeTableConfigurationDto.CalendarException(null, LocalDate.of(2026, 1, 5),
                        TimeTableConfigurationDto.CalendarExceptionType.SPECIAL_HOURS,
                        LocalTime.of(9, 0), LocalTime.of(10, 0), null),
                new TimeTableConfigurationDto.CalendarException(null, LocalDate.of(2026, 1, 6),
                        TimeTableConfigurationDto.CalendarExceptionType.SCHOOL_CLOSED, null, null, null)));
        when(configurationService.findByScope("school-a", "YEAR-1", null)).thenReturn(configuration);

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setCode("SCLS000001");
        schoolClass.setName("Class 1");
        schoolClass.setSchoolYear("YEAR-1");
        schoolClass.setSchoolLevel("LEVEL-1");
        schoolClass.setMaxStudents(25);
        schoolClass.setStatus(IEnumClassStatus.Types.ACTIVE);
        when(schoolClasses.findByTenantAndSchoolYear("school-a", "YEAR-1")).thenReturn(List.of(schoolClass));

        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(1L);
        requirement.setCode("TRQ000008");
        requirement.setName("Mathematics");
        requirement.setSchoolYear("YEAR-1");
        requirement.setSchoolLevel("LEVEL-1");
        requirement.setSubject("MATH");
        requirement.setSessionsPerWeek(1);
        requirement.setSessionDurationMinutes(60);
        requirement.setRequiredRoomType("CLASSROOM");
        requirement.setCandidateTeacherCodes(List.of());
        when(requirements.findAllByTenantAndSchoolYear("school-a", "YEAR-1"))
                .thenReturn(List.of(requirement));

        Teacher teacherWithUnspecifiedDay = teacher("TEACHER-1");
        Teacher teacherWithoutProfile = teacher("TEACHER-2");
        when(teachers.findScheduleCandidatesByTenant("school-a"))
                .thenReturn(List.of(teacherWithUnspecifiedDay, teacherWithoutProfile));
        TeacherPlanningProfile profile = new TeacherPlanningProfile();
        profile.setTeacher("TEACHER-1");
        profile.setWorkingDays(Set.of(new TeacherWorkingDay("DEFAULT", DayOfWeek.MONDAY, null)));
        profile.setMaxWeeklyMinutes(120);
        profile.setMaxDailyMinutes(90);
        when(profiles.findAllWithRulesByTenantAndSchoolYear("school-a", "YEAR-1"))
                .thenReturn(List.of(profile));

        Room noConfiguredAvailability = room("ROOM-NONE", List.of());
        Room onlyOtherYearAvailability = room("ROOM-OTHER-YEAR", List.of(new RoomAvailabilityPeriod(
                DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(11, 0),
                null, null, "YEAR-0")));
        when(rooms.findScheduleCandidatesByTenant("school-a"))
                .thenReturn(List.of(noConfiguredAvailability, onlyOtherYearAvailability));
        when(resources.findRoomEquipmentByTenant(eq("school-a"), anyList(), anyList())).thenReturn(List.of());

        TimetablePlanRequestFactory requestFactory = new TimetablePlanRequestFactory(
                configurationService, schoolYears, schoolClasses, students, requirements, teachers, profiles,
                rooms, resources, localeService());
        TimeTablePlanGenerationRequestDto input =
                new TimeTablePlanGenerationRequestDto("YEAR-1", null, "client-ref");
        TimetablePlanRequestFactory.BuiltPlanningRequest builtRequest =
                requestFactory.createWithProfile("school-a", input, PlanMode.FULL);
        PlanningRequest request = builtRequest.request();
        assertEquals("balanced", builtRequest.profile());
        assertEquals(1800, request.horizon().tickSeconds());
        assertEquals(2, request.tasks().get(0).duration());
        assertEquals(4, request.resources().stream()
                .filter(resource -> resource.id().equals("teacher:TEACHER-1"))
                .findFirst().orElseThrow().maxLoadTicks());
        assertEquals(3, request.constraints().stream()
                .filter(constraint -> constraint.id().equals("daily-load-TEACHER-1"))
                .findFirst().orElseThrow().params().get("max"));

        ObjectMapper canonicalJson = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);
        String characterizedRequest = canonicalSerializedRequest(canonicalJson, request);
        assertFalse(characterizedRequest.isBlank());
        PlanningRequest repeatedRequest = requestFactory.createWithProfile("school-a", input, PlanMode.FULL).request();
        assertEquals(characterizedRequest, canonicalSerializedRequest(canonicalJson, repeatedRequest),
                "The same mocked school input must produce byte-for-byte equivalent PlanningRequest JSON.");

        assertTrue(request.resources().stream().anyMatch(resource -> resource.id().equals("teacher:TEACHER-1")));
        assertTrue(request.resources().stream().anyMatch(resource -> resource.id().equals("teacher:TEACHER-2")));
        assertTrue(request.resources().stream().anyMatch(resource -> resource.id().equals("room:ROOM-NONE")));
        assertTrue(request.resources().stream().anyMatch(resource -> resource.id().equals("room:ROOM-OTHER-YEAR")));
        assertEquals(2, request.slots().size());
        assertEquals(List.of("monday-0900", "monday-1000"),
                request.slots().stream().map(slot -> slot.id()).toList());

        // quality: one objective that prefers early start slots; the cost of a slot is its rank in the day
        assertEquals(1, request.objectives().size());
        assertEquals("minimize_slot_cost", request.objectives().get(0).type());
        assertEquals(1, request.objectives().get(0).tier());
        assertEquals(0.0, request.slots().get(0).cost(), 1e-9);
        assertEquals(0.1, request.slots().get(1).cost(), 1e-9);
        // tolerance: the search stops within 1% of the best timetable, within the default time limit
        assertEquals(600, request.solverOptions().maxTimeSeconds());
        assertEquals(0.01, request.solverOptions().gapTolerance(), 1e-9);
        assertEquals(SolverOptions.FeasibilityMode.FORCE_OPTIMIZE, request.solverOptions().feasibilityMode());
        assertEquals(SolverOptions.SolverProfile.BALANCED, request.solverOptions().profile());
        // a lesson belongs to its (requirement, class) group, the scope of the per-class rules
        assertTrue(request.tasks().get(0).tags().contains("requirement-TRQ000008-class-SCLS000001"));
        // the full parallel search, not the reproducible one that often ends without any solution
        assertEquals(false, request.solverOptions().deterministic());

        // the simplified request: no objective, twice the time, same lessons
        PlanningRequest essential = requestFactory.create("school-a",
                new TimeTablePlanGenerationRequestDto("YEAR-1", null, "client-ref"), PlanMode.ESSENTIAL);
        assertTrue(essential.objectives().isEmpty());
        assertEquals(1200, essential.solverOptions().maxTimeSeconds());
        assertEquals(request.tasks().size(), essential.tasks().size());

        TimeTablePlanGenerationRequestDto customBudget =
                new TimeTablePlanGenerationRequestDto("YEAR-1", null, "custom-budget");
        customBudget.setMaxTimeSeconds(900);
        PlanningRequest customFull = requestFactory.create("school-a", customBudget, PlanMode.FULL);
        PlanningRequest customEssential = requestFactory.create("school-a", customBudget, PlanMode.ESSENTIAL);
        assertEquals(900, customFull.solverOptions().maxTimeSeconds());
        assertEquals(1800, customEssential.solverOptions().maxTimeSeconds());
    }

    private static void sortSetArrays(JsonNode node) {
        if (node instanceof ObjectNode objectNode) {
            Iterator<Map.Entry<String, JsonNode>> fields = objectNode.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                if (Set.of("days", "skills", "tags").contains(field.getKey())
                        && field.getValue() instanceof ArrayNode array) {
                    List<JsonNode> values = new ArrayList<>();
                    array.forEach(values::add);
                    values.sort(Comparator.comparing(JsonNode::asText));
                    array.removeAll();
                    values.forEach(array::add);
                } else {
                    sortSetArrays(field.getValue());
                }
            }

        } else if (node.isArray()) {
            node.forEach(TimetablePlanRequestFactoryTest::sortSetArrays);
        }
    }

    private static String canonicalSerializedRequest(ObjectMapper mapper, PlanningRequest request) throws Exception {
        JsonNode requestTree = mapper.valueToTree(request);
        // Canonicalize set-valued fields only; ordered IR lists such as slots and tasks retain their order.
        sortSetArrays(requestTree);
        return mapper.writeValueAsString(requestTree);
    }

    @Test
    void generationRejectsAlternatingWeekPatternsInsteadOfIgnoringThem() {
        TimeTableConfigurationDto configuration = configurationWithWeek(
                new TimeTableConfigurationDto.DaySchedule(null, "DEFAULT", DayOfWeek.MONDAY, true,
                        LocalTime.of(9, 0), LocalTime.of(12, 0), List.of()),
                new TimeTableConfigurationDto.DaySchedule(null, "A", DayOfWeek.TUESDAY, true,
                        LocalTime.of(9, 0), LocalTime.of(12, 0), List.of()));
        TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                () -> factoryFor(configuration).create("school-a",
                        new TimeTablePlanGenerationRequestDto("YEAR-1", null, "client-ref")));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getHttpStatus());
        assertTrue(exception.getMsgLocale().endsWith("week.patternUnsupported"));
    }

    @Test
    void localizedNoSlotErrorIncludesDayAndSlotDurationArguments() {
        TimeTableConfigurationDto configuration = configurationWithWeek(
                new TimeTableConfigurationDto.DaySchedule(null, "DEFAULT", DayOfWeek.MONDAY, true,
                        LocalTime.of(9, 0), LocalTime.of(10, 0), List.of()));
        configuration.setSlotDurationMinutes(90);

        TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                () -> factoryFor(configuration).create("school-a",
                        new TimeTablePlanGenerationRequestDto("YEAR-1", null, "client-ref")));

        assertEquals("timetable.plan.error.week.noSlot", exception.getMsgLocale());
        assertEquals(List.of("MONDAY", "90"), exception.getArgs());
    }

    @Test
    void generationRejectsOverlappingBreaksBeforeBuildingPlanSlots() {
        TimeTableConfigurationDto configuration = configurationWithWeek(
                new TimeTableConfigurationDto.DaySchedule(null, "DEFAULT", DayOfWeek.MONDAY, true,
                        LocalTime.of(9, 0), LocalTime.of(15, 0), List.of(
                        new TimeTableConfigurationDto.BreakPeriod(LocalTime.of(11, 0), LocalTime.of(12, 0),
                                TimeTableConfigurationDto.BreakType.LUNCH),
                        new TimeTableConfigurationDto.BreakPeriod(LocalTime.of(11, 30), LocalTime.of(12, 30),
                                TimeTableConfigurationDto.BreakType.RECESS))));
        TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                () -> factoryFor(configuration).create("school-a",
                        new TimeTablePlanGenerationRequestDto("YEAR-1", null, "client-ref")));

        assertTrue(exception.getMsgLocale().endsWith("week.invalidDay"));
    }

    @Test
    void generationRejectsIncompleteDefaultWeek() {
        TimeTableConfigurationDto configuration = configurationWithWeek(
                new TimeTableConfigurationDto.DaySchedule(null, "DEFAULT", DayOfWeek.MONDAY, true,
                        LocalTime.of(9, 0), LocalTime.of(12, 0), List.of()));
        configuration.getDaySchedules().removeIf(schedule -> schedule.getDayOfWeek() == DayOfWeek.SATURDAY);
        TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                () -> factoryFor(configuration).create("school-a",
                        new TimeTablePlanGenerationRequestDto("YEAR-1", null, "client-ref")));

        assertTrue(exception.getMsgLocale().endsWith("week.invalidDay"));
    }

    @Test
    void theDemandLevelSetsTheRulesTheTimeAndTheGap() {
        TimetablePlanRequestFactory.Profile flexible = TimetablePlanRequestFactory.profile(1);
        assertEquals(false, flexible.comfort());
        assertEquals(300, flexible.seconds());
        assertEquals("flexible", TimetablePlanRequestFactory.profileName(1));
        TimetablePlanRequestFactory.Profile balanced = TimetablePlanRequestFactory.profile(2);
        assertEquals(true, balanced.comfort());
        assertEquals(false, balanced.strict());
        assertEquals(600, balanced.seconds());
        assertEquals("balanced", TimetablePlanRequestFactory.profileName(2));
        assertEquals(1200, TimetablePlanRequestFactory.profile(3).seconds());
        assertEquals("demanding", TimetablePlanRequestFactory.profileName(3));
        TimetablePlanRequestFactory.Profile strict = TimetablePlanRequestFactory.profile(4);
        assertEquals(true, strict.strict());
        assertEquals(1800, strict.seconds());
        assertEquals(0.0, strict.gap(), 1e-9);
        assertEquals("strict", TimetablePlanRequestFactory.profileName(4));
        // an unknown level is the balanced one
        assertEquals(balanced, TimetablePlanRequestFactory.profile(9));
        assertEquals("balanced", TimetablePlanRequestFactory.profileName(9));
    }

    @Test
    void onlyTheComfortRequestsOfTheLevels2And3AreRetriedInASimplifiedForm() {
        PlanningRequest balanced = new PlanningRequest(null, null, null, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(new eu.isygoit.dto.request.Objective(
                "early-compact-days", "minimize_slot_cost", 1)), null, null);
        PlanningRequest strict = new PlanningRequest(null, null, null, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(new eu.isygoit.dto.request.Objective(
                "early-compact-days-strict", "minimize_slot_cost", 1)), null, null);
        PlanningRequest simplified = new PlanningRequest(null, null, null, List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), null, null);

        assertTrue(TimetablePlanRequestFactory.retryable(balanced));
        assertEquals(false, TimetablePlanRequestFactory.retryable(strict));
        assertEquals(false, TimetablePlanRequestFactory.retryable(simplified));
        assertEquals(false, TimetablePlanRequestFactory.retryable(null));
    }

    @Test
    void theTimeLimitAskedForStaysWithinBounds() {
        assertEquals(600, TimetablePlanRequestFactory.timeLimitSeconds(null));
        assertEquals(600, TimetablePlanRequestFactory.timeLimitSeconds(
                new TimeTablePlanGenerationRequestDto("Y", null, "r")));
        assertEquals(10, TimetablePlanRequestFactory.timeLimitSeconds(request(1)));
        assertEquals(300, TimetablePlanRequestFactory.timeLimitSeconds(request(300)));
        assertEquals(3600, TimetablePlanRequestFactory.timeLimitSeconds(request(100000)));
    }

    @Test
    void generationRejectsALessonGroupThatItsOnlyTeachersCannotGiveInAWeek() {
        Locale previous = LocaleContextHolder.getLocale();
        LocaleContextHolder.setLocale(Locale.ENGLISH);
        try {
            // two one-hour slots a week, one candidate teacher, three lessons: 60 minutes are missing
            TimetablePlanException refusal = assertThrows(TimetablePlanException.class,
                    () -> createForOneTeacher(3));

            assertEquals("timetable.plan.error.capacity.teachers", refusal.getMsgLocale());
            assertEquals(HttpStatus.BAD_REQUEST, refusal.getHttpStatus());
            List<String> args = refusal.getArgs();
            assertEquals("1", args.get(0));
            assertEquals("TEACHER-1", args.get(1));
            assertEquals("MATH × 3", args.get(2));
            assertEquals("3", args.get(3));
            assertEquals("3 h", args.get(4));
            assertEquals("2 h", args.get(5));
            assertEquals("1 h", args.get(6));
            assertEquals("1", args.get(7));
            assertEquals("1", args.get(8));

            // the same teacher can give two lessons in the two slots
            assertEquals(2, createForOneTeacher(2).tasks().size());
        } finally {
            LocaleContextHolder.setLocale(previous);
        }
    }

    private PlanningRequest createForOneTeacher(int sessionsPerWeek) {
        ITimeTableConfigurationService configurationService = mock(ITimeTableConfigurationService.class);
        SchoolYearRepository schoolYears = mock(SchoolYearRepository.class);
        SchoolClassRepository schoolClasses = mock(SchoolClassRepository.class);
        TeachingRequirementRepository requirements = mock(TeachingRequirementRepository.class);
        TeacherRepository teachers = mock(TeacherRepository.class);
        TeacherPlanningProfileRepository profiles = mock(TeacherPlanningProfileRepository.class);
        RoomRepository rooms = mock(RoomRepository.class);
        ResourceRepository resources = mock(ResourceRepository.class);

        SchoolYear schoolYear = new SchoolYear();
        schoolYear.setCode("YEAR-1");
        schoolYear.setStartDate(LocalDate.of(2026, 1, 5));
        schoolYear.setEndDate(LocalDate.of(2026, 1, 5));
        when(schoolYears.findByTenantAndCode("school-a", "YEAR-1")).thenReturn(Optional.of(schoolYear));
        TimeTableConfigurationDto configuration = configurationWithWeek(
                new TimeTableConfigurationDto.DaySchedule(null, "DEFAULT", DayOfWeek.MONDAY, true,
                        LocalTime.of(9, 0), LocalTime.of(11, 0), List.of()));
        when(configurationService.findByScope("school-a", "YEAR-1", null)).thenReturn(configuration);

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setCode("SCLS000001");
        schoolClass.setName("Class 1");
        schoolClass.setSchoolYear("YEAR-1");
        schoolClass.setSchoolLevel("LEVEL-1");
        schoolClass.setMaxStudents(25);
        schoolClass.setStatus(IEnumClassStatus.Types.ACTIVE);
        when(schoolClasses.findByTenantAndSchoolYear("school-a", "YEAR-1")).thenReturn(List.of(schoolClass));

        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setId(1L);
        requirement.setCode("TRQ000008");
        requirement.setName("Mathematics");
        requirement.setSchoolYear("YEAR-1");
        requirement.setSchoolLevel("LEVEL-1");
        requirement.setSubject("MATH");
        requirement.setSessionsPerWeek(sessionsPerWeek);
        requirement.setSessionDurationMinutes(60);
        requirement.setRequiredRoomType("CLASSROOM");
        requirement.setCandidateTeacherCodes(List.of());
        when(requirements.findAllByTenantAndSchoolYear("school-a", "YEAR-1")).thenReturn(List.of(requirement));

        when(teachers.findScheduleCandidatesByTenant("school-a")).thenReturn(List.of(teacher("TEACHER-1")));
        when(profiles.findAllWithRulesByTenantAndSchoolYear("school-a", "YEAR-1")).thenReturn(List.of());
        when(rooms.findScheduleCandidatesByTenant("school-a"))
                .thenReturn(List.of(room("ROOM-1", List.of()), room("ROOM-2", List.of()),
                        room("ROOM-3", List.of())));
        when(resources.findRoomEquipmentByTenant(eq("school-a"), anyList(), anyList())).thenReturn(List.of());

        return new TimetablePlanRequestFactory(configurationService, schoolYears, schoolClasses,
                mock(StudentRepository.class), requirements, teachers, profiles, rooms, resources, localeService())
                .create("school-a", new TimeTablePlanGenerationRequestDto("YEAR-1", null, "client-ref"));
    }

    @Test
    void severalProblemsAreGroupedInOneRefusal() {
        TimetablePlanException first = new TimetablePlanException(HttpStatus.BAD_REQUEST, "requirement.noRoom", "a");
        TimetablePlanException second = new TimetablePlanException(HttpStatus.BAD_REQUEST, "requirement.noTeacher", "b");

        TimetablePlanException grouped = TimetablePlanException.problems(List.of(first, second));

        assertEquals("timetable.plan.error.requirements.problems", grouped.getMsgLocale());
        assertEquals(List.of("2"), grouped.getArgs());
        assertEquals(List.of(first, second), grouped.getCauses());
        assertEquals(HttpStatus.BAD_REQUEST, grouped.getHttpStatus());
    }

    private TimetablePlanRequestFactory factoryFor(TimeTableConfigurationDto configuration) {
        ITimeTableConfigurationService configurationService = mock(ITimeTableConfigurationService.class);
        SchoolYearRepository schoolYears = mock(SchoolYearRepository.class);
        SchoolYear year = new SchoolYear();
        year.setCode("YEAR-1");
        year.setStartDate(LocalDate.of(2026, 1, 5));
        year.setEndDate(LocalDate.of(2027, 6, 30));
        when(schoolYears.findByTenantAndCode("school-a", "YEAR-1")).thenReturn(Optional.of(year));
        when(configurationService.findByScope("school-a", "YEAR-1", null)).thenReturn(configuration);
        return new TimetablePlanRequestFactory(configurationService, schoolYears,
                mock(SchoolClassRepository.class), mock(StudentRepository.class),
                mock(TeachingRequirementRepository.class), mock(TeacherRepository.class),
                mock(TeacherPlanningProfileRepository.class), mock(RoomRepository.class),
                mock(ResourceRepository.class), localeService());
    }

    private TimeTableConfigurationDto configurationWithWeek(TimeTableConfigurationDto.DaySchedule... configuredDays) {
        TimeTableConfigurationDto configuration = new TimeTableConfigurationDto();
        configuration.setTimeZone("UTC");
        configuration.setSlotDurationMinutes(60);
        List<TimeTableConfigurationDto.DaySchedule> schedules = new java.util.ArrayList<>();
        Set<DayOfWeek> configured = new java.util.HashSet<>();
        for (TimeTableConfigurationDto.DaySchedule schedule : configuredDays) {
            schedules.add(schedule);
            configured.add(schedule.getDayOfWeek());
        }
        for (DayOfWeek day : DayOfWeek.values()) {
            if (!configured.contains(day)) {
                schedules.add(inactiveDay(day));
            }
        }
        configuration.setDaySchedules(schedules);
        return configuration;
    }

    private TimeTableConfigurationDto.DaySchedule inactiveDay(DayOfWeek day) {
        return new TimeTableConfigurationDto.DaySchedule(null, "DEFAULT", day, false, null, null, List.of());
    }

    private Room room(String code, List<RoomAvailabilityPeriod> availability) {
        Room room = new Room();
        room.setId((long) code.hashCode());
        room.setCode(code);
        room.setName(code);
        room.setStatus(IEnumRoomStatus.Types.AVAILABLE);
        room.setType(IEnumRoomType.Types.CLASSROOM);
        room.setCapacity(30);
        room.setAvailabilityPeriods(availability);
        return room;
    }

    private Teacher teacher(String code) {
        Staff staff = new Staff();
        staff.setStatus(IEnumStaffStatus.Types.ACTIVE);
        Teacher teacher = new Teacher();
        teacher.setCode(code);
        teacher.setStatus(IEnumTeacherStatus.Types.ACTIVE);
        teacher.setStaffRef(staff);
        teacher.setMainSubject("MATH");
        return teacher;
    }
}
