package eu.isygoit.enums;

public interface IEnumAuditResult {
    int STR_ENUM_SIZE = 7; // "SUCCESS"

    enum Types implements IEnum {
        SUCCESS("SUCCESS"),
        FAILURE("FAILURE");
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