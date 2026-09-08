package eu.isygoit.enums;

public interface IEnumQuestionType {
    int STR_ENUM_SIZE = 6; // "CHOICE"

    enum Types implements IEnum {
        RATING("RATING"),
        TEXT("TEXT"),
        CHOICE("CHOICE");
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