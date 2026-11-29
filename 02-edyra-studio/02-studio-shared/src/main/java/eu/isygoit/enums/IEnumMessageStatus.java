package eu.isygoit.enums;

/**
 * Message status enumeration.
 */
public interface IEnumMessageStatus {

    int STR_ENUM_SIZE = 8; // "ARCHIVED" length

    enum Types implements IEnum {
        DRAFT("DRAFT"),
        READY("READY"),
        SENT("SENT"),
        ARCHIVED("ARCHIVED");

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