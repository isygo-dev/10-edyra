package eu.isygoit.enums;

public interface IEnumHealthEventStatus {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {
        OPEN("OPEN"),
        FOLLOW_UP_REQUIRED("FOLLOW_UP_REQUIRED"),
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
