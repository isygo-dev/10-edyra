package eu.isygoit.service.plan.request;

import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.request.SolverOptions;
import eu.isygoit.enums.PlanGenerationLevel;

/**
 * Turns the generation parameters chosen by the school (level, search time, unlimited time) into solver settings.
 * The meaning of each level lives in {@link PlanGenerationLevel}, which the screen also reads.
 */
public final class PlanGenerationPolicy {

    public static final int DEFAULT_LEVEL = PlanGenerationLevel.DEFAULT_LEVEL;
    public static final int DEFAULT_TIME_LIMIT_SECONDS = PlanGenerationLevel.RECOMMENDED.defaultSeconds();
    public static final int MIN_TIME_LIMIT_SECONDS = 10;
    /**
     * Upper bound of a search time typed by the school; "unlimited" goes up to the limit of the Plan service instead.
     */
    public static final int MAX_TIME_LIMIT_SECONDS = 3600;
    public static final double ESSENTIAL_GAP_TOLERANCE = 0.01;

    private PlanGenerationPolicy() {
    }

    public static Profile profile(int level) {
        PlanGenerationLevel described = PlanGenerationLevel.of(level);
        boolean strict = described.teacherStability() == PlanGenerationLevel.TeacherStability.MANDATORY;
        boolean sameTeacher = described.teacherStability() != PlanGenerationLevel.TeacherStability.FREE;
        return switch (described.searchGoal()) {
            case FIRST_VALID -> new Profile(described.comfort(), sameTeacher, strict, described.defaultSeconds(),
                    described.gapTolerance(), SolverOptions.SolverProfile.FAST_FEASIBLE,
                    SolverOptions.FeasibilityMode.FORCE_FEASIBLE);
            case VERY_GOOD -> new Profile(described.comfort(), sameTeacher, strict, described.defaultSeconds(),
                    described.gapTolerance(), SolverOptions.SolverProfile.BALANCED,
                    SolverOptions.FeasibilityMode.FORCE_OPTIMIZE);
            case BEST_PROVEN -> new Profile(described.comfort(), sameTeacher, strict, described.defaultSeconds(),
                    described.gapTolerance(), SolverOptions.SolverProfile.OPTIMAL_QUALITY,
                    SolverOptions.FeasibilityMode.FORCE_OPTIMIZE);
        };
    }

    public static int levelOf(TimeTableConfigurationDto configuration) {
        return PlanGenerationLevel.of(configuration.getGenerationLevel()).level();
    }

    public static int timeLimitSeconds(TimeTablePlanGenerationRequestDto input) {
        return timeLimitSeconds(input, DEFAULT_TIME_LIMIT_SECONDS);
    }

    public static int timeLimitSeconds(TimeTablePlanGenerationRequestDto input, int levelDefault) {
        Integer asked = input == null ? null : input.getMaxTimeSeconds();
        if (asked == null) {
            return levelDefault;
        }
        // unlimited time: the caller already replaced the value with the limit of the Plan service
        int upper = input.isUnlimited() ? Integer.MAX_VALUE : MAX_TIME_LIMIT_SECONDS;
        return Math.max(MIN_TIME_LIMIT_SECONDS, Math.min(upper, asked));
    }

    /**
     * Time of the simplified retry: twice the primary search, within the largest of the usual cap and the primary.
     */
    public static int retrySeconds(int primarySeconds) {
        return (int) Math.min(Math.max(MAX_TIME_LIMIT_SECONDS, primarySeconds), 2L * primarySeconds);
    }

    public static String profileName(int generationLevel) {
        return PlanGenerationLevel.of(generationLevel).profileName();
    }

    public record Profile(boolean comfort, boolean sameTeacher, boolean strict, int seconds, double gap,
                          SolverOptions.SolverProfile solverProfile,
                          SolverOptions.FeasibilityMode feasibilityMode) {
    }
}
