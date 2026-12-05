package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTableConfigurationDto.*;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableConfigurationValidator.Result;
import eu.isygoit.ui.edyra.pilot.views.academic.timetable.TimetableConfigurationValidator.Severity;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimetableConfigurationValidatorTest {

    private static final BreakPeriod RECESS =
            new BreakPeriod(LocalTime.of(10, 0), LocalTime.of(10, 15), BreakType.RECESS);
    private static final BreakPeriod LUNCH =
            new BreakPeriod(LocalTime.of(11, 45), LocalTime.of(13, 30), BreakType.LUNCH);

    private static DaySchedule monday(LocalTime start, LocalTime end, BreakPeriod... breaks) {
        return new DaySchedule(null, "DEFAULT", DayOfWeek.MONDAY, true, start, end, List.of(breaks));
    }

    private static TimeTableConfigurationDto config(int slot, DaySchedule... days) {
        TimeTableConfigurationDto dto = new TimeTableConfigurationDto();
        dto.setName("Proposal");
        dto.setTimeZone("Africa/Tunis");
        dto.setSlotDurationMinutes(slot);
        dto.setDaySchedules(new ArrayList<>(List.of(days)));
        dto.setExceptions(new ArrayList<>());
        return dto;
    }

    private static boolean hasKey(Result result, String key) {
        return result.issues().stream().anyMatch(issue -> issue.key().equals(key));
    }

    private static TimetableConfigurationValidator.Issue issue(Result result, String key) {
        return result.issues().stream().filter(item -> item.key().equals(key)).findFirst().orElseThrow();
    }

    @Test
    void defaultWeekIsValidAndTotalsMatchThePlanSlotGrid() {
        // 08:30-10:00 (90 min -> 1 slot of 55), 10:15-11:45 (90 -> 1), 13:30-15:45 (135 -> 2) = 4 slots, 315 minutes
        Result result = TimetableConfigurationValidator.validate(
                config(55, monday(LocalTime.of(8, 30), LocalTime.of(15, 45), RECESS, LUNCH)), null, null);

        assertFalse(result.hasErrors());
        assertEquals(1, result.stats().activeDays());
        assertEquals(315, result.stats().weeklyTeachingMinutes());
        assertEquals(4, result.stats().weeklySlots());
    }

    @Test
    void generalFieldsAreRequired() {
        TimeTableConfigurationDto dto = config(0, monday(LocalTime.of(8, 0), LocalTime.of(12, 0)));
        dto.setName(" ");
        dto.setTimeZone("Mars/Olympus");

        Result result = TimetableConfigurationValidator.validate(dto, null, null);

        assertTrue(hasKey(result, "name.required"));
        assertTrue(hasKey(result, "timezone.invalid"));
        assertTrue(hasKey(result, "slot.range"));
    }

    @Test
    void dailyAssessmentLimitIsOptionalButMustBePositiveWhenConfigured() {
        TimeTableConfigurationDto dto = config(55, monday(LocalTime.of(8, 0), LocalTime.of(12, 0)));
        assertFalse(TimetableConfigurationValidator.validate(dto, null, null).hasErrors());

        dto.setMaxDailyAssessments(0);
        Result result = TimetableConfigurationValidator.validate(dto, null, null);

        assertTrue(hasKey(result, "assessmentLimit.range"));
        assertEquals(List.of("0"), issue(result, "assessmentLimit.range").args());
    }

    @Test
    void aWeekWithoutActiveDayIsRejected() {
        DaySchedule closed = new DaySchedule(null, "DEFAULT", DayOfWeek.MONDAY, false, null, null, List.of());

        assertTrue(hasKey(TimetableConfigurationValidator.validate(config(55, closed), null, null),
                "week.noActiveDay"));
    }

    @Test
    void hoursAndBreaksAreCheckedLikeTheServerDoes() {
        assertTrue(hasKey(TimetableConfigurationValidator.validate(
                config(55, monday(null, LocalTime.of(12, 0))), null, null), "day.hours.required"));
        assertTrue(hasKey(TimetableConfigurationValidator.validate(
                config(55, monday(LocalTime.of(12, 0), LocalTime.of(8, 0))), null, null), "day.hours.order"));
        assertTrue(hasKey(TimetableConfigurationValidator.validate(
                        config(55, monday(LocalTime.of(8, 0), LocalTime.of(12, 0),
                                new BreakPeriod(LocalTime.of(11, 0), LocalTime.of(13, 0), BreakType.LUNCH))), null, null),
                "break.outside"));
        assertTrue(hasKey(TimetableConfigurationValidator.validate(
                        config(55, monday(LocalTime.of(8, 0), LocalTime.of(16, 0),
                                new BreakPeriod(LocalTime.of(10, 0), LocalTime.of(11, 0), BreakType.RECESS),
                                new BreakPeriod(LocalTime.of(10, 30), LocalTime.of(12, 0), BreakType.LUNCH))), null, null),
                "break.overlap"));
        assertTrue(hasKey(TimetableConfigurationValidator.validate(
                        config(55, monday(LocalTime.of(8, 0), LocalTime.of(16, 0),
                                new BreakPeriod(LocalTime.of(10, 0), LocalTime.of(9, 0), BreakType.RECESS))), null, null),
                "break.order"));
        assertTrue(hasKey(TimetableConfigurationValidator.validate(
                        config(55, monday(LocalTime.of(8, 0), LocalTime.of(16, 0),
                                new BreakPeriod(LocalTime.of(10, 0), LocalTime.of(11, 0), null))), null, null),
                "break.type.required"));
    }

    @Test
    void aDayThatCannotHoldOneSlotIsRejectedBeforePlanWouldRefuseIt() {
        Result result = TimetableConfigurationValidator.validate(
                config(55, monday(LocalTime.of(8, 0), LocalTime.of(8, 45))), null, null);

        assertTrue(hasKey(result, "day.noSlot"));
        assertEquals(List.of("MONDAY", 55, 45, "08:00", "08:45"),
                issue(result, "day.noSlot").args());
        assertEquals(0, result.stats().weeklySlots());
    }

    @Test
    void validationIssuesIncludeTheConfiguredValuesNeededToCorrectTheDraft() {
        TimeTableConfigurationDto dto = config(0, monday(LocalTime.of(8, 0), LocalTime.of(16, 0),
                new BreakPeriod(LocalTime.of(10, 0), LocalTime.of(11, 0), BreakType.RECESS),
                new BreakPeriod(LocalTime.of(10, 30), LocalTime.of(12, 0), BreakType.LUNCH)));
        dto.setTimeZone("Mars/Olympus");

        Result result = TimetableConfigurationValidator.validate(dto, null, null);

        assertEquals(List.of("Mars/Olympus"), issue(result, "timezone.invalid").args());
        assertEquals(List.of("0"), issue(result, "slot.range").args());
        assertEquals(List.of("MONDAY", 2, "10:30", "12:00", "11:00", "08:00", "16:00"),
                issue(result, "break.overlap").args());
    }

    @Test
    void reportsIndependentProblemsOnTheSameBreakTogether() {
        Result result = TimetableConfigurationValidator.validate(
                config(55, monday(LocalTime.of(8, 0), LocalTime.of(16, 0),
                        new BreakPeriod(null, null, null))), null, null);

        assertTrue(hasKey(result, "break.type.required"));
        assertTrue(hasKey(result, "break.time.required"));
    }

    @Test
    void exceptionsAreValidatedAndDatedClosuresAreFlaggedAsNotApplied() {
        TimeTableConfigurationDto dto = config(55, monday(LocalTime.of(8, 0), LocalTime.of(12, 0)));
        LocalDate date = LocalDate.of(2026, 10, 12);
        dto.getExceptions().add(new CalendarException(null, date, CalendarExceptionType.HOLIDAY, null, null, null));
        dto.getExceptions().add(new CalendarException(null, date, CalendarExceptionType.SCHOOL_CLOSED, null, null, null));
        dto.getExceptions().add(new CalendarException(null, LocalDate.of(2026, 11, 2),
                CalendarExceptionType.SPECIAL_HOURS, LocalTime.of(9, 0), null, null));
        dto.getExceptions().add(new CalendarException(null, LocalDate.of(2026, 11, 3),
                CalendarExceptionType.HOLIDAY, LocalTime.of(9, 0), LocalTime.of(10, 0), null));

        Result result = TimetableConfigurationValidator.validate(dto, null, null);

        assertTrue(hasKey(result, "exception.date.duplicate"));
        assertTrue(hasKey(result, "exception.time.invalid"));
        assertTrue(hasKey(result, "exception.time.notAllowed"));
        assertEquals(List.of("2", date, 1), issue(result, "exception.date.duplicate").args());
        assertEquals(List.of("3", "2026-11-02", "SPECIAL_HOURS", "09:00", "-"),
                issue(result, "exception.time.invalid").args());
        assertTrue(result.issues().stream().anyMatch(issue ->
                issue.scope().equals(TimetableConfigurationValidator.exceptionScope(1))));
    }

    @Test
    void validExceptionsOnlyProduceWarnings() {
        TimeTableConfigurationDto dto = config(55, monday(LocalTime.of(8, 0), LocalTime.of(12, 0)));
        dto.getExceptions().add(new CalendarException(null, LocalDate.of(2026, 10, 12),
                CalendarExceptionType.HOLIDAY, null, null, null));
        dto.getExceptions().add(new CalendarException(null, LocalDate.of(2027, 7, 1),
                CalendarExceptionType.SPECIAL_HOURS, LocalTime.of(9, 0), LocalTime.of(11, 0), null));

        Result result = TimetableConfigurationValidator.validate(dto,
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertFalse(result.hasErrors());
        assertTrue(hasKey(result, "exceptions.notApplied"));
        assertTrue(hasKey(result, "exceptions.specialHours"));
        assertTrue(hasKey(result, "exception.date.outsideYear"));
        assertEquals(List.of(1, "#1 2026-10-12 (HOLIDAY)"),
                issue(result, "exceptions.notApplied").args());
        assertEquals(List.of(1, "#2 2027-07-01 (SPECIAL_HOURS)"),
                issue(result, "exceptions.specialHours").args());
        assertEquals(3, result.warningCount());
        assertTrue(result.issues().stream().allMatch(issue -> issue.severity() == Severity.WARNING));
    }
}
