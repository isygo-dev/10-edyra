package eu.isygoit.enums;

/**
 * Student status enumeration.
 */
public interface IEnumStudentStatus {

    int STR_ENUM_SIZE = 11; // "TRANSFERRED" length

    enum Types implements IEnum {
        ACTIVE("ACTIVE"),
        GRADUATED("GRADUATED"),
        TRANSFERRED("TRANSFERRED");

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