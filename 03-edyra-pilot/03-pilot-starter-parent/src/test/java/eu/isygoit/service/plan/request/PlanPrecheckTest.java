package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Horizon;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.request.ResourceRequirement;
import eu.isygoit.dto.request.ResourceSelector;
import eu.isygoit.dto.request.SolverOptions;
import eu.isygoit.dto.request.Task;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanPrecheckTest {

    private final PlanPrecheck precheck = new PlanPrecheck();

    @Test
    void missingTeacherAndClassAvailabilityUsesWeekdayEightToSeventeenDefault() {
        PlanPrecheck.Result result = precheck.analyze("2026", request(2_760, List.of(), null));

        assertFalse(result.issues().isEmpty());
        assertEquals(2_700L, check(result, "GLOBAL_TEACHER_CAPACITY").availableMinutes().longValue());
        assertEquals(2_700L, check(result, "GLOBAL_CLASS_CAPACITY").availableMinutes().longValue());
        assertEquals(10_080L, check(result, "GLOBAL_ROOM_CAPACITY").availableMinutes().longValue());
        assertEquals(2_700L, result.requestSummary().teacherWeeklyCapacityMinutes().longValue());
        assertEquals(2_700L, result.requestSummary().classWeeklyCapacityMinutes().longValue());
        assertEquals(2_760L, result.requestSummary().requiredTeachingMinutes());
    }

    @Test
    void resourceCapacityUsesConfiguredBreaksAndTeacherWeeklyLimit() {
        Set<DayOfWeek> weekdays = Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
        Calendar teacherCalendar = new Calendar("teacher-calendar", "Teacher week", "UTC", List.of(),
                List.of(new RecurringWindow(weekdays, LocalTime.of(8, 0), LocalTime.of(17, 0), null, null)),
                List.of(), List.of(new RecurringWindow(weekdays, LocalTime.of(12, 0),
                LocalTime.of(13, 0), null, null)));
        Calendar classCalendar = new Calendar("class-calendar", "Class week", "UTC", List.of(),
                List.of(new RecurringWindow(weekdays, LocalTime.of(8, 0), LocalTime.of(17, 0), null, null)),
                List.of(), List.of(new RecurringWindow(weekdays, LocalTime.of(12, 0),
                LocalTime.of(13, 0), null, null)));

        PlanPrecheck.Result result = precheck.analyze("2026",
                request(2_200, List.of(teacherCalendar, classCalendar), 2_100));

        assertFalse(result.issues().isEmpty());
        assertEquals(2_100L, check(result, "GLOBAL_TEACHER_CAPACITY").availableMinutes().longValue());
        assertEquals(2_400L, check(result, "GLOBAL_CLASS_CAPACITY").availableMinutes().longValue());
        assertEquals("ERROR", check(result, "SUBJECT_CLASS_TEACHER_CAPACITY").severity());
        assertEquals("PASS", check(result, "SUBJECT_CLASS_ROOM_CAPACITY").severity());
        assertNotNull(result.requestSummary());
    }

    @Test
    void successfulCheckIncludesTheRequestSummaryAndDetailedChecks() {
        PlanPrecheck.Result result = precheck.analyze("2026", request(2_400, List.of(), null));

        assertTrue(result.issues().isEmpty());
        assertTrue(result.checks().stream().anyMatch(row -> "SUBJECT_TEACHER_CAPACITY".equals(row.code())));
        assertNotNull(result.requestSummary());
        assertEquals(1, result.requestSummary().classCount());
        assertEquals(1, result.requestSummary().teacherCount());
        assertEquals(1, result.requestSummary().roomCount());
        assertEquals("2026", result.requestSummary().schoolYear());
        assertEquals(2_400L, result.requestSummary().requiredTeachingMinutes());
    }

    @Test
    void soleTeacherOverloadIsReportedAndProblemsAreListedFirst() {
        PlanPrecheck.Result result = precheck.analyze("2026", request(2_760, List.of(), null));

        TimetablePlanPrecheckCheckDto forced = check(result, "FORCED_RESOURCE_LOAD");
        assertEquals("ERROR", forced.severity());
        assertEquals(2_760L, forced.requiredMinutes().longValue());
        assertEquals(2_700L, forced.availableMinutes().longValue());
        assertEquals("ERROR", result.checks().get(0).severity());
        assertEquals("PASS", result.checks().get(result.checks().size() - 1).severity());
    }

    @Test
    void tightButFeasibleSoleTeacherIsAWarningNotAnError() {
        // 2,500 of 2,700 available minutes = 92 %
        PlanPrecheck.Result result = precheck.analyze("2026", request(2_500, List.of(), null));

        assertEquals("WARNING", check(result, "FORCED_RESOURCE_LOAD").severity());
        assertTrue(result.issues().isEmpty());
    }

    @Test
    void modelSizeIsReportedAsACount() {
        PlanPrecheck.Result result = precheck.analyze("2026", request(2_400, List.of(), null));

        TimetablePlanPrecheckCheckDto size = check(result, "MODEL_SIZE");
        assertEquals(TimetablePlanPrecheckCheckDto.UNIT_COUNT, size.unit());
        assertEquals("PASS", size.severity());
        assertEquals(3L, size.requiredMinutes().longValue()); // teacher + room + class candidates of one lesson
    }

    private static TimetablePlanPrecheckCheckDto check(PlanPrecheck.Result result, String code) {
        return result.checks().stream().filter(row -> code.equals(row.code())).findFirst().orElseThrow();
    }

    private static PlanningRequest request(int durationMinutes, List<Calendar> calendars, Integer teacherMaxTicks) {
        List<Resource> resources = List.of(
                resource("teacher:one", "teacher", "teacher-calendar", teacherMaxTicks),
                resource("class:7A", "class", "class-calendar", null),
                resource("room:one", "room", null, null));
        Task task = new Task("lesson-1", "lesson", "Mathematics", durationMinutes, null,
                1, 0, true, null,
                List.of(
                        requirement("teacher", "teacher:one"),
                        requirement("room", "room:one"),
                        requirement("class-7A", "class:7A")),
                null, null, null, List.of(), null, List.of(), null, Set.of("school-lesson"), List.of(),
                Map.of("subjectCode", "MATH", "subjectName", "Mathematics",
                        "classLabel", "Class 7A", "classes", List.of("7A")));
        Horizon horizon = new Horizon(Instant.parse("2026-09-07T00:00:00Z"),
                Instant.parse("2026-09-14T00:00:00Z"), 60);
        return new PlanningRequest(null, null, horizon, List.of(), calendars, List.of(), resources,
                List.of(task), List.of(), List.of(), SolverOptions.defaults(), null);
    }

    private static ResourceRequirement requirement(String role, String resourceId) {
        return new ResourceRequirement(role,
                new ResourceSelector(List.of(resourceId), null, null, null, null, null), 1, null);
    }

    private static Resource resource(String id, String type, String calendarId, Integer maxLoadTicks) {
        return new Resource(id, type, id, 1, Set.of(), Set.of(), calendarId, List.of(),
                0.0, 0.0, maxLoadTicks, null, Map.of());
    }
}
