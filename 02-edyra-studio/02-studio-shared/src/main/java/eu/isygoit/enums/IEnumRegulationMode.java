package eu.isygoit.enums;

public interface IEnumRegulationMode {

    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {
        /**
         * Typed scalar (INTEGER, BOOLEAN, DECIMAL, JSON…).
         */
        VALUE("VALUE"),
        /**
         * Sandboxed expression (SpEL / Groovy) with a typed I/O contract.
         */
        SCRIPT("SCRIPT");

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