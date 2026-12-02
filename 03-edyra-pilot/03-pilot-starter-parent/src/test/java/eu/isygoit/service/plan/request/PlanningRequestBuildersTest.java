package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.Horizon;
import eu.isygoit.dto.request.Objective;
import eu.isygoit.model.Room;
import eu.isygoit.model.RoomAvailabilityPeriod;
import eu.isygoit.model.TeacherPlanningProfile;
import eu.isygoit.model.TeacherWeeklyTimeRule;
import eu.isygoit.model.TeachingRequirement;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanningRequestBuildersTest {

    @Test
    void horizonUsesLocalWeekBoundariesAcrossDaylightSavingTime() {
        LocalDate weekStart = LocalDate.of(2026, 3, 8);
        ZoneId zone = ZoneId.of("America/New_York");

        Horizon horizon = PlanHorizonBuilder.build(weekStart, zone);

        assertEquals(weekStart.atStartOfDay(zone).toInstant(), horizon.start());
        assertEquals(weekStart.plusWeeks(1).atStartOfDay(zone).toInstant(), horizon.end());
        assertEquals(Duration.ofHours(167), Duration.between(horizon.start(), horizon.end()));
        assertEquals(60, horizon.tickSeconds());
    }

    @Test
    void horizonTickUsesGreatestCommonDivisorOfScheduleAndLessonDurations() {
        LocalDate weekStart = LocalDate.of(2026, 3, 8);
        ZoneId zone = ZoneId.of("America/New_York");
        Map<DayOfWeek, DayPlan> dayPlans = Map.of(DayOfWeek.MONDAY, new DayPlan(
                LocalTime.of(8, 0), LocalTime.NOON,
                List.of(new TimeRange(LocalTime.of(8, 0), LocalTime.of(10, 0)),
                        new TimeRange(LocalTime.of(10, 15), LocalTime.NOON))));
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setSessionDurationMinutes(45);

        Horizon horizon = PlanHorizonBuilder.build(weekStart, zone, 60, "2025-26",
                dayPlans, List.of(requirement), List.of(), List.of());

        assertEquals(900, horizon.tickSeconds());
        assertEquals(Duration.ofHours(167), Duration.between(horizon.start(), horizon.end()));
    }

    @Test
    void horizonTickIncludesTeacherAndRoomAvailabilityBoundaries() {
        LocalDate weekStart = LocalDate.of(2026, 3, 8);
        ZoneId zone = ZoneId.of("America/New_York");
        Map<DayOfWeek, DayPlan> dayPlans = Map.of(DayOfWeek.MONDAY, new DayPlan(
                LocalTime.of(8, 0), LocalTime.NOON,
                List.of(new TimeRange(LocalTime.of(8, 0), LocalTime.of(10, 0)),
                        new TimeRange(LocalTime.of(10, 15), LocalTime.NOON))));
        TeachingRequirement requirement = new TeachingRequirement();
        requirement.setSessionDurationMinutes(45);

        TeacherPlanningProfile profile = new TeacherPlanningProfile();
        profile.setWeeklyRules(Set.of(new TeacherWeeklyTimeRule("DEFAULT", DayOfWeek.MONDAY,
                LocalTime.of(10, 7), LocalTime.of(10, 22), TeacherWeeklyTimeRule.Type.PREFERRED, 1)));
        Horizon teacherBoundaryHorizon = PlanHorizonBuilder.build(weekStart, zone, 60, "2025-26",
                dayPlans, List.of(requirement), List.of(profile), List.of());
        assertEquals(60, teacherBoundaryHorizon.tickSeconds());

        Room room = new Room();
        room.setAvailabilityPeriods(List.of(new RoomAvailabilityPeriod(DayOfWeek.MONDAY,
                LocalTime.of(10, 10), LocalTime.of(11, 50), null, null, "2025-26")));
        Horizon roomBoundaryHorizon = PlanHorizonBuilder.build(weekStart, zone, 60, "2025-26",
                dayPlans, List.of(requirement), List.of(), List.of(room));
        assertEquals(300, roomBoundaryHorizon.tickSeconds());
    }

    @Test
    void objectiveBuilderOmitsSimplifiedObjectivesAndKeepsStrictObjectiveNonRetryable() {
        assertEquals(List.of(), ObjectiveBuilder.build(true, false));

        Objective comfort = ObjectiveBuilder.build(false, false).get(0);
        Objective strict = ObjectiveBuilder.build(false, true).get(0);

        assertEquals(ObjectiveBuilder.EARLY_COMPACT_DAYS, comfort.id());
        assertEquals(1, comfort.tier());
        assertEquals(ObjectiveBuilder.EARLY_COMPACT_DAYS_STRICT, strict.id());
        assertEquals(1, strict.tier());
        assertTrue(ObjectiveBuilder.isComfortObjective(comfort.id()));
        assertFalse(ObjectiveBuilder.isComfortObjective(strict.id()));
    }
}
