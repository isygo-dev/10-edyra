package eu.isygoit.enums;

public interface IEnumWellbeingFollowUpType {

    int STR_ENUM_SIZE = 20;

    enum Types implements IEnum {
        ABSENCE("ABSENCE"),
        LATE("LATE"),
        WELLBEING("WELLBEING");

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