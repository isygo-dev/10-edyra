package eu.isygoit.enums;

/**
 * Project status enumeration.
 */
public interface IEnumProjectStatus {

    int STR_ENUM_SIZE = 10; // "IN_PROGRESS" length

    enum Types implements IEnum {
        PLANNED("PLANNED"),
        IN_PROGRESS("IN_PROGRESS"),
        COMPLETED("COMPLETED"),
        ON_HOLD("ON_HOLD");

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