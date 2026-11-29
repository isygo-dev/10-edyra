package eu.isygoit.enums;

/**
 * Parental situation enumeration.
 * <p>
 * Describes the family situation of the student with respect to the two
 * reference parents (father / mother). Used for billing, legal contacts,
 * and reporting.
 */
public interface IEnumParentSituation {

    /**
     * Maximum length of the enum name stored in the database.
     * Longest value: {@code SEPARATED} (9 chars).
     */
    int STR_ENUM_SIZE = 16;

    /**
     * The enum Types.
     */
    enum Types implements IEnum {

        /**
         * Parents married and living together.
         */
        MARRIED("MARRIED"),

        /**
         * Parents married but living apart (legal separation).
         */
        SEPARATED("SEPARATED"),

        /**
         * Parents legally divorced.
         */
        DIVORCED("DIVORCED"),

        /**
         * One parent deceased.
         */
        WIDOWED("WIDOWED"),

        /**
         * Never married / single parent.
         */
        SINGLE("SINGLE"),

        /**
         * Legal guardianship assigned to a third party.
         */
        GUARDIANSHIP("GUARDIANSHIP"),

        /**
         * Any other situation not covered above.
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