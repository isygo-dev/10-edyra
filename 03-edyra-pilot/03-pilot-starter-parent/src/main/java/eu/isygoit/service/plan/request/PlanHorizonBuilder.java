package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.Horizon;
import eu.isygoit.model.Room;
import eu.isygoit.model.RoomAvailabilityPeriod;
import eu.isygoit.model.TeacherPlanningProfile;
import eu.isygoit.model.TeacherWeeklyTimeRule;
import eu.isygoit.model.TeachingRequirement;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class PlanHorizonBuilder {

    private static final int TICK_SECONDS = 60;

    private PlanHorizonBuilder() {
    }

    public static Horizon build(LocalDate weekStartDate, ZoneId zone) {
        return new Horizon(
                weekStartDate.atStartOfDay(zone).toInstant(),
                weekStartDate.plusWeeks(1).atStartOfDay(zone).toInstant(),
                TICK_SECONDS);
    }

    public static Horizon build(LocalDate weekStartDate, ZoneId zone, int slotDurationMinutes,
                                String schoolYearCode, Map<DayOfWeek, DayPlan> dayPlans,
                                Collection<TeachingRequirement> requirements,
                                Collection<TeacherPlanningProfile> profiles,
                                Collection<Room> rooms) {
        Instant start = weekStartDate.atStartOfDay(zone).toInstant();
        Instant end = weekStartDate.plusWeeks(1).atStartOfDay(zone).toInstant();
        List<Long> alignedSeconds = new ArrayList<>();
        addDuration(alignedSeconds, slotDurationMinutes);
        alignedSeconds.add(Duration.between(start, end).getSeconds());

        if (dayPlans != null) {
            dayPlans.forEach((day, plan) -> {
                if (plan != null) {
                    addBoundary(alignedSeconds, weekStartDate, zone, day, plan.start());
                    addBoundary(alignedSeconds, weekStartDate, zone, day, plan.end());
                    plan.windows().forEach(window -> {
                        addBoundary(alignedSeconds, weekStartDate, zone, day, window.start());
                        addBoundary(alignedSeconds, weekStartDate, zone, day, window.end());
                    });
                }
            });
        }
        if (profiles != null) {
            profiles.stream().filter(profile -> profile != null).forEach(profile -> {
                if (profile.getWeeklyRules() != null) {
                    profile.getWeeklyRules().stream()
                            .filter(rule -> rule != null && isDefaultWeek(rule.getWeekPattern()))
                            .forEach(rule -> {
                                addBoundary(alignedSeconds, weekStartDate, zone,
                                        rule.getDayOfWeek(), rule.getStartTime());
                                addBoundary(alignedSeconds, weekStartDate, zone,
                                        rule.getDayOfWeek(), rule.getEndTime());
                            });
                }
            });
        }
        if (rooms != null) {
            rooms.stream().filter(room -> room != null && room.getAvailabilityPeriods() != null)
                    .flatMap(room -> room.getAvailabilityPeriods().stream())
                    .filter(period -> period != null && period.getSchoolYear() != null
                            && schoolYearCode != null && period.getSchoolYear().equalsIgnoreCase(schoolYearCode))
                    .forEach(period -> {
                        addBoundary(alignedSeconds, weekStartDate, zone,
                                period.getDayOfWeek(), period.getStartTime());
                        addBoundary(alignedSeconds, weekStartDate, zone,
                                period.getDayOfWeek(), period.getEndTime());
                    });
        }
        if (requirements != null) {
            requirements.stream().filter(requirement -> requirement != null)
                    .forEach(requirement -> addDuration(alignedSeconds,
                            requirement.getSessionDurationMinutes()));
        }

        // Weekly/daily load caps are NOT aligned to the grid: they are converted with a floor (conservative), so they
        // must not shrink the tick. The tick must also divide a day (Horizon invariant), hence the final gcd.
        long tickSeconds = gcd(alignedSeconds.stream().reduce(0L, PlanHorizonBuilder::gcd), 86_400L);
        return new Horizon(start, end, Math.toIntExact(tickSeconds));
    }

    private static void addBoundary(List<Long> alignedSeconds, LocalDate weekStartDate, ZoneId zone,
                                    DayOfWeek day, LocalTime time) {
        if (day == null || time == null) {
            return;
        }
        LocalDate date = weekStartDate.plusDays(Math.floorMod(day.getValue() - DayOfWeek.SUNDAY.getValue(), 7));
        Instant instant = date.atTime(time).atZone(zone).toInstant();
        long offsetSeconds = Duration.between(weekStartDate.atStartOfDay(zone).toInstant(), instant).getSeconds();
        if (offsetSeconds > 0) {
            alignedSeconds.add(offsetSeconds);
        }
    }

    private static void addDuration(List<Long> alignedSeconds, Integer minutes) {
        if (minutes != null && minutes != 0) {
            alignedSeconds.add(Math.abs(minutes * 60L));
        }
    }

    private static boolean isDefaultWeek(String weekPattern) {
        return weekPattern == null || weekPattern.isBlank() || "DEFAULT".equalsIgnoreCase(weekPattern);
    }

    private static long gcd(long first, long second) {
        while (second != 0) {
            long remainder = first % second;
            first = second;
            second = remainder;
        }
        return Math.abs(first);
    }
}
