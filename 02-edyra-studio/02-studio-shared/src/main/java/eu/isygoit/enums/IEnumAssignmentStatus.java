package eu.isygoit.enums;

/**
 * Teacher-activity enumeration owned by STUDIO.
 */
public interface IEnumAssignmentStatus {

    /**
     * Maximum length of the enum name stored in the database.
     */
    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {

        DRAFT("DRAFT"),
        PUBLISHED("PUBLISHED"),
        CLOSED("CLOSED"),
        CANCELLED("CANCELLED");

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
