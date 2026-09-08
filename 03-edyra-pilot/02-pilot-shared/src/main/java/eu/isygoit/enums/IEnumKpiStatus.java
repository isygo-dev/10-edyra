package eu.isygoit.enums;

/**
 * KPI status enumeration.
 */
public interface IEnumKpiStatus {

    int STR_ENUM_SIZE = 8; // "CRITICAL" length

    enum Types implements IEnum {
        OK("OK"),
        WARNING("WARNING"),
        CRITICAL("CRITICAL");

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