package eu.isygoit.enums;

/**
 * Ordered admission funnel stages used for analysis.
 */
public interface IEnumAdmissionStage {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {
        REQUEST("REQUEST"),
        VISIT("VISIT"),
        APPLICATION("APPLICATION"),
        OFFER("OFFER"),
        CONFIRMATION("CONFIRMATION"),
        PAYMENT("PAYMENT");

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