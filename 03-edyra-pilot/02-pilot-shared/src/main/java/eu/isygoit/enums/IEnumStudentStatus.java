package eu.isygoit.enums;

/**
 * Student lifecycle status enumeration.
 * <p>
 * Current academic lifecycle state of a student. Drives enrollment reports,
 * attendance rules, grade promotion, and billing.
 */
public interface IEnumStudentStatus {

    /**
     * Maximum length of the enum name stored in the database.
     * Longest value: {@code PRE_ENROLLED} (12 chars).
     */
    int STR_ENUM_SIZE = 16;

    /**
     * The enum Types.
     */
    enum Types implements IEnum {

        /* ── Pre-academic ───────────────────────────────────────────── */

        /**
         * Application received, admission decision pending.
         */
        APPLICANT("APPLICANT"),

        /**
         * Admitted but not yet enrolled in any class.
         */
        PRE_ENROLLED("PRE_ENROLLED"),

        /* ── Active lifecycle ───────────────────────────────────────── */

        /**
         * Currently enrolled and actively attending.
         */
        ACTIVE("ACTIVE"),

        /**
         * Enrolled but placed on academic probation.
         */
        PROBATIONARY("PROBATIONARY"),

        /* ── Temporary absences ─────────────────────────────────────── */

        /**
         * Approved temporary leave (medical, family, personal).
         */
        ON_LEAVE("ON_LEAVE"),

        /**
         * Long-term medical leave with school support.
         */
        MEDICAL_LEAVE("MEDICAL_LEAVE"),

        /**
         * Leave of absence for an exchange program abroad.
         */
        EXCHANGE("EXCHANGE"),

        /* ── Restricted ─────────────────────────────────────────────── */

        /**
         * Disciplinary suspension for a fixed duration.
         */
        SUSPENDED("SUSPENDED"),

        /* ── End of cycle ───────────────────────────────────────────── */

        /**
         * Completed the programme and obtained the diploma.
         */
        GRADUATED("GRADUATED"),

        /**
         * Moved to another institution during the year.
         */
        TRANSFERRED("TRANSFERRED"),

        /**
         * Left the institution before completing the programme.
         */
        WITHDRAWN("WITHDRAWN"),

        /**
         * Left the institution without graduating (dropout).
         */
        DROPPED_OUT("DROPPED_OUT"),

        /**
         * Permanently expelled for disciplinary reasons.
         */
        EXPELLED("EXPELLED"),

        /* ── Fallback ───────────────────────────────────────────────── */

        /**
         * Any other status not covered above.
         */
        OTHER("OTHER");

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