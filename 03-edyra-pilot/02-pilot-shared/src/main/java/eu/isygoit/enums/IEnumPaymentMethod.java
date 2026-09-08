package eu.isygoit.enums;

/**
 * Payment method enumeration.
 */
public interface IEnumPaymentMethod {

    int STR_ENUM_SIZE = 8; // "TRANSFER" length

    enum Types implements IEnum {
        CASH("CASH"),
        CHECK("CHECK"),
        TRANSFER("TRANSFER"),
        CARD("CARD");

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