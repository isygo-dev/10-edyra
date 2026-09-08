package eu.isygoit.enums;

/**
 * Staff employment status enumeration.
 */
public interface IEnumStaffStatus {

    int STR_ENUM_SIZE = 10; // "SUSPENDED" length

    enum Types implements IEnum {
        ACTIVE("ACTIVE"),
        ON_LEAVE("ON_LEAVE"),
        UNPAID_LEAVE("UNPAID_LEAVE"),
        SICK_LEAVE("SICK_LEAVE"),
        TRAINING("TRAINING"),
        SUSPENDED("SUSPENDED"),
        RESIGNED("RESIGNED"),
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