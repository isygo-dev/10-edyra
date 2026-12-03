package eu.isygoit.enums;

/**
 * The four generation levels offered to the school, described by what they mean for the school (not by solver
 * jargon). It is the single source of truth: the server builds the Plan request from it and the screen shows the very
 * same values before sending ("what will be sent"), so what is announced is what is submitted.
 */
public enum PlanGenerationLevel {
    /**
     * Mandatory rules only; the first valid timetable is kept.
     */
    QUICK(1, "flexible", 300, 0.05, false, TeacherStability.FREE, SearchGoal.FIRST_VALID),
    /**
     * Mandatory rules + comfort; a very good timetable (within 1% of the best that can be proven).
     */
    RECOMMENDED(2, "balanced", 600, 0.01, true, TeacherStability.PREFERRED, SearchGoal.VERY_GOOD),
    /**
     * Same rules, longer search that tries to prove the best timetable.
     */
    BEST(3, "demanding", 1200, 0.0, true, TeacherStability.PREFERRED, SearchGoal.BEST_PROVEN),
    /**
     * One teacher per class and subject is mandatory.
     */
    STRICT(4, "strict", 1800, 0.0, true, TeacherStability.MANDATORY, SearchGoal.BEST_PROVEN);

    public static final int DEFAULT_LEVEL = 2;

    private final int level;
    private final String profileName;
    private final int defaultSeconds;
    private final double gapTolerance;
    private final boolean comfort;
    private final TeacherStability teacherStability;
    private final SearchGoal searchGoal;

    PlanGenerationLevel(int level, String profileName, int defaultSeconds, double gapTolerance, boolean comfort,
                        TeacherStability teacherStability, SearchGoal searchGoal) {
        this.level = level;
        this.profileName = profileName;
        this.defaultSeconds = defaultSeconds;
        this.gapTolerance = gapTolerance;
        this.comfort = comfort;
        this.teacherStability = teacherStability;
        this.searchGoal = searchGoal;
    }

    /**
     * The level of a stored/entered value 1 to 4; the recommended one when it is missing or out of range.
     */
    public static PlanGenerationLevel of(Integer level) {
        for (PlanGenerationLevel candidate : values()) {
            if (level != null && candidate.level == level) {
                return candidate;
            }
        }
        return RECOMMENDED;
    }

    /**
     * The level of a run profile name ("flexible", "balanced", "demanding", "strict"); the recommended one otherwise.
     */
    public static PlanGenerationLevel ofProfileName(String profileName) {
        for (PlanGenerationLevel candidate : values()) {
            if (candidate.profileName.equalsIgnoreCase(profileName)) {
                return candidate;
            }
        }
        return RECOMMENDED;
    }

    public int level() {
        return level;
    }

    public String profileName() {
        return profileName;
    }

    /**
     * Search time used when the school gives none, in seconds.
     */
    public int defaultSeconds() {
        return defaultSeconds;
    }

    /**
     * Accepted distance to the best possible timetable (0.01 = 1%).
     */
    public double gapTolerance() {
        return gapTolerance;
    }

    /**
     * Whether comfort preferences (early lessons, compact days...) are taken into account.
     */
    public boolean comfort() {
        return comfort;
    }

    public TeacherStability teacherStability() {
        return teacherStability;
    }

    public SearchGoal searchGoal() {
        return searchGoal;
    }

    public enum TeacherStability {
        /**
         * Any teacher able to teach the subject may take any lesson.
         */
        FREE,
        /**
         * One teacher per class and subject whenever possible (a hint, relaxed when it blocks a timetable).
         */
        PREFERRED,
        /**
         * One teacher per class and subject is a hard rule.
         */
        MANDATORY
    }

    public enum SearchGoal {
        /**
         * Stop at the first valid timetable.
         */
        FIRST_VALID,
        /**
         * Improve until the timetable is within the accepted gap of the best possible one.
         */
        VERY_GOOD,
        /**
         * Keep improving until the best timetable is proven or the time is over.
         */
        BEST_PROVEN
    }
}
