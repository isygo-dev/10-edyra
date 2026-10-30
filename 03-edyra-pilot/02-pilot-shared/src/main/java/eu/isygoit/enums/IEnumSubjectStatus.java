package eu.isygoit.enums;

/**
 * Subject status enumeration.
 */
public interface IEnumSubjectStatus {

    int STR_ENUM_SIZE = 8; // "ARCHIVED" length

    enum Types implements IEnum {
        ACTIVE("ACTIVE"),
        ARCHIVED("ARCHIVED"),
        INACTIVE("INACTIVE");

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