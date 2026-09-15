package eu.isygoit.enums;

public interface IEnumRegulationValueType {

    int STR_ENUM_SIZE = 16;

    enum Types {
        STRING,
        INTEGER,
        LONG,
        DECIMAL,
        BOOLEAN,
        DATE,
        DURATION,
        JSON,
        ENUM
    }
}