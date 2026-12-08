package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTableConfigurationDto.BreakPeriod;
import eu.isygoit.dto.data.TimeTableConfigurationDto.CalendarException;
import eu.isygoit.dto.data.TimeTableConfigurationDto.CalendarExceptionType;
import eu.isygoit.dto.data.TimeTableConfigurationDto.DaySchedule;

import java.time.*;
import java.util.*;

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
            issues.add(error(GENERAL, "timezone.invalid", zone));
        }
        Integer slot = configuration.getSlotDurationMinutes();
        if (slot == null || slot < 1 || slot > 1440) {
            issues.add(error(GENERAL, "slot.range", value(slot)));
        }
        Integer maxAssessments = configuration.getMaxDailyAssessments();
        if (maxAssessments != null && maxAssessments < 1) {
            issues.add(error(GENERAL, "assessmentLimit.range", value(maxAssessments)));
        }
    }

    private static DayStats validateDay(DaySchedule schedule, Integer slotMinutes, List<Issue> issues) {
        String scope = dayScope(schedule.getDayOfWeek());
        String day = schedule.getDayOfWeek().name();
        if (schedule.getStartTime() == null || schedule.getEndTime() == null) {
            issues.add(error(scope, "day.hours.required", day,
                    value(schedule.getStartTime()), value(schedule.getEndTime())));
            return DayStats.EMPTY;
        }
        if (!schedule.getStartTime().isBefore(schedule.getEndTime())) {
            issues.add(error(scope, "day.hours.order", day,
                    value(schedule.getStartTime()), value(schedule.getEndTime())));
            return DayStats.EMPTY;
        }
        boolean breaksValid = true;
        LocalTime previousEnd = schedule.getStartTime();
        List<BreakPeriod> breaks = orderedBreaks(schedule);
        for (int index = 0; index < breaks.size(); index++) {
            BreakPeriod period = breaks.get(index);
            List<String> problems = breakProblems(
                    period, schedule.getStartTime(), schedule.getEndTime(), previousEnd);
            if (!problems.isEmpty()) {
                for (String problem : problems) {
                    issues.add(error(scope, problem, day, index + 1,
                            value(period.getStartTime()), value(period.getEndTime()),
                            value(previousEnd), value(schedule.getStartTime()), value(schedule.getEndTime())));
                }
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
            issues.add(error(scope, "day.noSlot", day, slotMinutes, stats.longestWindowMinutes(),
                    value(schedule.getStartTime()), value(schedule.getEndTime())));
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
        return breakProblems(period, dayStart, dayEnd, previousEnd).isEmpty();
    }

    /**
     * All applicable validation failures for a break, as i18n key suffixes.
     */
    private static List<String> breakProblems(BreakPeriod period, LocalTime dayStart, LocalTime dayEnd,
                                              LocalTime previousEnd) {
        List<String> problems = new ArrayList<>();
        if (period.getType() == null) {
            problems.add("break.type.required");
        }
        if (period.getStartTime() == null || period.getEndTime() == null) {
            problems.add("break.time.required");
            return problems;
        }
        if (!period.getStartTime().isBefore(period.getEndTime())) {
            problems.add("break.order");
            return problems;
        }
        if (period.getStartTime().isBefore(dayStart) || period.getEndTime().isAfter(dayEnd)) {
            problems.add("break.outside");
        }
        if (period.getStartTime().isBefore(previousEnd)) {
            problems.add("break.overlap");
        }
        return problems;
    }

    private static void validateExceptions(List<CalendarException> exceptions, LocalDate yearStart,
                                           LocalDate yearEnd, List<Issue> issues) {
        if (exceptions == null || exceptions.isEmpty()) {
            return;
        }
        Map<LocalDate, Integer> dates = new HashMap<>();
        int notApplied = 0;
        int specialHours = 0;
        List<String> notAppliedDates = new ArrayList<>();
        List<String> specialHoursDates = new ArrayList<>();
        for (int index = 0; index < exceptions.size(); index++) {
            CalendarException exception = exceptions.get(index);
            String scope = exceptionScope(index);
            if (exception == null) {
                continue;
            }
            String exceptionNumber = Integer.toString(index + 1);
            LocalDate date = exception.getExceptionDate();
            if (date == null) {
                issues.add(error(scope, "exception.date.required", exceptionNumber));
            } else {
                Integer previousIndex = dates.putIfAbsent(date, index + 1);
                if (previousIndex != null) {
                    issues.add(error(scope, "exception.date.duplicate", exceptionNumber, date, previousIndex));
                } else if (yearStart != null && yearEnd != null
                        && (date.isBefore(yearStart) || date.isAfter(yearEnd))) {
                    issues.add(warning(scope, "exception.date.outsideYear",
                            exceptionNumber, date, yearStart, yearEnd));
                }
            }
            CalendarExceptionType type = exception.getType();
            if (type == null) {
                issues.add(error(scope, "exception.type.required", exceptionNumber, value(date)));
                continue;
            }
            boolean timed = type == CalendarExceptionType.SPECIAL_HOURS
                    || type == CalendarExceptionType.PARTIAL_CLOSURE;
            if (timed) {
                if (exception.getStartTime() == null || exception.getEndTime() == null
                        || !exception.getStartTime().isBefore(exception.getEndTime())) {
                    issues.add(error(scope, "exception.time.invalid", exceptionNumber, value(date), type.name(),
                            value(exception.getStartTime()), value(exception.getEndTime())));
                }
            } else if (exception.getStartTime() != null || exception.getEndTime() != null) {
                issues.add(error(scope, "exception.time.notAllowed", exceptionNumber, value(date), type.name(),
                        value(exception.getStartTime()), value(exception.getEndTime())));
            }
            if (type == CalendarExceptionType.SPECIAL_HOURS) {
                specialHours++;
                specialHoursDates.add(exceptionDescription(index, date, type));
            } else {
                notApplied++;
                notAppliedDates.add(exceptionDescription(index, date, type));
            }
        }
        // Plan generation uses only the recurring DEFAULT week; dated exceptions are retained but never affect it.
        if (notApplied > 0) {
            issues.add(warning(GENERAL, "exceptions.notApplied", notApplied,
                    String.join(", ", notAppliedDates)));
        }
        if (specialHours > 0) {
            issues.add(warning(GENERAL, "exceptions.specialHours", specialHours,
                    String.join(", ", specialHoursDates)));
        }
    }

    private static String exceptionDescription(int index, LocalDate date, CalendarExceptionType type) {
        return "#" + (index + 1) + " " + value(date) + " (" + type.name() + ")";
    }

    private static String value(Object value) {
        return value == null ? "-" : value.toString();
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

    enum Severity {ERROR, WARNING}

    /**
     * One finding. {@code scope} is {@link #GENERAL}, {@code day:MONDAY} or {@code exception:3}; {@code key} is an
     * i18n key under {@link #KEY}; {@code args} are the {@code MessageFormat} parameters.
     */
    record Issue(Severity severity, String scope, String key, List<Object> args) {
    }

    /**
     * Weekly totals shown in the summary strip.
     */
    record Stats(int activeDays, int weeklyTeachingMinutes, int weeklySlots) {
    }

    /**
     * Teaching minutes and lesson start slots of one day (slot starts every slot length inside each window).
     */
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
}
