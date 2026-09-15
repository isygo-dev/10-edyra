package eu.isygoit.enums;

public interface IEnumRegulationScopeType {

    int STR_ENUM_SIZE = 16;

    /**
     * Resolution order: from the most specific to the most generic.
     */
    enum Types {
        CLASS,
        LEVEL,
        SCHOOL_YEAR,
        INSTITUTION,
        STUDENT,
        TEACHER,
        STAFF,
        TENANT
    }
}