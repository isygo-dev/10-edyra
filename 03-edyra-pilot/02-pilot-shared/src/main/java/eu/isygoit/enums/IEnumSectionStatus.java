package eu.isygoit.enums;

/**
 * School class status enumeration.
 */
public interface IEnumSectionStatus {

    int STR_ENUM_SIZE = 8; // "GRADUATED" length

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