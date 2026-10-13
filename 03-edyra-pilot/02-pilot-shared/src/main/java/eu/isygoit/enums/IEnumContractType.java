package eu.isygoit.enums;

/**
 * Employment contract type enumeration.
 * <p>
 * Legal / statutory nature of the working relationship between the staff
 * member and the institution. Covers the categories found in public and
 * private education as well as in training and research organisations.
 */
public interface IEnumContractType {

    /**
     * Maximum length of the enum name stored in the database.
     * Longest value: {@code CIVIL_SERVANT} (13 chars).
     */
    int STR_ENUM_SIZE = 16;

    /**
     * The enum Types.
     */
    enum Types implements IEnum {

        /* ── Open-ended contracts ───────────────────────────────────── */

        /**
         * Open-ended contract in the private sector.
         */
        PERMANENT("PERMANENT"),

        /**
         * Public-sector tenured position (fonctionnaire).
         */
        CIVIL_SERVANT("CIVIL_SERVANT"),

        /* ── Time-bound contracts ───────────────────────────────────── */

        /**
         * Fixed-term contract (CDD) with a defined end date.
         */
        FIXED_TERM("FIXED_TERM"),

        /**
         * Interim / replacement contract to cover a temporary absence.
         */
        TEMPORARY("TEMPORARY"),

        /**
         * Contractual public-sector agent (non-tenured).
         */
        CONTRACTUAL("CONTRACTUAL"),

        /* ── Reduced / flexible arrangements ────────────────────────── */

        /**
         * Part-time contract with reduced weekly hours.
         */
        PART_TIME("PART_TIME"),

        /**
         * Paid per delivered hour (vacataire, lecturer).
         */
        HOURLY("HOURLY"),

        /**
         * External consultant engaged for a specific mission.
         */
        CONSULTANT("CONSULTANT"),

        /**
         * Independent professional paid per engagement.
         */
        FREELANCE("FREELANCE"),

        /* ── Early-career / unpaid ──────────────────────────────────── */

        /**
         * Trainee / intern on a fixed pedagogical program.
         */
        INTERN("INTERN"),

        /**
         * Apprentice under a dual training agreement.
         */
        APPRENTICE("APPRENTICE"),

        /**
         * Unpaid volunteer (associations, NGOs).
         */
        VOLUNTEER("VOLUNTEER"),

        /* ── Fallback ───────────────────────────────────────────────── */

        /**
         * Any other contract type not covered above.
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