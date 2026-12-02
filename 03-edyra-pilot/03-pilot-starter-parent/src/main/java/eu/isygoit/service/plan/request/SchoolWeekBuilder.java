package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.exception.TimetablePlanException;
import org.springframework.http.HttpStatus;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SchoolWeekBuilder {

    private SchoolWeekBuilder() {
    }

    public static Map<DayOfWeek, DayPlan> build(TimeTableConfigurationDto configuration, int slotMinutes) {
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
            List<TimeRange> windows = SchoolSlotBuilder.splitAroundBreaks(schedule.getDayOfWeek(),
                    schedule.getStartTime(), schedule.getEndTime(), schedule.getBreaks(),
                    SchoolWeekBuilder::badRequest);
            int longestWindow = windows.stream()
                    .mapToInt(window -> (int) ChronoUnit.MINUTES.between(window.start(), window.end()))
                    .max().orElse(0);
            if (longestWindow < slotMinutes) {
                throw badRequest("week.noSlot", new Object[]{schedule.getDayOfWeek(), slotMinutes},
                        "No teaching period on " + schedule.getDayOfWeek()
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

    private static String defaultPattern(String pattern) {
        return pattern == null || pattern.isBlank() ? "DEFAULT" : pattern.trim();
    }

    private static TimetablePlanException badRequest(String code, String message) {
        return new TimetablePlanException(HttpStatus.BAD_REQUEST, code, message);
    }

    private static TimetablePlanException badRequest(String code, Object[] args, String message) {
        return new TimetablePlanException(HttpStatus.BAD_REQUEST, code, message, args);
    }
}
