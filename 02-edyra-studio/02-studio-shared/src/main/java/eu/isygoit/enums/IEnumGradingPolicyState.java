package eu.isygoit.enums;

public interface IEnumGradingPolicyState {

    enum Types implements IEnum {
        DRAFT,
        PENDING_APPROVAL,
        APPROVED,
        REJECTED;

        @Override
        public String meaning() {
            return name();
        }
    }
}
