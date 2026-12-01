package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.request.Calendar;
import eu.isygoit.dto.request.RecurringWindow;
import eu.isygoit.dto.request.params.PreferredWindowsParams;
import eu.isygoit.model.Room;
import eu.isygoit.model.RoomAvailabilityPeriod;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.TeacherPlanningProfile;
import eu.isygoit.model.TeacherWeeklyTimeRule;
import eu.isygoit.model.TeacherWorkingDay;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CalendarBuilder {

    private CalendarBuilder() {
    }

    public static List<RecurringWindow> schoolWindows(Map<DayOfWeek, DayPlan> dayPlans,
                                                       Set<DayOfWeek> onlyDays) {
        List<RecurringWindow> result = new ArrayList<>();
        dayPlans.forEach((day, plan) -> {
            if (!onlyDays.isEmpty() && !onlyDays.contains(day)) {
                return;
            }
            plan.windows().forEach(window -> result.add(recurring(day, window)));
        });
        return result;
    }

    public static List<RecurringWindow> teacherWindows(TeacherPlanningProfile profile,
                                                        Map<DayOfWeek, DayPlan> dayPlans) {
        List<RecurringWindow> result = new ArrayList<>();
        for (Map.Entry<DayOfWeek, DayPlan> entry : dayPlans.entrySet()) {
            DayOfWeek day = entry.getKey();
            if (profile != null && !workingDay(profile, day)) {
                continue;
            }
            List<TimeRange> available = new ArrayList<>(entry.getValue().windows());
            if (profile != null) {
                List<TimeRange> blocked = new ArrayList<>();
                if (profile.getWeeklyRules() != null) {
                    profile.getWeeklyRules().stream()
                            .filter(rule -> rule.getType() == TeacherWeeklyTimeRule.Type.UNAVAILABLE
                                    && rule.getDayOfWeek() == day && "DEFAULT".equalsIgnoreCase(rule.getWeekPattern()))
                            .map(rule -> new TimeRange(rule.getStartTime(), rule.getEndTime()))
                            .forEach(blocked::add);
                }
                available = TimeRanges.subtract(available, blocked);
            }
            available.forEach(window -> result.add(recurring(day, window)));
        }
        return result;
    }

    public static List<RecurringWindow> roomWindows(Room room, Map<DayOfWeek, DayPlan> dayPlans,
                                                     SchoolYear year) {
        List<RoomAvailabilityPeriod> periods = room.getAvailabilityPeriods() == null ? List.of()
                : room.getAvailabilityPeriods().stream()
                .filter(period -> period != null && period.getDayOfWeek() != null
                        && period.getStartTime() != null && period.getEndTime() != null
                        && period.getStartTime().isBefore(period.getEndTime())
                        && period.getSchoolYear() != null
                        && period.getSchoolYear().equalsIgnoreCase(year.getCode()))
                .toList();
        List<RecurringWindow> result = new ArrayList<>();
        dayPlans.forEach((day, plan) -> {
            List<TimeRange> windows = plan.windows();
            if (!periods.isEmpty()) {
                windows = TimeRanges.intersect(windows, periods.stream()
                        .filter(period -> period.getDayOfWeek() == day)
                        .map(period -> new TimeRange(period.getStartTime(), period.getEndTime()))
                        .toList());
            }
            windows.forEach(window -> result.add(recurring(day, window)));
        });
        return result;
    }

    public static List<PreferredWindowsParams.Window> absoluteWindows(
            DayOfWeek day, List<TimeRange> ranges, LocalDate weekStartDate, ZoneId zone) {
        LocalDate date = weekStartDate.with(java.time.temporal.TemporalAdjusters.nextOrSame(day));
        return ranges.stream().filter(range -> range.start().isBefore(range.end()))
                .map(range -> new PreferredWindowsParams.Window(
                        date.atTime(range.start()).atZone(zone).toInstant(),
                        date.atTime(range.end()).atZone(zone).toInstant()))
                .toList();
    }

    public static boolean workingDay(TeacherPlanningProfile profile, DayOfWeek day) {
        Collection<TeacherWorkingDay> days = profile.getWorkingDays() == null
                ? List.of() : profile.getWorkingDays();
        if (days.isEmpty()) {
            return true;
        }
        TeacherWorkingDay defaultDay = days.stream()
                .filter(rule -> rule.getDayOfWeek() == day && "DEFAULT".equalsIgnoreCase(rule.getWeekPattern()))
                .findFirst().orElse(null);
        return defaultDay == null || !Boolean.FALSE.equals(defaultDay.getWorking());
    }

    public static Calendar calendar(String id, String name, ZoneId zone, List<RecurringWindow> windows) {
        return new Calendar(id, name, zone.getId(), List.of(), windows, List.of(), List.of());
    }

    private static RecurringWindow recurring(DayOfWeek day, TimeRange range) {
        return new RecurringWindow(Set.of(day), range.start(), range.end(), null, null);
    }
}
