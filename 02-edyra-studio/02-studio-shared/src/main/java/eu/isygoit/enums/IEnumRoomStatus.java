package eu.isygoit.enums;

/**
 * Room status enumeration.
 */
public interface IEnumRoomStatus {

    int STR_ENUM_SIZE = 18; // "UNDER_MAINTENANCE" length

    enum Types implements IEnum {
        AVAILABLE("AVAILABLE"),
        OCCUPIED("OCCUPIED"),
        UNDER_MAINTENANCE("UNDER_MAINTENANCE"),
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