package eu.isygoit.enums;

/**
 * Academic period type enumeration.
 */
public interface IEnumAcademicPeriodType {

    int STR_ENUM_SIZE = 9; // "TRIMESTER" length

    enum Types implements IEnum {
        TRIMESTER("TRIMESTER"),
        SEMESTER("SEMESTER"),
        TERM("TERM");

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