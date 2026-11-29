package eu.isygoit.enums;

public interface IEnumKpiFrequency {
    int STR_ENUM_SIZE = 9; // "QUARTERLY"

    enum Types implements IEnum {
        DAILY("DAILY"),
        WEEKLY("WEEKLY"),
        MONTHLY("MONTHLY"),
        QUARTERLY("QUARTERLY"),
        YEARLY("YEARLY");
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