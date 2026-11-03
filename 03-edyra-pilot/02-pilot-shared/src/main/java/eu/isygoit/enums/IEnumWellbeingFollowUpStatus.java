package eu.isygoit.enums;

public interface IEnumWellbeingFollowUpStatus {

    enum Types implements IEnum {
        OPEN("OPEN"),
        IN_PROGRESS("IN_PROGRESS"),
        RESOLVED("RESOLVED");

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
