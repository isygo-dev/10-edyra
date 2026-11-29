package eu.isygoit.enums;

/**
 * Assignment status enumeration.
 */
public interface IEnumAssignmentStatus {

    int STR_ENUM_SIZE = 12; // "PROVISIONAL" length

    enum Types implements IEnum {
        PROVISIONAL("PROVISIONAL"),
        DEFINITIVE("DEFINITIVE"),
        TRANSFERRED("TRANSFERRED"),
        ENDED("ENDED");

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