package eu.isygoit.enums;

public interface IEnumAllocationType {
    int STR_ENUM_SIZE = 7; // "STUDENT"

    enum Types implements IEnum {
        STUDENT("STUDENT"),
        CLASS("CLASS");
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