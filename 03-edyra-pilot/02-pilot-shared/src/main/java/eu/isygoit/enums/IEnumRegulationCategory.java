package eu.isygoit.enums;

/**
 * Regulation category enumeration.
 */
public interface IEnumRegulationCategory {

    int STR_ENUM_SIZE = 10; // "DISCIPLINE" length

    enum Types implements IEnum {
        GRADING("GRADING"),
        ATTENDANCE("ATTENDANCE"),
        DISCIPLINE("DISCIPLINE");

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