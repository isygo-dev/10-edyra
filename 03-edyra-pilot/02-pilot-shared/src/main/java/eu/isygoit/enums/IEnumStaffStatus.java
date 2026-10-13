package eu.isygoit.enums;

/**
 * Staff employment status enumeration.
 * <p>
 * Current HR lifecycle state of a staff member. Drives payroll, access rights,
 * substitution planning and reporting.
 */
public interface IEnumStaffStatus {

    /**
     * Maximum length of the enum name stored in the database.
     * Longest value: {@code PATERNITY_LEAVE} (15 chars).
     */
    int STR_ENUM_SIZE = 16;

    /**
     * The enum Types.
     */
    enum Types implements IEnum {

        /* ── Active lifecycle ───────────────────────────────────────── */

        /**
         * Actively working, full rights and pay.
         */
        ACTIVE("ACTIVE"),

        /**
         * Newly hired, still inside the probation / trial window.
         */
        PROBATION("PROBATION"),

        /* ── Approved temporary absences ────────────────────────────── */

        /**
         * Paid annual leave.
         */
        ON_LEAVE("ON_LEAVE"),

        /**
         * Long-term leave without pay (sabbatical, personal project).
         */
        UNPAID_LEAVE("UNPAID_LEAVE"),

        /**
         * Sick leave, short or long term.
         */
        SICK_LEAVE("SICK_LEAVE"),

        /**
         * Statutory maternity leave.
         */
        MATERNITY_LEAVE("MATERNITY_LEAVE"),

        /**
         * Statutory paternity leave.
         */
        PATERNITY_LEAVE("PATERNITY_LEAVE"),

        /**
         * Leave for professional development / further training.
         */
        TRAINING("TRAINING"),

        /* ── Restricted / suspended ─────────────────────────────────── */

        /**
         * Disciplinary suspension pending investigation.
         */
        SUSPENDED("SUSPENDED"),

        /* ── End of cycle ───────────────────────────────────────────── */

        /**
         * Contract ended by the employee (resignation).
         */
        RESIGNED("RESIGNED"),

        /**
         * Contract ended by the institution (dismissal / layoff).
         */
        TERMINATED("TERMINATED"),

        /**
         * Reached retirement age or opted for early retirement.
         */
        RETIRED("RETIRED"),

        /* ── Other ──────────────────────────────────────────────────── */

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