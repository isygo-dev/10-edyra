package eu.isygoit.enums;

public interface IEnumTimetableReplacementStatus {

    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {
        PENDING_APPROVAL("PENDING_APPROVAL"),
        APPROVED("APPROVED"),
        REJECTED("REJECTED");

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
