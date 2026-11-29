package eu.isygoit.enums;

/**
 * Selection of one or both reference parents in a {@code StudentParentLink}.
 * <p>
 * Used to collapse a pair of boolean flags (fatherX / motherX) into a single
 * field that expresses exactly which of the two reference parents is
 * concerned. Handles the four meaningful cases: none, father only,
 * mother only, or both.
 */
public interface IEnumParentSelection {

    /**
     * Maximum length of the enum name stored in the database.
     * Longest value: {@code MOTHER} (6 chars).
     */
    int STR_ENUM_SIZE = 8;

    /**
     * The enum Types.
     */
    enum Types implements IEnum {

        /**
         * Neither parent selected.
         */
        NONE("NONE"),

        /**
         * Only the father selected.
         */
        FATHER("FATHER"),

        /**
         * Only the mother selected.
         */
        MOTHER("MOTHER"),

        /**
         * Both parents selected.
         */
        BOTH("BOTH");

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