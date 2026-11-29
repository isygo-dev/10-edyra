package eu.isygoit.enums;

public interface IEnumProspectActivityType {

    enum Types implements IEnum {

        NOTE("Note"),
        CALL("Call"),
        EMAIL("Email"),
        SMS("SMS"),
        MEETING("Meeting"),
        CAMPUS_VISIT("Campus visit"),
        DOCUMENT_SENT("Document sent");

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