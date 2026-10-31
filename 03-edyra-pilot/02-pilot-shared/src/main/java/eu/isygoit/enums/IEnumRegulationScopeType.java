package eu.isygoit.enums;

public interface IEnumRegulationScopeType {

    int STR_ENUM_SIZE = 16;

    /**
     * Resolution order: from the most specific to the most generic.
     */
    enum Types implements IEnum {
        CLASS("CLASS"),
        LEVEL("LEVEL"),
        SCHOOL_YEAR("SCHOOL_YEAR"),
        INSTITUTION("INSTITUTION"),
        STUDENT("STUDENT"),
        TEACHER("TEACHER"),
        STAFF("STAFF"),
        TENANT("TENANT");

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