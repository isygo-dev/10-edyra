package eu.isygoit.enums;

public interface IEnumRiskAssessmentStatus {
    int STR_ENUM_SIZE = 10; // "IN_PROGRESS"

    enum Types implements IEnum {
        OPEN("OPEN"),
        IN_PROGRESS("IN_PROGRESS"),
        CLOSED("CLOSED");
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