package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.request.SolverOptions;

public final class PlanGenerationPolicy {

    public static final int DEFAULT_LEVEL = 2;
    public static final int DEFAULT_TIME_LIMIT_SECONDS = 600;
    public static final int MIN_TIME_LIMIT_SECONDS = 10;
    public static final int MAX_TIME_LIMIT_SECONDS = 3600;
    public static final double ESSENTIAL_GAP_TOLERANCE = 0.01;

    private PlanGenerationPolicy() {
    }

    public static Profile profile(int level) {
        return switch (level) {
            case 1 -> new Profile(false, false, false, 300, 0.05,
                    SolverOptions.SolverProfile.FAST_FEASIBLE, SolverOptions.FeasibilityMode.FORCE_FEASIBLE);
            case 3 -> new Profile(true, true, false, 1200, 0.0,
                    SolverOptions.SolverProfile.OPTIMAL_QUALITY, SolverOptions.FeasibilityMode.FORCE_OPTIMIZE);
            case 4 -> new Profile(true, true, true, 1800, 0.0,
                    SolverOptions.SolverProfile.OPTIMAL_QUALITY, SolverOptions.FeasibilityMode.FORCE_OPTIMIZE);
            default -> new Profile(true, true, false, DEFAULT_TIME_LIMIT_SECONDS, ESSENTIAL_GAP_TOLERANCE,
                    SolverOptions.SolverProfile.BALANCED, SolverOptions.FeasibilityMode.FORCE_OPTIMIZE);
        };
    }

    public static int levelOf(TimeTableConfigurationDto configuration) {
        Integer level = configuration.getGenerationLevel();
        return level == null || level < 1 || level > 4 ? DEFAULT_LEVEL : level;
    }

    public static int timeLimitSeconds(TimeTablePlanGenerationRequestDto input) {
        return timeLimitSeconds(input, DEFAULT_TIME_LIMIT_SECONDS);
    }

    public static int timeLimitSeconds(TimeTablePlanGenerationRequestDto input, int levelDefault) {
        Integer asked = input == null ? null : input.getMaxTimeSeconds();
        return asked == null ? levelDefault : Math.max(MIN_TIME_LIMIT_SECONDS,
                Math.min(MAX_TIME_LIMIT_SECONDS, asked));
    }

    public static String profileName(int generationLevel) {
        return switch (generationLevel) {
            case 1 -> "flexible";
            case 3 -> "demanding";
            case 4 -> "strict";
            default -> "balanced";
        };
    }

    public record Profile(boolean comfort, boolean sameTeacher, boolean strict, int seconds, double gap,
                          SolverOptions.SolverProfile solverProfile,
                          SolverOptions.FeasibilityMode feasibilityMode) {
    }
}
