package eu.isygoit.enums;

public interface IEnumAcademicPeriodStatus {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {
        CLOSED("CLOSED"),
        OPEN("OPEN"),
        PLANNED("PLANNED");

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
