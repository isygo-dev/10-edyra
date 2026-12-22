package eu.isygoit.enums;

/**
 * Teacher-activity enumeration owned by STUDIO.
 */
public interface IEnumAssignmentType {

    /**
     * Maximum length of the enum name stored in the database.
     */
    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {

        EXERCISE("EXERCISE"),
        READING("READING"),
        PROJECT("PROJECT"),
        REVISION("REVISION"),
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
