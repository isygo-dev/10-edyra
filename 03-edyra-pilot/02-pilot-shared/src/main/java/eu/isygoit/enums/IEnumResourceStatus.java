package eu.isygoit.enums;

/**
 * Resource status enumeration.
 */
public interface IEnumResourceStatus {

    int STR_ENUM_SIZE = 10; // "MAINTENANCE" length

    enum Types implements IEnum {
        AVAILABLE("AVAILABLE"),
        ASSIGNED("ASSIGNED"),
        MAINTENANCE("MAINTENANCE"),
        RETIRED("RETIRED");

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