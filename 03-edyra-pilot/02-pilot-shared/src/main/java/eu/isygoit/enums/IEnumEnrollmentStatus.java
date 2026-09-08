package eu.isygoit.enums;

/**
 * Enrollment status enumeration with full lifecycle transitions.
 */
public interface IEnumEnrollmentStatus {

    int STR_ENUM_SIZE = 15; // "PARTIALLY_PAID" length

    enum Types implements IEnum {
        PROMISE("PROMISE"),
        PRE_ENROLLED("PRE_ENROLLED"),
        CONFIRMED("CONFIRMED"),
        PARTIALLY_PAID("PARTIALLY_PAID"),
        PAID("PAID"),
        WAITING_LIST("WAITING_LIST"),
        REJECTED("REJECTED"),
        CANCELLED("CANCELLED"),
        COMPLETED("COMPLETED");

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