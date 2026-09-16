package eu.isygoit.enums;

public interface IEnumScriptLanguage {

    int STR_ENUM_SIZE = 16;

    enum Types {
        /**
         * Spring Expression Language — read-only, sandboxed. Preferred.
         */
        SPEL,
        /**
         * Apache Groovy — full imperative logic, sandboxed + timed out.
         */
        GROOVY
    }
}