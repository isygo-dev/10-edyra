package eu.isygoit.enums;

public interface IEnumCanteenBillingEntryType {

    int STR_ENUM_SIZE = 8;

    enum Types implements IEnum {
        CHARGE("CHARGE"),
        PAYMENT("PAYMENT"),
        REFUND("REFUND");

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
