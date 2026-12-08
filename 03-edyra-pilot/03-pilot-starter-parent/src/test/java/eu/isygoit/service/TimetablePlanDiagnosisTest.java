package eu.isygoit.service;

import eu.isygoit.dto.data.PlanJobDto;
import eu.isygoit.dto.request.*;
import eu.isygoit.dto.response.*;
import eu.isygoit.enums.IEnumEnforcement;
import eu.isygoit.enums.IEnumSolverStatus;
import org.junit.jupiter.api.Test;

import java.text.MessageFormat;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The explanation of a Plan answer: structure of the text, translation fallbacks, capacity arithmetic. The request
 * of the job is left out where it is not needed: names then fall back to the ids of the Plan objects.
 */
class TimetablePlanDiagnosisTest {

    private static final String P = "timetable.plan.diagnosis.";
    private static final Map<String, String> BUNDLE = Map.ofEntries(
            Map.entry(P + "infeasible.summary", "No timetable fits."),
            Map.entry(P + "failed.summary", "Plan failed: {0}."),
            Map.entry(P + "noResult.summary", "No result."),
            Map.entry(P + "apply.duplicate", "A lesson came twice."),
            Map.entry(P + "facts.core.title", "What is in conflict"),
            Map.entry(P + "facts.technical.title", "Technical detail"),
            Map.entry(P + "facts.warnings.title", "Warnings"),
            Map.entry(P + "fixes.title", "How to fix"),
            Map.entry(P + "more", "and {0} more"),
            Map.entry(P + "item.task", "Lesson {0}: {1}"),
            Map.entry(P + "item.resource", "{0} {1}: {2}"),
            Map.entry(P + "item.other", "{0}: {1}"),
            Map.entry(P + "reason.CALENDAR", "no availability left"),
            Map.entry(P + "fix.CALENDAR", "Check the availability."),
            Map.entry(P + "fix.infeasible", "Correct one cause at a time."),
            Map.entry(P + "fix.failed", "Run it again."),
            Map.entry(P + "technical.message", "Message: {0}"),
            Map.entry(P + "failed.unknown.summary",
                    "No feasible timetable was found within {0} seconds; infeasibility was not proven."),
            Map.entry(P + "fix.unknown", "Increase the time budget or choose a less strict level."),
            Map.entry(P + "retry.notice", "Simplified search started."),
            Map.entry(P + "relaxed.summary", "Rules were relaxed: {0}."),
            Map.entry(P + "facts.relaxed.title", "Relaxed rules"),
            Map.entry(P + "constraint.same_resource", "One teacher per class"),
            Map.entry(P + "fix.relaxed", "Give more availability."),
            Map.entry(P + "facts.groups.title", "Shared resources"),
            Map.entry(P + "group.type.teacher", "Teachers"),
            Map.entry(P + "group.type.other", "Resources"),
            Map.entry(P + "group.line", "{0} ({1}) give {2} sessions ({3} min), capacity {4} min, missing {5} min = {6} session(s)."),
            Map.entry(P + "group.resources.teacher", "Teachers concerned: {0}"),
            Map.entry(P + "group.resources.other", "Resources concerned: {0}"),
            Map.entry(P + "group.subjects", "Hours to schedule: {0}"),
            Map.entry(P + "group.subject.entry.one", "{0}: {1} session, {2}h {3}min/week to schedule"),
            Map.entry(P + "group.subject.entry.many", "{0}: {1} sessions, {2}h {3}min/week to schedule"),
            Map.entry(P + "group.session.count.one", "{0} session"),
            Map.entry(P + "group.session.count.many", "{0} sessions"),
            Map.entry(P + "group.resource.count.teacher.one", "{0} teacher"),
            Map.entry(P + "group.resource.count.teacher.many", "{0} teachers"),
            Map.entry(P + "group.resource.count.other.one", "{0} resource"),
            Map.entry(P + "group.resource.count.other.many", "{0} resources"),
            Map.entry(P + "reason.GROUP_CAPACITY_EXCEEDED", "its resources are overloaded"),
            Map.entry(P + "fix.GROUP_CAPACITY_EXCEEDED", "Relieve the overloaded resources."),
            Map.entry(P + "fix.group.teacher", "Add {1} or cut {0}."),
            Map.entry(P + "fix.group.other", "Add {1} or cut {0}."),
            Map.entry(P + "facts.capacity.title", "Weekly capacity shortages"),
            Map.entry(P + "capacity.class", "Class {0}: {1} min needed, {2} min available."),
            Map.entry(P + "capacity.teachers", "Teachers: {0} min needed, {1} min available."),
            Map.entry(P + "capacity.rooms", "Rooms: {0} min needed, {1} min available."),
            Map.entry(P + "fix.capacity.class", "Free more class time."),
            Map.entry(P + "fix.capacity.teachers", "Add teaching capacity."),
            Map.entry(P + "fix.capacity.rooms", "Add classroom capacity."));
    private static final TimetablePlanDiagnosis.Messages MESSAGES = (key, args) -> {
        String text = BUNDLE.get(key);
        return text == null ? null : args == null || args.length == 0 ? text : MessageFormat.format(text, args);
    };
    private final TimetablePlanDiagnosis diagnosis = new TimetablePlanDiagnosis();

    private static PlanJobDto jobWith(Diagnostics diagnostics) {
        return PlanJobDto.builder().diagnostics(diagnostics).build();
    }

    private static Task lesson(String id, String subjectCode, String subjectName) {
        return new Task(id, "lesson", id, 80, null, 1, 0, true, null, List.of(), null, null, null,
                List.of(), null, List.of(), null, Set.of(), List.of(),
                Map.of("subjectCode", subjectCode, "subjectName", subjectName));
    }

    private static Resource resource(String id, String type, String name) {
        return new Resource(id, type, name, null, Set.of(), Set.of(), null, List.of(), null, null, null, null,
                Map.of());
    }

    private static Map<String, Object> group(List<String> resources, List<String> tasks, int demand, int supply) {
        return Map.of("resources", resources, "resourceCount", resources.size(), "tasks", tasks,
                "taskCount", tasks.size(), "roles", List.of("teacher"), "demand", demand, "supply", supply,
                "deficit", demand - supply, "tickSeconds", 60);
    }

    @Test
    void infeasibleNamesTheConflictAndHowToFixIt() {
        Diagnostics diagnostics = new Diagnostics("raw engine text", List.of(),
                new InfeasibilityCore(true, "ASSUMPTIONS", List.of(
                        new CoreItem("TASK", "requirement-7-session-1-class-C1", "CALENDAR", "engine message"))),
                List.of(new DiagnosticIssue("W1", "WARNING", "calendars[0]", "careful")), Map.of());

        String text = diagnosis.infeasible(jobWith(diagnostics), null, MESSAGES);

        assertTrue(text.startsWith("No timetable fits.\n"), text);
        assertTrue(text.contains("# What is in conflict\n- Lesson requirement-7-session-1-class-C1: no availability left"),
                text);
        assertTrue(text.contains("# Technical detail\n- raw engine text"), text);
        assertTrue(text.contains("# Warnings\n- [W1] careful (calendars[0])"), text);
        // the corrections close the text, the one tied to the reason first, the general one last, no duplicates
        assertTrue(text.contains("#> How to fix\n- Check the availability.\n- Correct one cause at a time."), text);
    }

    @Test
    void anUnknownReasonCodeFallsBackToTheEngineMessage() {
        Diagnostics diagnostics = new Diagnostics(null, List.of(),
                new InfeasibilityCore(false, "PRESOLVE_ANALYSIS", List.of(
                        new CoreItem("TASK", "t1", "SOMETHING_NEW", "engine says so"))), List.of(), Map.of());

        String text = diagnosis.infeasible(jobWith(diagnostics), null, MESSAGES);

        assertTrue(text.contains("- Lesson t1: engine says so"), text);
    }

    @Test
    void listsAreCappedAndTheRestIsCounted() {
        List<CoreItem> items = new java.util.ArrayList<>();
        for (int i = 0; i < TimetablePlanDiagnosis.MAX_ITEMS + 3; i++) {
            items.add(new CoreItem("OTHER", "x" + i, "CALENDAR", null));
        }
        Diagnostics diagnostics = new Diagnostics(null, List.of(),
                new InfeasibilityCore(false, "NONE", items), List.of(), Map.of());

        String text = diagnosis.infeasible(jobWith(diagnostics), null, MESSAGES);

        assertEquals(TimetablePlanDiagnosis.MAX_ITEMS + 1, text.lines().filter(l -> l.startsWith("- ") && !l.contains("Check")
                && !l.contains("Correct")).count(), text);
        assertTrue(text.contains("- and 3 more"), text);
    }

    @Test
    void failedShowsThePlanReasonAndAsksToRetry() {
        PlanJobDto job = PlanJobDto.builder().message("solver crashed").build();

        String text = diagnosis.failed(job, MESSAGES);

        assertTrue(text.startsWith("Plan failed: solver crashed.\n"), text);
        assertTrue(text.contains("# Technical detail\n- Message: solver crashed"), text);
        assertTrue(text.contains("#> How to fix\n- Run it again."), text);
    }

    @Test
    void aSolverUnknownFailureExplainsTheSearchResultAndPreservesTheDiagnostic() {
        PlanJobDto job = PlanJobDto.builder().errorCode("SOLVER_UNKNOWN").message("UNKNOWN")
                .diagnostics(new Diagnostics("No feasible timetable found before the deadline.",
                        List.of(), null, List.of(), null))
                .build();

        String text = diagnosis.failed(job, MESSAGES);

        assertTrue(text.startsWith("No feasible timetable was found within - seconds; infeasibility was not proven.\n"),
                text);
        assertTrue(text.contains("# Technical detail\n- Message: No feasible timetable found before the deadline."),
                text);
        assertTrue(text.contains("- Increase the time budget or choose a less strict level."), text);
        assertEquals("Simplified search started.", diagnosis.retried(MESSAGES));
    }

    @Test
    void missingTranslationsNeverHideTheAnswer() {
        String text = diagnosis.noResult(null, (key, args) -> null);

        assertEquals(P + "noResult.summary", text);
    }

    @Test
    void applyFailureGivesItsOwnSummary() {
        String text = diagnosis.applyFailed("duplicate", null, null, List.of(), MESSAGES);

        assertEquals("A lesson came twice.", text);
        assertFalse(text.contains("#"), text);
    }

    @Test
    void applyFailureWithContextShowsConcernedEntities() {
        Map<String, String> bundle = new java.util.HashMap<>(BUNDLE);
        bundle.put(P + "facts.context.title", "Concerned entities");
        bundle.put(P + "item.context", "Target: {0}");
        TimetablePlanDiagnosis.Messages messages = (key, args) -> {
            String text = bundle.get(key);
            return text == null ? null : args == null || args.length == 0 ? text : MessageFormat.format(text, args);
        };

        String text = diagnosis.applyFailed("missingResource", null, null, List.of("Teacher: T1", "Room: R1"), messages);

        assertTrue(text.contains("# Concerned entities"), text);
        assertTrue(text.contains("- Target: Teacher: T1"), text);
        assertTrue(text.contains("- Target: Room: R1"), text);
    }

    @Test
    void relaxedRulesAreNamedWithTheirCourseAndClass() {
        Task task = new Task("t1", "lesson", "Maths", 60, null, 1, 0, true, null, List.of(), null, null, null,
                List.of(), null, List.of(), null, Set.of("pair-1"), List.of(),
                Map.of("requirementLabel", "Maths (M1)", "classLabel", "7A"));
        Constraint rule = new Constraint("same-teacher-M1-7A", "same_resource",
                IEnumEnforcement.Types.RELAXABLE_WITH_AUTHORIZATION, new ConstraintScope("tag", "pair-1"),
                Map.of("role", "teacher"), new RelaxationPolicy(true, 0, 1.0), 0, null);
        PlanningRequest request = new PlanningRequest(null, null, null, List.of(), List.of(), List.of(), List.of(),
                List.of(task), List.of(rule), List.of(), null, null);
        PlanJobDto job = PlanJobDto.builder().request(request).build();
        SolveResult result = new SolveResult(IEnumSolverStatus.Types.FEASIBLE, null,
                List.of(new Relaxation("same-teacher-M1-7A", null, null, 0, true, 1, List.of(), 1.0)), null, null);

        String text = diagnosis.relaxed(job, result, MESSAGES);

        assertTrue(text.startsWith("Rules were relaxed: 1.\n"), text);
        assertTrue(text.contains("# Relaxed rules\n- One teacher per class — Maths (M1) — 7A"), text);
        assertTrue(text.contains("#> How to fix\n- Give more availability."), text);
        assertEquals(null, diagnosis.relaxed(job, new SolveResult(IEnumSolverStatus.Types.OPTIMAL, null, List.of(),
                null, null), MESSAGES));
    }

    @Test
    void anOverloadedGroupIsExplainedAsAWholeWithItsMissingCapacityAndTheSubjectsConcerned() {
        PlanningRequest request = new PlanningRequest(null, null, null, List.of(), List.of(), List.of(),
                List.of(resource("teacher:T1", "teacher", "Ali (T1)"), resource("teacher:T2", "teacher", "Sara (T2)"),
                        resource("teacher:T3", "teacher", "Omar (T3)")),
                List.of(lesson("a", "SUB1", "Maths — 7A (SCL1)"), lesson("b", "SUB1", "Maths — 7B (SCL2)"),
                        lesson("c", "SUB1", "Maths — 8A (SCL3)"), lesson("d", "SUB2", "English — 7A (SCL1)"),
                        lesson("e", "SUB2", "English — 7B (SCL2)")),
                List.of(), List.of(), null, null);
        Diagnostics diagnostics = new Diagnostics(null, List.of(),
                new InfeasibilityCore(false, "PRESOLVE_ANALYSIS", List.of(
                        new CoreItem("RESOURCE", "teacher:T1", "GROUP_CAPACITY_EXCEEDED", "engine"),
                        new CoreItem("TASK", "a", "GROUP_CAPACITY_EXCEEDED", "engine"),
                        new CoreItem("TASK", "z", "CALENDAR", "engine"))),
                List.of(), Map.of("groupCapacity", List.of(group(List.of("teacher:T1", "teacher:T2", "teacher:T3"),
                List.of("a", "b", "c", "d", "e"), 400, 300))));
        PlanJobDto job = PlanJobDto.builder().request(request).diagnostics(diagnostics).build();

        String text = diagnosis.infeasible(job, null, MESSAGES);

        assertTrue(text.contains("# Shared resources\n"
                + "- Teachers (3) give 5 sessions (400 min), capacity 300 min, missing 100 min = 2 session(s).\n"
                + "- Teachers concerned: Ali (T1), Sara (T2), Omar (T3)\n"
                + "- Hours to schedule: Maths (SUB1): 3 sessions, 4h 0min/week to schedule, "
                + "English (SUB2): 2 sessions, 2h 40min/week to schedule\n"), text);
        // the per-resource and per-lesson items of the group are replaced by that explanation
        assertFalse(text.contains("its resources are overloaded"), text);
        assertTrue(text.contains("- Lesson z: no availability left"), text);
        assertTrue(text.contains("- Add 1 teacher or cut 2 sessions.\n"), text);
        assertFalse(text.contains("Relieve the overloaded resources."), text);
    }

    @Test
    void aGroupOfMixedResourcesIsNamedGenerically() {
        PlanningRequest request = new PlanningRequest(null, null, null, List.of(), List.of(), List.of(),
                List.of(resource("teacher:T1", "teacher", "Ali (T1)"), resource("room:R1", "room", "Lab (R1)")),
                List.of(lesson("a", "SUB1", "Physics")), List.of(), List.of(), null, null);
        Diagnostics diagnostics = new Diagnostics(null, List.of(),
                new InfeasibilityCore(false, "PRESOLVE_ANALYSIS", List.of()), List.of(),
                Map.of("groupCapacity", List.of(group(List.of("teacher:T1", "room:R1"), List.of("a"), 80, 60))));

        String text = diagnosis.infeasible(PlanJobDto.builder().request(request).diagnostics(diagnostics).build(),
                null, MESSAGES);

        assertTrue(text.contains("- Resources (2) give 1 sessions (80 min), capacity 60 min, missing 20 min = 1 session(s)."),
                text);
        assertTrue(text.contains("- Resources concerned: Ali (T1), Lab (R1)"), text);
        assertTrue(text.contains("- Hours to schedule: Physics (SUB1): 1 session, 1h 20min/week to schedule"), text);
        assertTrue(text.contains("- Add 1 resource or cut 1 session."), text);
    }

    @Test
    void subjectHoursIncludeTheAffectedClassWhenItsLabelIsAvailable() {
        Task lesson = new Task("a", "lesson", "Mathematics", 80, null, 1, 0, true, null, List.of(), null, null,
                null, List.of(), null, List.of(), null, Set.of(), List.of(),
                Map.of("subjectCode", "MATH", "subjectName", "Mathematics", "classLabel", "7A"));
        Diagnostics diagnostics = new Diagnostics(null, List.of(),
                new InfeasibilityCore(false, "PRESOLVE_ANALYSIS", List.of()), List.of(),
                Map.of("groupCapacity", List.of(group(List.of("teacher:T1"), List.of("a"), 80, 60))));
        PlanningRequest request = new PlanningRequest(null, null, null, List.of(), List.of(), List.of(),
                List.of(resource("teacher:T1", "teacher", "Ali")), List.of(lesson), List.of(), List.of(), null, null);

        String text = diagnosis.infeasible(PlanJobDto.builder().request(request).diagnostics(diagnostics).build(),
                null, MESSAGES);

        assertTrue(text.contains("- Hours to schedule: Mathematics (MATH) — 7A: "
                + "1 session, 1h 20min/week to schedule"), text);
    }

    @Test
    void weeklyCapacityMessagesConvertTaskAndTeacherLoadTicksToMinutes() {
        Horizon horizon = new Horizon(Instant.parse("2026-09-07T00:00:00Z"),
                Instant.parse("2026-09-14T00:00:00Z"), 30);
        RecurringWindow monday = new RecurringWindow(Set.of(DayOfWeek.MONDAY),
                LocalTime.of(8, 0), LocalTime.of(9, 0), null, null);
        Calendar calendar = new Calendar("c", "c", "UTC", List.of(), List.of(monday), List.of(), List.of());
        List<Resource> resources = List.of(
                new Resource("class:7A", "class", "7A", null, Set.of(), Set.of(), "c",
                        List.of(), null, null, null, null, Map.of()),
                new Resource("teacher:T1", "teacher", "Ali", null, Set.of(), Set.of(), "c",
                        List.of(), null, null, 100, null, Map.of()),
                new Resource("room:R1", "room", "Room 1", null, Set.of(), Set.of(), "c",
                        List.of(), null, null, null, null, Map.of()));
        Task lesson = new Task("a", "lesson", "Mathematics", 160, null, 1, 0, true, null, List.of(), null, null,
                null, List.of(), null, List.of(), null, Set.of(), List.of(),
                Map.of("classes", List.of("7A")));
        PlanningRequest request = new PlanningRequest(null, null, horizon, List.of(), List.of(calendar), List.of(),
                resources, List.of(lesson), List.of(), List.of(), null, null);
        Diagnostics diagnostics = new Diagnostics(null, List.of(),
                new InfeasibilityCore(false, "PRESOLVE_ANALYSIS", List.of()), List.of(), Map.of());

        String text = diagnosis.infeasible(PlanJobDto.builder().request(request).diagnostics(diagnostics).build(),
                null, MESSAGES);

        assertTrue(text.contains("- Class 7A: 80 min needed, 60 min available."), text);
        assertTrue(text.contains("- Teachers: 80 min needed, 50 min available."), text);
        assertTrue(text.contains("- Rooms: 80 min needed, 60 min available."), text);
        assertTrue(text.contains("#> How to fix\n"
                + "- Free more class time.\n"
                + "- Add teaching capacity.\n"
                + "- Add classroom capacity."), text);
    }

    @Test
    void withoutTheGroupDetailsTheItemsOfThePlanAreStillListedWithTheirOwnCorrection() {
        Diagnostics diagnostics = new Diagnostics(null, List.of(),
                new InfeasibilityCore(false, "PRESOLVE_ANALYSIS", List.of(
                        new CoreItem("TASK", "a", "GROUP_CAPACITY_EXCEEDED", "engine"))), List.of(), Map.of());

        String text = diagnosis.infeasible(jobWith(diagnostics), null, MESSAGES);

        assertTrue(text.contains("- Lesson a: its resources are overloaded"), text);
        assertTrue(text.contains("- Relieve the overloaded resources."), text);
        assertFalse(text.contains("Shared resources"), text);
    }

    @Test
    void performanceStatsAreShownWhenMetricsAreAvailable() {
        Map<String, String> bundle = new java.util.HashMap<>(BUNDLE);
        bundle.put(P + "facts.performance.title", "Performance");
        bundle.put(P + "technical.preparation", "Preparation time: {0}");
        bundle.put(P + "technical.calculation", "Calculation time: {0}");
        TimetablePlanDiagnosis.Messages messages = (key, args) -> {
            String text = bundle.get(key);
            return text == null ? null : args == null || args.length == 0 ? text : MessageFormat.format(text, args);
        };

        Metrics metrics = new Metrics(5000L, 1000L, 4000L, null, 1, null, null, List.of());
        Relaxation relaxation = new Relaxation("constraint-id", 1, 100, 100.0, true, 1, List.of(), 100.0);
        SolveResult result = new SolveResult(eu.isygoit.enums.IEnumSolverStatus.Types.FEASIBLE, null, List.of(relaxation), null, metrics);

        String text = diagnosis.relaxed(null, result, messages);

        assertTrue(text.contains("# Performance"), text);
        assertTrue(text.contains("- Preparation time: 1 s"), text);
        assertTrue(text.contains("- Calculation time: 4 s"), text);
    }
}
