package eu.isygoit.enums;

/**
 * Regulation category enumeration.
 * <p>
 * Groups regulations by business domain. Used as part of the unique key
 * ({@code TENANT + CATEGORY + KEY + SCOPE + EFFECTIVE_FROM}) and for
 * filtering / grouping in the admin UI.
 */
public interface IEnumRegulationCategory {

    /**
     * Longest label = "COMMUNICATION" (13 chars).
     */
    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {

        // ─── Academic ───────────────────────────────────────────────
        GRADING("GRADING"),
        ATTENDANCE("ATTENDANCE"),
        ENROLLMENT("ENROLLMENT"),
        CURRICULUM("CURRICULUM"),
        ASSESSMENT("ASSESSMENT"),

        // ─── Behaviour & discipline ─────────────────────────────────
        DISCIPLINE("DISCIPLINE"),

        // ─── Human resources ────────────────────────────────────────
        STAFFING("STAFFING"),
        WORKLOAD("WORKLOAD"),

        // ─── Finance & resources ────────────────────────────────────
        BUDGET("BUDGET"),
        RESOURCES("RESOURCES"),

        // ─── Communication ──────────────────────────────────────────
        COMMUNICATION("COMMUNICATION"),

        // ─── Governance & compliance ────────────────────────────────
        COMPLIANCE("COMPLIANCE"),
        SECURITY("SECURITY"),

        // ─── Scheduling ─────────────────────────────────────────────
        TIMETABLE("TIMETABLE"),

        // ─── Generic / fallback ─────────────────────────────────────
        GENERAL("GENERAL");

        private final String meaning;

        Types(String meaning) {
            this.meaning = meaning;
        }

        @Override
        public String meaning() {
            return meaning;
        }
    }
}