package eu.isygoit.enums;

/**
 * Calendar event category enumeration.
 */
public interface IEnumEventCategory {

    int STR_ENUM_SIZE = 14; // "PARENT_MEETING" length

    enum Types implements IEnum {
        MEETING("MEETING"),
        EXAM("EXAM"),
        PROJECT("PROJECT"),
        SCHOOL_EVENT("SCHOOL_EVENT"),
        PARENT_MEETING("PARENT_MEETING"),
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