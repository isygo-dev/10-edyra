package eu.isygoit.enums;

/**
 * Message priority enumeration.
 */
public interface IEnumMessagePriority {

    int STR_ENUM_SIZE = 6; // "MEDIUM" length

    enum Types implements IEnum {
        HIGH("HIGH"),
        MEDIUM("MEDIUM"),
        LOW("LOW");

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