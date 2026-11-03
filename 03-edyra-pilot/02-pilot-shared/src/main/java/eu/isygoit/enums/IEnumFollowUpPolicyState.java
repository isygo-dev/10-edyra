package eu.isygoit.enums;

public interface IEnumFollowUpPolicyState {

    enum Types implements IEnum {
        DRAFT("DRAFT"),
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
