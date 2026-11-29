package eu.isygoit.enums;

/**
 * School class status enumeration.
 */
public interface IEnumClassStatus {

    int STR_ENUM_SIZE = 8; // "GRADUATED" length

    enum Types implements IEnum {
        ACTIVE("ACTIVE"),
        ARCHIVED("ARCHIVED"),
        GRADUATED("GRADUATED");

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