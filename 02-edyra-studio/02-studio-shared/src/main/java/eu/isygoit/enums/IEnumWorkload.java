package eu.isygoit.enums;

/**
 * Workload category enumeration.
 * <p>
 * Contractual workload expressed as a category. The precise ratio (FTE)
 * remains available in {@code Staff.fte} for budgeting and forecasting.
 * <p>
 * Used across all staff categories — teaching, administrative, technical, etc.
 */
public interface IEnumWorkload {

    /**
     * Maximum length of the enum name stored in the database.
     * Longest value: {@code THREE_QUARTER} (13 chars).
     */
    int STR_ENUM_SIZE = 16;

    /**
     * The enum Types.
     */
    enum Types implements IEnum {

        /**
         * Full-time workload (FTE ≈ 1.0).
         */
        FULL_TIME("FULL_TIME"),

        /**
         * Three-quarter time (FTE ≈ 0.75).
         */
        THREE_QUARTER("THREE_QUARTER"),

        /**
         * Half-time (FTE ≈ 0.5).
         */
        HALF_TIME("HALF_TIME"),

        /**
         * Quarter-time (FTE ≈ 0.25).
         */
        QUARTER_TIME("QUARTER_TIME"),

        /**
         * Paid per delivered hour (vacataire, examiner).
         */
        HOURLY("HOURLY"),

        /**
         * Occasional / sporadic engagement, well below quarter-time.
         */
        MINIMAL("MINIMAL"),

        /**
         * Any other workload arrangement not covered above.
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