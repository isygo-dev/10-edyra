package eu.isygoit.enums;

public interface IEnumCanteenReservationStatus {

    int STR_ENUM_SIZE = 12;

    enum Types implements IEnum {
        RESERVED("RESERVED"),
        SERVED("SERVED"),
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
