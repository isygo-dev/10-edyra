package eu.isygoit.enums;

public interface IEnumHealthEventCategory {

    int STR_ENUM_SIZE = 14;

    enum Types implements IEnum {
        FIRST_AID("FIRST_AID"),
        WELLNESS_CHECK("WELLNESS_CHECK"),
        ACCIDENT("ACCIDENT"),
        OTHER("OTHER");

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
