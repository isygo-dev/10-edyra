package eu.isygoit.enums;

/**
 * Student category enumeration.
 * <p>
 * Broad classification of a student within the institution, used for
 * fee policies, housing, transport, and reporting. The precise category
 * may also be carried as a free-text value in {@code Student.studentCategory}.
 */
public interface IEnumStudentCategory {

    /**
     * Maximum length of the enum name stored in the database.
     * Longest value: {@code INTERNATIONAL} (13 chars).
     */
    int STR_ENUM_SIZE = 16;

    /**
     * The enum Types.
     */
    enum Types implements IEnum {

        /**
         * Enrolled through the standard admission process.
         */
        REGULAR("REGULAR"),

        /**
         * Incoming transfer from another institution.
         */
        TRANSFER("TRANSFER"),

        /**
         * Short-stay exchange programme participant.
         */
        EXCHANGE("EXCHANGE"),

        /**
         * Student coming from another country (visa, language support).
         */
        INTERNATIONAL("INTERNATIONAL"),

        /**
         * Non-degree auditor attending courses without assessment.
         */
        AUDIT("AUDIT"),

        /**
         * Boarding student housed on campus.
         */
        BOARDER("BOARDER"),

        /**
         * Day student living off campus.
         */
        DAY("DAY"),

        /**
         * Student supported by a specific remedial / SEN programme.
         */
        SPECIAL_NEEDS("SPECIAL_NEEDS"),

        /**
         * Adult learner in continuing education.
         */
        LIFELONG("LIFELONG"),

        /* ── Fallback ───────────────────────────────────────────────── */

        /**
         * Any other category not covered above.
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