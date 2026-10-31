package eu.isygoit.enums;

public interface IEnumScriptLanguage {

    int STR_ENUM_SIZE = 16;

    enum Types implements IEnum {
        /**
         * Spring Expression Language — read-only, sandboxed. Preferred.
         */
        SPEL("SPEL"),
        /**
         * Apache Groovy — full imperative logic, sandboxed + timed out.
         */
        GROOVY("GROOVY");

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