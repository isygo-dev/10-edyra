package eu.isygoit.enums;

public interface IEnumAdmissionContactPreference {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {
        EMAIL("EMAIL"),
        PHONE("PHONE"),
        NONE("NONE");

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