package eu.isygoit.enums;

/**
 * KPI category enumeration.
 */
public interface IEnumKpiCategory {

    int STR_ENUM_SIZE = 12; // "SATISFACTION" length

    enum Types implements IEnum {
        ACADEMIC("ACADEMIC"),
        ATTENDANCE("ATTENDANCE"),
        SATISFACTION("SATISFACTION"),
        FINANCIAL("FINANCIAL");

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