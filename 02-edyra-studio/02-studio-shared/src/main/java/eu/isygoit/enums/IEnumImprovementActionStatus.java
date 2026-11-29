package eu.isygoit.enums;

public interface IEnumImprovementActionStatus {

    enum Types implements IEnum {
        ASSIGNED,
        OPEN,
        IN_PROGRESS,
        COMPLETED;

        @Override
        public String meaning() {
            return name();
        }
    }
}
