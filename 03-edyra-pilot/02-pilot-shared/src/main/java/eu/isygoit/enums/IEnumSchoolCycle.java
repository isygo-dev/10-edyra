package eu.isygoit.enums;

/**
 * School cycle enumeration (e.g., Collège, Lycée).
 */
public interface IEnumSchoolCycle {

    int STR_ENUM_SIZE = 7; // "COLLEGE" length (without accent)

    enum Types implements IEnum {
        MIDDLE("MIDDLE"),
        HIGH("HIGH"),
        ELEMENTARY("ELEMENTARY");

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