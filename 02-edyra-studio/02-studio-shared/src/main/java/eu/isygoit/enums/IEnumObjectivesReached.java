package eu.isygoit.enums;

/**
 * Teacher-activity enumeration owned by STUDIO.
 */
public interface IEnumObjectivesReached {

    /**
     * Maximum length of the enum name stored in the database.
     */
    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {

        YES("YES"),
        PARTLY("PARTLY"),
        NO("NO");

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
