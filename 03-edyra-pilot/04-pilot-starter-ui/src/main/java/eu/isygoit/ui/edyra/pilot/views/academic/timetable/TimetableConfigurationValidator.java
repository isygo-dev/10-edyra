package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTableConfigurationDto.BreakPeriod;
import eu.isygoit.dto.data.TimeTableConfigurationDto.CalendarException;
import eu.isygoit.dto.data.TimeTableConfigurationDto.CalendarExceptionType;
import eu.isygoit.dto.data.TimeTableConfigurationDto.DaySchedule;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Client-side pre-flight validation of a timetable configuration draft.
 *
 * <p>It mirrors, rule for rule, what the server enforces on save
 * ({@code TimeTableConfigurationService.validateConfiguration}, {@code TimeTableDaySchedule.isScheduleValid},
 * {@code SchoolCalendarException.isTimeRangeValid}) and adds the checks that the Plan request factory
 * ({@code TimetablePlanRequestFactory}) would otherwise reject much later, at generation time. It never
 * replaces the server validation: it only lets the user fix every problem before the round trip.
 *
 * <p>Pure and stateless, so it is unit-testable without Vaadin. All times are wall-clock
 * {@link LocalTime}s of the configuration's own time zone; durations are in minutes (one Plan tick).
 */
final class TimetableConfigurationValidator {

    static final String KEY = "timetable.configuration.validation.";
    static final String GENERAL = "general";
    private static final String DAY_PREFIX = "day:";
    private static final String EXCEPTION_PREFIX = "exception:";

    private TimetableConfigurationValidator() {
    }

    static String dayScope(DayOfWeek day) {
        return DAY_PREFIX + day.name();
    }

    static String exceptionScope(int index) {
        return EXCEPTION_PREFIX + index;
    }

    enum Severity {ERROR, WARNING}

    /**
     * One finding. {@code scope} is {@link #GENERAL}, {@code day:MONDAY} or {@code exception:3}; {@code key} is an
     * i18n key under {@link #KEY}; {@code args} are the {@code MessageFormat} parameters.
     */
    record Issue(Severity severity, String scope, String key, List<Object> args) {
    }

    /** Weekly totals shown in the summary strip. */
    record Stats(int activeDays, int weeklyTeachingMinutes, int weeklySlots) {
    }

    /** Teaching minutes and lesson start slots of one day (slot starts every slot length inside each window). */
    record DayStats(int teachingMinutes, int slots, int longestWindowMinutes) {
        static final DayStats EMPTY = new DayStats(0, 0, 0);
    }

    record Result(List<Issue> issues, Stats stats) {
        boolean hasErrors() {
            return errorCount() > 0;
        }

        long errorCount() {
            return issues.stream().filter(issue -> issue.severity() == Severity.ERROR).count();
        }

        long warningCount() {
            return issues.stream().filter(issue -> issue.severity() == Severity.WARNING).count();
        }
    }

    /**
     * @param yearStart first day of the school year, or null when unknown (disables the out-of-year warning)
     * @param yearEnd   last day of the school year, or null when unknown
     */
    static Result validate(TimeTableConfigurationDto configuration, LocalDate yearStart, LocalDate yearEnd) {
        List<Issue> issues = new ArrayList<>();
        if (configuration == null) {
            return new Result(issues, new Stats(0, 0, 0));
        }
        validateGeneral(configuration, issues);
        Integer slot = configuration.getSlotDurationMinutes();
        boolean slotValid = slot != null && slot >= 1 && slot <= 1440;

        int activeDays = 0;
        int minutes = 0;
        int slots = 0;
        List<DaySchedule> schedules = configuration.getDaySchedules() == null
                ? List.of() : configuration.getDaySchedules();
        for (DaySchedule schedule : schedules) {
            if (schedule == null || schedule.getDayOfWeek() == null || !Boolean.TRUE.equals(schedule.getActive())) {
                continue;
            }
            activeDays++;
            DayStats stats = validateDay(schedule, slotValid ? slot : null, issues);
            minutes += stats.teachingMinutes();
            slots += stats.slots();
        }
        if (activeDays == 0) {
            issues.add(error(GENERAL, "week.noActiveDay"));
        }
        validateExceptions(configuration.getExceptions(), yearStart, yearEnd, issues);
        return new Result(List.copyOf(issues), new Stats(activeDays, minutes, slots));
    }

    /**
     * Teaching windows of an active day: the day hours minus the breaks, in start order.
     * Empty when the day is not active or its hours/breaks are not a valid, non-overlapping layout.
     */
    static Optional<List<LocalTime[]>> teachingWindows(DaySchedule schedule) {
        if (schedule == null || !Boolean.TRUE.equals(schedule.getActive())
                || schedule.getStartTime() == null || schedule.getEndTime() == null
                || !schedule.getStartTime().isBefore(schedule.getEndTime())) {
            return Optional.empty();
        }
        List<BreakPeriod> ordered = orderedBreaks(schedule);
        List<LocalTime[]> windows = new ArrayList<>();
        LocalTime cursor = schedule.getStartTime();
        for (BreakPeriod period : ordered) {
            if (!validBreak(period, schedule.getStartTime(), schedule.getEndTime(), cursor)) {
                return Optional.empty();
            }
            if (cursor.isBefore(period.getStartTime())) {
                windows.add(new LocalTime[]{cursor, period.getStartTime()});
            }
            cursor = period.getEndTime();
        }
        if (cursor.isBefore(schedule.getEndTime())) {
            windows.add(new LocalTime[]{cursor, schedule.getEndTime()});
        }
        return Optional.of(windows);
    }

    static DayStats dayStats(DaySchedule schedule, Integer slotMinutes) {
        Optional<List<LocalTime[]>> windows = teachingWindows(schedule);
        if (windows.isEmpty()) {
            return DayStats.EMPTY;
        }
        boolean slotValid = slotMinutes != null && slotMinutes >= 1 && slotMinutes <= 1440;
        int minutes = 0;
        int slots = 0;
        int longest = 0;
        for (LocalTime[] window : windows.get()) {
            int length = (int) Duration.between(window[0], window[1]).toMinutes();
            minutes += length;
            longest = Math.max(longest, length);
            if (slotValid) {
                slots += length / slotMinutes;
            }
        }
        return new DayStats(minutes, slots, longest);
    }

    private static void validateGeneral(TimeTableConfigurationDto configuration, List<Issue> issues) {
        if (blank(configuration.getName())) {
            issues.add(error(GENERAL, "name.required"));
        }
        String zone = configuration.getTimeZone() == null ? "" : configuration.getTimeZone().trim();
        if (zone.isEmpty()) {
            issues.add(error(GENERAL, "timezone.required"));
        } else if (!ZoneId.getAvailableZoneIds().contains(zone)) {
            issues.add(error(GENERAL, "timezone.invalid"));
        }
        Integer slot = configuration.getSlotDurationMinutes();
        if (slot == null || slot < 1 || slot > 1440) {
            issues.add(error(GENERAL, "slot.range"));
        }
    }

    private static DayStats validateDay(DaySchedule schedule, Integer slotMinutes, List<Issue> issues) {
        String scope = dayScope(schedule.getDayOfWeek());
        String day = schedule.getDayOfWeek().name();
        if (schedule.getStartTime() == null || schedule.getEndTime() == null) {
            issues.add(error(scope, "day.hours.required", day));
            return DayStats.EMPTY;
        }
        if (!schedule.getStartTime().isBefore(schedule.getEndTime())) {
            issues.add(error(scope, "day.hours.order", day));
            return DayStats.EMPTY;
        }
        boolean breaksValid = true;
        LocalTime previousEnd = schedule.getStartTime();
        for (BreakPeriod period : orderedBreaks(schedule)) {
            String problem = breakProblem(period, schedule.getStartTime(), schedule.getEndTime(), previousEnd);
            if (problem != null) {
                issues.add(error(scope, problem, day));
                breaksValid = false;
                continue;
            }
            previousEnd = period.getEndTime();
        }
        if (!breaksValid) {
            return DayStats.EMPTY;
        }
        DayStats stats = dayStats(schedule, slotMinutes);
        if (slotMinutes != null && stats.longestWindowMinutes() < slotMinutes) {
            issues.add(error(scope, "day.noSlot", day, slotMinutes));
        }
        return stats;
    }

    private static List<BreakPeriod> orderedBreaks(DaySchedule schedule) {
        List<BreakPeriod> breaks = new ArrayList<>();
        if (schedule.getBreaks() != null) {
            schedule.getBreaks().stream().filter(java.util.Objects::nonNull).forEach(breaks::add);
        }
        breaks.sort(Comparator.comparing(BreakPeriod::getStartTime,
                Comparator.nullsFirst(Comparator.naturalOrder())));
        return breaks;
    }

    private static boolean validBreak(BreakPeriod period, LocalTime dayStart, LocalTime dayEnd, LocalTime previousEnd) {
        return breakProblem(period, dayStart, dayEnd, previousEnd) == null;
    }

    /** First rule the break breaks, as an i18n key suffix, or null when it is valid. */
    private static String breakProblem(BreakPeriod period, LocalTime dayStart, LocalTime dayEnd,
                                       LocalTime previousEnd) {
        if (period.getType() == null) {
            return "break.type.required";
        }
        if (period.getStartTime() == null || period.getEndTime() == null) {
            return "break.time.required";
        }
        if (!period.getStartTime().isBefore(period.getEndTime())) {
            return "break.order";
        }
        if (period.getStartTime().isBefore(dayStart) || period.getEndTime().isAfter(dayEnd)) {
            return "break.outside";
        }
        if (period.getStartTime().isBefore(previousEnd)) {
            return "break.overlap";
        }
        return null;
    }

    private static void validateExceptions(List<CalendarException> exceptions, LocalDate yearStart,
                                           LocalDate yearEnd, List<Issue> issues) {
        if (exceptions == null || exceptions.isEmpty()) {
            return;
        }
        Set<LocalDate> dates = new HashSet<>();
        int notApplied = 0;
        int specialHours = 0;
        for (int index = 0; index < exceptions.size(); index++) {
            CalendarException exception = exceptions.get(index);
            String scope = exceptionScope(index);
            if (exception == null) {
                continue;
            }
            LocalDate date = exception.getExceptionDate();
            if (date == null) {
                issues.add(error(scope, "exception.date.required"));
            } else if (!dates.add(date)) {
                issues.add(error(scope, "exception.date.duplicate", date));
            } else if (yearStart != null && yearEnd != null && (date.isBefore(yearStart) || date.isAfter(yearEnd))) {
                issues.add(warning(scope, "exception.date.outsideYear", date));
            }
            CalendarExceptionType type = exception.getType();
            if (type == null) {
                issues.add(error(scope, "exception.type.required"));
                continue;
            }
            boolean timed = type == CalendarExceptionType.SPECIAL_HOURS
                    || type == CalendarExceptionType.PARTIAL_CLOSURE;
            if (timed) {
                if (exception.getStartTime() == null || exception.getEndTime() == null
                        || !exception.getStartTime().isBefore(exception.getEndTime())) {
                    issues.add(error(scope, "exception.time.invalid"));
                }
            } else if (exception.getStartTime() != null || exception.getEndTime() != null) {
                issues.add(error(scope, "exception.time.notAllowed"));
            }
            if (type == CalendarExceptionType.SPECIAL_HOURS) {
                specialHours++;
            } else {
                notApplied++;
            }
        }
        // The Plan request is built from the recurring DEFAULT week only: dated closures are stored and shown but
        // do not change the generated week, and one-off special hours make generation refuse the request.
        if (notApplied > 0) {
            issues.add(warning(GENERAL, "exceptions.notApplied", notApplied));
        }
        if (specialHours > 0) {
            issues.add(warning(GENERAL, "exceptions.specialHours", specialHours));
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static Issue error(String scope, String key, Object... args) {
        return new Issue(Severity.ERROR, scope, key, List.of(args));
    }

    private static Issue warning(String scope, String key, Object... args) {
        return new Issue(Severity.WARNING, scope, key, List.of(args));
    }
}
