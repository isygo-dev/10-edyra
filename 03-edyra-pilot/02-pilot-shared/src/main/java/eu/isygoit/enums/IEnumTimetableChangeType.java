package eu.isygoit.enums;

public interface IEnumTimetableChangeType {

    int STR_ENUM_SIZE = 24;

    enum Types implements IEnum {
        PUBLISHED("PUBLISHED"),
        CLOSED("CLOSED"),
        REPLACEMENT_APPROVED("REPLACEMENT_APPROVED");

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
