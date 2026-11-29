package eu.isygoit.enums;

/**
 * Report type enumeration.
 */
public interface IEnumReportType {

    int STR_ENUM_SIZE = 10; // "PERFORMANCE" length

    enum Types implements IEnum {
        ACADEMIC("ACADEMIC"),
        FINANCE("FINANCE"),
        COMPLIANCE("COMPLIANCE"),
        ATTENDANCE("ATTENDANCE"),
        PERFORMANCE("PERFORMANCE"),
        CUSTOM("CUSTOM");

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