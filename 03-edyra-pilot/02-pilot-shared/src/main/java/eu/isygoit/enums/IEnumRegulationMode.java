package eu.isygoit.enums;

public interface IEnumRegulationMode {

    int STR_ENUM_SIZE = 16;

    enum Types {
        /**
         * Typed scalar (INTEGER, BOOLEAN, DECIMAL, JSON…).
         */
        VALUE,
        /**
         * Sandboxed expression (SpEL / Groovy) with a typed I/O contract.
         */
        SCRIPT
    }
}