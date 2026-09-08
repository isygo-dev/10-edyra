package eu.isygoit.enums;

/**
 * Teacher status enumeration.
 */
public interface IEnumTeacherStatus {

    int STR_ENUM_SIZE = 8; // "RESIGNED" length

    enum Types implements IEnum {
        ACTIVE("ACTIVE"),
        ON_LEAVE("ON_LEAVE"),
        RESIGNED("RESIGNED");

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