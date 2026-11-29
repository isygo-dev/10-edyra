package eu.isygoit.enums;

public interface IEnumProspectConsentType {

    enum Types implements IEnum {

        DATA_PROCESSING("Data processing"),
        MARKETING_EMAIL("Marketing — email"),
        MARKETING_SMS("Marketing — SMS"),
        MARKETING_PHONE("Marketing — phone"),
        PHOTO("Photo");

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