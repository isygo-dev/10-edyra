package eu.isygoit.service.plan.request;

import eu.isygoit.dto.request.Horizon;
import eu.isygoit.dto.request.Objective;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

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
