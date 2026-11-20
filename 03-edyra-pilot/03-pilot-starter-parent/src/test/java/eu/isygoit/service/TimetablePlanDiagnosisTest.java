package eu.isygoit.service;

import eu.isygoit.dto.data.PlanJobDto;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.Constraint;
import eu.isygoit.dto.request.ConstraintScope;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.RelaxationPolicy;
import eu.isygoit.dto.request.Task;
import eu.isygoit.dto.response.Relaxation;
import eu.isygoit.dto.response.SolveResult;
import eu.isygoit.enums.IEnumEnforcement;
import eu.isygoit.enums.IEnumSolverStatus;
import eu.isygoit.dto.response.CoreItem;
import eu.isygoit.dto.response.DiagnosticIssue;
import eu.isygoit.dto.response.Diagnostics;
import eu.isygoit.dto.response.InfeasibilityCore;
import org.junit.jupiter.api.Test;

import java.text.MessageFormat;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
            Map.entry(P + "failed.unknown.summary", "No timetable in time ({0})."),
            Map.entry(P + "retry.notice", "Simplified search started."),
            Map.entry(P + "relaxed.summary", "Rules were relaxed: {0}."),
            Map.entry(P + "facts.relaxed.title", "Relaxed rules"),
            Map.entry(P + "constraint.same_resource", "One teacher per class"),
            Map.entry(P + "fix.relaxed", "Give more availability."));

    private final TimetablePlanDiagnosis diagnosis = new TimetablePlanDiagnosis();

    private static final TimetablePlanDiagnosis.Messages MESSAGES = (key, args) -> {
        String text = BUNDLE.get(key);
        return text == null ? null : args == null || args.length == 0 ? text : MessageFormat.format(text, args);
    };

    private static PlanJobDto jobWith(Diagnostics diagnostics) {
        return PlanJobDto.builder().diagnostics(diagnostics).build();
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
    void aSolverUnknownFailureSaysThatNoTimetableWasFoundInTime() {
        PlanJobDto job = PlanJobDto.builder().errorCode("SOLVER_UNKNOWN").message("UNKNOWN").build();

        String text = diagnosis.failed(job, MESSAGES);

        assertEquals("No timetable in time (-).", text);
        assertEquals("Simplified search started.", diagnosis.retried(MESSAGES));
    }

    @Test
    void missingTranslationsNeverHideTheAnswer() {
        String text = diagnosis.noResult(null, (key, args) -> null);

        assertEquals(P + "noResult.summary", text);
    }

    @Test
    void applyFailureGivesItsOwnSummary() {
        String text = diagnosis.applyFailed("duplicate", null, null, MESSAGES);

        assertEquals("A lesson came twice.", text);
        assertFalse(text.contains("#"), text);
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
    void capacityOfACalendarIsTheRecurringTimeMinusTheBreaks() {
        RecurringWindow week = new RecurringWindow(
                Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY),
                LocalTime.of(8, 0), LocalTime.of(12, 0), null, null);
        RecurringWindow lunch = new RecurringWindow(
                Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY),
                LocalTime.of(10, 0), LocalTime.of(10, 15), null, null);
        Calendar calendar = new Calendar("c", "c", "UTC", List.of(), List.of(week), List.of(), List.of(lunch));

        // 3 days x 240 min - 3 breaks x 15 min
        assertEquals(675, TimetablePlanDiagnosis.minutes(calendar));
        assertEquals(0, TimetablePlanDiagnosis.minutes(null));
    }
}
