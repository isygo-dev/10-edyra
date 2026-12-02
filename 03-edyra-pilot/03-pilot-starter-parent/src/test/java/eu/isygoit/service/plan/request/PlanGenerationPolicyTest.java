package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.request.SolverOptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlanGenerationPolicyTest {

    @Test
    void flexibleLevelFindsFeasibilityWithoutOptimization() {
        PlanGenerationPolicy.Profile profile = PlanGenerationPolicy.profile(1);

        assertEquals(300, profile.seconds());
        assertEquals(SolverOptions.SolverProfile.FAST_FEASIBLE, profile.solverProfile());
        assertEquals(SolverOptions.FeasibilityMode.FORCE_FEASIBLE, profile.feasibilityMode());
    }

    @Test
    void balancedAndHigherLevelsExplicitlyOptimize() {
        PlanGenerationPolicy.Profile balanced = PlanGenerationPolicy.profile(2);
        PlanGenerationPolicy.Profile demanding = PlanGenerationPolicy.profile(3);
        PlanGenerationPolicy.Profile strict = PlanGenerationPolicy.profile(4);

        assertEquals(SolverOptions.FeasibilityMode.FORCE_OPTIMIZE, balanced.feasibilityMode());
        assertEquals(SolverOptions.SolverProfile.BALANCED, balanced.solverProfile());
        assertEquals(600, balanced.seconds());
        assertEquals(SolverOptions.FeasibilityMode.FORCE_OPTIMIZE, demanding.feasibilityMode());
        assertEquals(SolverOptions.SolverProfile.OPTIMAL_QUALITY, demanding.solverProfile());
        assertEquals(1200, demanding.seconds());
        assertEquals(SolverOptions.FeasibilityMode.FORCE_OPTIMIZE, strict.feasibilityMode());
        assertEquals(SolverOptions.SolverProfile.OPTIMAL_QUALITY, strict.solverProfile());
        assertEquals(1800, strict.seconds());
        assertEquals(0.0, demanding.gap());
        assertEquals(0.0, strict.gap());
    }

    @Test
    void perRunTimeOverrideIsClampedToSupportedBounds() {
        TimeTablePlanGenerationRequestDto input =
                new TimeTablePlanGenerationRequestDto("year", null, "client-ref");

        input.setMaxTimeSeconds(7);
        assertEquals(PlanGenerationPolicy.MIN_TIME_LIMIT_SECONDS,
                PlanGenerationPolicy.timeLimitSeconds(input, 600));
        input.setMaxTimeSeconds(4200);
        assertEquals(PlanGenerationPolicy.MAX_TIME_LIMIT_SECONDS,
                PlanGenerationPolicy.timeLimitSeconds(input, 600));
    }
}
