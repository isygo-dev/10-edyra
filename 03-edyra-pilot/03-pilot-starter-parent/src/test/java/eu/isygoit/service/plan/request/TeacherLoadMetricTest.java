package eu.isygoit.service.plan.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The teacher daily-load metric is configurable (plan core load metrics). The default and every unusable value must
 * keep the historic TICKS behaviour so timetable generation does not change unless an administrator opts in.
 */
class TeacherLoadMetricTest {

    @Test
    void defaultsToTicksWhenNothingIsConfigured() {
        assertEquals("TICKS", SchoolResourceBuilder.normalizeLoadMetric(null));
        assertEquals("TICKS", SchoolResourceBuilder.normalizeLoadMetric("  "));
    }

    @Test
    void acceptsTheSupportedMetricsIgnoringCase() {
        assertEquals("TICKS", SchoolResourceBuilder.normalizeLoadMetric("ticks"));
        assertEquals("NET_TICKS", SchoolResourceBuilder.normalizeLoadMetric("net_ticks"));
        assertEquals("NET_TICKS_SPLIT", SchoolResourceBuilder.normalizeLoadMetric(" NET_TICKS_SPLIT "));
    }

    @Test
    void anythingElseFallsBackToTicks() {
        assertEquals("TICKS", SchoolResourceBuilder.normalizeLoadMetric("COUNT"));
        assertEquals("TICKS", SchoolResourceBuilder.normalizeLoadMetric("bogus"));
    }

    @Test
    void theTimetableConfigurationOverridesTheDeploymentDefault() {
        assertEquals("NET_TICKS", PlanRequestAssembler.resolveTeacherLoadMetric("NET_TICKS", "TICKS"));
        assertEquals("NET_TICKS_SPLIT", PlanRequestAssembler.resolveTeacherLoadMetric(" net_ticks_split ", "TICKS"));
    }

    @Test
    void anEmptyOrUnsupportedConfigurationFallsBackToTheDeploymentDefault() {
        assertEquals("NET_TICKS", PlanRequestAssembler.resolveTeacherLoadMetric(null, "NET_TICKS"));
        assertEquals("NET_TICKS", PlanRequestAssembler.resolveTeacherLoadMetric("  ", "NET_TICKS"));
        assertEquals("TICKS", PlanRequestAssembler.resolveTeacherLoadMetric("bogus", "TICKS"));
        assertEquals("TICKS", PlanRequestAssembler.resolveTeacherLoadMetric(null, null));
    }
}
