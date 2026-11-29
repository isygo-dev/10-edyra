package eu.isygoit.enums;

public interface IEnumIncidentSeverity {
    int STR_ENUM_SIZE = 8; // "CRITICAL"

    enum Types implements IEnum {
        LOW("LOW"),
        MEDIUM("MEDIUM"),
        HIGH("HIGH"),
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