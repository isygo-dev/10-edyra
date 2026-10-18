package eu.isygoit.enums;

/**
 * Budget line item type enumeration.
 */
public interface IEnumLineType {

    int STR_ENUM_SIZE = 7; // "EXPENSE" length

    enum Types implements IEnum {
        EXPENSE("EXPENSE"),
        REVENUE("REVENUE");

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