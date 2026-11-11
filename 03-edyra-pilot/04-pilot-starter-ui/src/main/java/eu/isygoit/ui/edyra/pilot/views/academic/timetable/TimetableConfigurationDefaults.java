package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTableConfigurationDto.BreakPeriod;
import eu.isygoit.dto.data.TimeTableConfigurationDto.BreakType;
import eu.isygoit.dto.data.TimeTableConfigurationDto.DaySchedule;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TimetableConfigurationDefaults {

    private static final Pattern OPENING_HOURS = Pattern.compile(
            "(\\d{1,2}:\\d{2})\\s*(?:-|\\u2013|\\u2014|to|\\u00e0)\\s*(\\d{1,2}:\\d{2})",
            Pattern.CASE_INSENSITIVE);
    private static final List<DayOfWeek> WEEK_ORDER = List.of(
            DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);

    private TimetableConfigurationDefaults() {
    }

    static Optional<Hours> parseOpeningHours(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        Matcher matcher = OPENING_HOURS.matcher(value);
        while (matcher.find()) {
            try {
                LocalTime start = LocalTime.parse(matcher.group(1));
                LocalTime end = LocalTime.parse(matcher.group(2));
                if (start.isBefore(end)) {
                    return Optional.of(new Hours(start, end));
                }
            } catch (DateTimeParseException ignored) {
                // Continue in case another valid range follows the malformed text.
            }
        }
        return Optional.empty();
    }

    static List<DaySchedule> defaultWeek(LocalTime start, LocalTime end) {
        return WEEK_ORDER.stream()
                .map(day -> {
                    boolean active = day != DayOfWeek.SUNDAY && day != DayOfWeek.SATURDAY;
                    return new DaySchedule(null, "DEFAULT", day, active,
                            active ? start : null, active ? end : null,
                            active ? defaultBreaks(start, end) : List.of());
                })
                .toList();
    }

    private static List<BreakPeriod> defaultBreaks(LocalTime start, LocalTime end) {
        List<BreakPeriod> breaks = new ArrayList<>();
        addBreakIfContained(breaks, start, end, BreakType.RECESS,
                LocalTime.of(10, 0), LocalTime.of(10, 15));
        addBreakIfContained(breaks, start, end, BreakType.LUNCH,
                LocalTime.of(11, 45), LocalTime.of(13, 30));
        return List.copyOf(breaks);
    }

    private static void addBreakIfContained(List<BreakPeriod> breaks, LocalTime dayStart, LocalTime dayEnd,
                                            BreakType type, LocalTime start, LocalTime end) {
        if (!start.isBefore(dayStart) && !end.isAfter(dayEnd)) {
            breaks.add(new BreakPeriod(start, end, type));
        }
    }

    record Hours(LocalTime start, LocalTime end) {
    }
}
