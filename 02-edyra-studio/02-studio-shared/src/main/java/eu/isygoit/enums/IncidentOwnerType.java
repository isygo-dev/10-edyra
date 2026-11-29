package eu.isygoit.enums;

public interface IncidentOwnerType {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {
        STUDENT("STUDENT"),
        TEACHER("TEACHER"),
        STAFF("STAFF");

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