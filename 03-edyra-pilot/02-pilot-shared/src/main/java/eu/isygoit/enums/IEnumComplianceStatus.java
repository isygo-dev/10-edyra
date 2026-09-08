package eu.isygoit.enums;

public interface IEnumComplianceStatus {
    int STR_ENUM_SIZE = 14; // "NON_COMPLIANT"

    enum Types implements IEnum {
        COMPLIANT("COMPLIANT"),
        NON_COMPLIANT("NON_COMPLIANT"),
        IN_PROGRESS("IN_PROGRESS"),
        NOT_APPLICABLE("NOT_APPLICABLE");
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