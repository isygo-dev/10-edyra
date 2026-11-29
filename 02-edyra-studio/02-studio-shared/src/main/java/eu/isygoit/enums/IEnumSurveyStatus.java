package eu.isygoit.enums;

/**
 * Survey status enumeration.
 */
public interface IEnumSurveyStatus {

    int STR_ENUM_SIZE = 8; // "ARCHIVED" length (max)

    enum Types implements IEnum {
        DRAFT("DRAFT"),
        ACTIVE("ACTIVE"),
        CLOSED("CLOSED");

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