package eu.isygoit.enums;

/**
 * Timetable status enumeration.
 */
public interface IEnumTimetableStatus {

    int STR_ENUM_SIZE = 8; // "ARCHIVED" length

    enum Types implements IEnum {
        DRAFT("DRAFT"),
        ACTIVE("ACTIVE"),
        CLOSED("CLOSED"),
        ARCHIVED("ARCHIVED");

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