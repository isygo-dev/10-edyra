package eu.isygoit.enums;

/**
 * Message type enumeration.
 */
public interface IEnumMessageType {

    int STR_ENUM_SIZE = 12; // "ANNOUNCEMENT" length

    enum Types implements IEnum {
        INFO("INFO"),
        ALERT("ALERT"),
        ANNOUNCEMENT("ANNOUNCEMENT");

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