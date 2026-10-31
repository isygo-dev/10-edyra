package eu.isygoit.enums;

public interface IEnumRegulationValueType {

    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {
        STRING("STRING"),
        INTEGER("INTEGER"),
        LONG("LONG"),
        DECIMAL("DECIMAL"),
        BOOLEAN("BOOLEAN"),
        DATE("DATE"),
        DURATION("DURATION"),
        JSON("JSON"),
        ENUM("ENUM");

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