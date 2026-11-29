package eu.isygoit.enums;

public interface IEnumIncidentStatus {
    int STR_ENUM_SIZE = 13; // "INVESTIGATING"

    enum Types implements IEnum {
        REPORTED("REPORTED"),
        INVESTIGATING("INVESTIGATING"),
        RESOLVED("RESOLVED"),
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