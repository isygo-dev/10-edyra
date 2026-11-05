package eu.isygoit.model.schema;

/**
 * The interface Schema fk constant name.
 */
public interface SchemaFkConstantName extends ComSchemaFkConstantName {

    /* ================================================================
     * Account / security / KMS
     * ================================================================ */
    String FK_ACCOUNT_REF_PASSWORD_INFO = "FK_ACCOUNT_REF_PASSWORD_INFO";
    String FK_ACCOUNT_REF_ACCESS_TOKEN = "FK_ACCOUNT_REF_ACCESS_TOKEN";
    String FK_ACCOUNT_DETAILS_REF_CONTACT = "FK_ACCOUNT_DETAILS_REF_CONTACT";
    String FK_ACCOUNT_DETAILS_REF_ADDRESS = "FK_ACCOUNT_DETAILS_REF_ADDRESS";
    String FK_ACCOUNT_REF_DETAILS = "FK_ACCOUNT_REF_DETAILS";
    String FK_TOOL_REF_ROLE_INFO = "FK_TOOL_REF_ROLE_INFO";
    String FK_ACCOUNT_REF_ROLE_INFO = "FK_ACCOUNT_REF_ROLE_INFO";
    String FK_PASSWORD_INFO_REF_USER = "FK_USER_REF_PASSWORD_INFO";
    String FK_TENANT_REF_PEB_CONFIG = "FK_TENANT_REF_PEB_CONFIG";
    String FK_TENANT_REF_DIGESTER_CONFIG = "FK_TENANT_REF_DIGESTER_CONFIG";
    String FK_USER_REF_TENANT = "FK_USER_REF_TENANT";
    String FK_TENANT_REF_TOKEN_CONFIG = "FK_TENANT_REF_TOKEN_CONFIG";
    String FK_TENANT_REF_PASSWORD_CONFIG = "FK_TENANT_REF_PASSWORD_CONFIG";
    String FK_ACCOUNT_REF_TENANT = "FK_ACCOUNT_REF_TENANT";
    String FK_PASSWORD_INFO_REF_ACCOUNT = "FK_PASSWORD_INFO_REF_ACCOUNT";
    String FK_KMS_KEY_REF_KMS_KEY_STORE = "FK_KMS_KEY_REF_KMS_KEY_STORE";
    String FK_KMS_ALIAS_REF_KMS_KEY_STORE = "FK_KMS_ALIAS_REF_KMS_KEY_STORE";
    String FK_AUDIENCE_REF_TOKEN_CONFIG = "FK_AUDIENCE_REF_TOKEN_CONFIG";

    /* ================================================================
     * Pilot domain — academic
     * ================================================================ */
    String FK_SCHOOL_CLASS_REF_LEVEL = "FK_SCHOOL_CLASS_REF_LEVEL";
    String FK_SCHOOL_CLASS_REF_YEAR = "FK_SCHOOL_CLASS_REF_YEAR";
    String FK_PED_ASSESSMENT_POPULATION_REF_ASSESSMENT = "FK_PED_ASSESSMENT_POPULATION_REF_ASSESSMENT";
    String FK_ENROLLMENT_REF_STUDENT = "FK_ENROLLMENT_REF_STUDENT";
    String FK_ENROLLMENT_REF_YEAR = "FK_ENROLLMENT_REF_YEAR";
    String FK_ASSIGNMENT_REF_ENROLLMENT = "FK_ASSIGNMENT_REF_ENROLLMENT";
    String FK_ASSIGNMENT_REF_CLASS = "FK_ASSIGNMENT_REF_CLASS";
    String FK_ACADEMIC_PERIOD_REF_YEAR = "FK_ACADEMIC_PERIOD_REF_YEAR";
    String FK_TIME_TABLE_REF_CLASS = "FK_TIME_TABLE_REF_CLASS";
    String FK_SLOT_REF_TIME_TABLE = "FK_SLOT_REF_TIME_TABLE";
    String FK_SLOT_REF_SUBJECT = "FK_SLOT_REF_SUBJECT";
    String FK_SLOT_REF_TEACHER = "FK_SLOT_REF_TEACHER";
    String FK_SLOT_REF_ROOM = "FK_SLOT_REF_ROOM";
    String FK_ROOM_REF_SITE = "FK_ROOM_REF_SITE";
    String FK_PAYMENT_REF_ENROLLMENT = "FK_PAYMENT_REF_ENROLLMENT";
    String FK_BUDGET_REF_PROJECT = "FK_BUDGET_REF_PROJECT";
    String FK_LINE_ITEM_REF_BUDGET = "FK_LINE_ITEM_REF_BUDGET";
    String FK_ALLOCATION_REF_BUDGET = "FK_ALLOCATION_REF_BUDGET";
    String FK_MILESTONE_REF_PROJECT = "FK_MILESTONE_REF_PROJECT";
    String FK_QUESTION_REF_SURVEY = "FK_QUESTION_REF_SURVEY";
    String FK_ANSWER_REF_QUESTION = "FK_ANSWER_REF_QUESTION";
    String FK_RECEIPT_REF_MESSAGE = "FK_RECEIPT_REF_MESSAGE";

    /* ================================================================
     * Linked files
     * ================================================================ */
    String FK_ADD_FILES_REF_SCHOOL_YEAR = "FK_ADD_FILES_REF_SCHOOL_YEAR";
    String FK_ADD_FILES_REF_SCHOOL_LEVEL = "FK_ADD_FILES_REF_SCHOOL_LEVEL";
    String FK_ADD_FILES_REF_ACADEMICPERIOD = "FK_ADD_FILES_REF_ACADEMICPERIOD";
    String FK_ADD_FILES_REF_INSTITUTION = "FK_ADD_FILES_REF_INSTITUTION";
    String FK_ADD_FILES_REF_BUDGET = "FK_ADD_FILES_REF_BUDGET";
    String FK_ADD_FILES_REF_BUDGET_ALLOC = "FK_ADD_FILES_REF_BUDGET_ALLOC";
    String FK_ADD_FILES_REF_BUDGET_LINE = "FK_ADD_FILES_REF_BUDGET_LINE";
    String FK_ADD_FILES_REF_STAFF = "FK_ADD_FILES_REF_STAFF";
    String FK_ADD_FILES_REF_STUDENT = "FK_ADD_FILES_REF_STUDENT";
    String FK_ADD_FILES_REF_PARENT = "FK_ADD_FILES_REF_PARENT";

    /* ================================================================
     * Institution file family
     * ================================================================ */
    String FK_INSTITUTION_REF_PROFILE = "FK_INSTITUTION_REF_PROFILE";
    String FK_INSTITUTION_FILE_REF_FILE = "FK_INSTITUTION_FILE_REF_FILE";
    String FK_TAGS_REF_INSTITUTION_FILE = "FK_TAGS_REF_INSTITUTION_FILE";

    /* ================================================================
     * Staff file family
     * ================================================================ */
    String FK_STAFF_FILE_REF_FILE = "FK_STAFF_FILE_REF_FILE";
    String FK_TAGS_REF_STAFF_FILE = "FK_TAGS_REF_STAFF_FILE";

    /* ================================================================
     * Staff ↔ Subject / SchoolLevel / element collections
     * ================================================================ */
    String FK_STAFF_REF_MAIN_SUBJECT = "FK_STAFF_REF_MAIN_SUBJECT";
    String FK_SEC_SUBJECTS_REF_STAFF = "FK_SEC_SUBJECTS_REF_STAFF";
    String FK_SEC_SUBJECTS_REF_SUBJECT = "FK_SEC_SUBJECTS_REF_SUBJECT";
    String FK_LEVELS_REF_STAFF = "FK_LEVELS_REF_STAFF";
    String FK_LEVELS_REF_SCHOOL_LEVEL = "FK_LEVELS_REF_SCHOOL_LEVEL";
    String FK_LANGUAGES_REF_STAFF = "FK_LANGUAGES_REF_STAFF";
    String FK_CERTIFS_REF_STAFF = "FK_CERTIFS_REF_STAFF";
    String FK_SKILLS_REF_STAFF = "FK_SKILLS_REF_STAFF";
    String FK_TRAININGS_REF_STAFF = "FK_TRAININGS_REF_STAFF";

    /* ================================================================
     * Student file family
     * ================================================================ */
    String FK_STUDENT_FILE_REF_FILE = "FK_STUDENT_FILE_REF_FILE";
    String FK_TAGS_REF_STUDENT_FILE = "FK_TAGS_REF_STUDENT_FILE";

    /* ================================================================
     * Student ↔ SchoolLevel / SchoolClass / element collections
     * ================================================================ */
    String FK_LANGUAGES_REF_STUDENT = "FK_LANGUAGES_REF_STUDENT";
    String FK_LEVELS_REF_STUDENT = "FK_LEVELS_REF_STUDENT";
    String FK_CLASSES_REF_STUDENT = "FK_CLASSES_REF_STUDENT";
    String FK_CLASSES_REF_SCHOOL_CLASS = "FK_CLASSES_REF_SCHOOL_CLASS";
    String FK_STUDENT_INCIDENT_REF_STUDENT = "FK_STUDENT_INCIDENT_REF_STUDENT";
    String FK_STUDENT_INCIDENT_REF_INCIDENT = "FK_STUDENT_INCIDENT_REF_INCIDENT";
    String FK_TEACHER_INCIDENT_REF_TEACHER = "FK_TEACHER_INCIDENT_REF_TEACHER";
    String FK_TEACHER_INCIDENT_REF_INCIDENT = "FK_TEACHER_INCIDENT_REF_INCIDENT";
    String FK_STAFF_INCIDENT_REF_STAFF = "FK_STAFF_INCIDENT_REF_STAFF";
    String FK_STAFF_INCIDENT_REF_INCIDENT = "FK_STAFF_INCIDENT_REF_INCIDENT";

    /* ================================================================
     * Parent file family
     * ================================================================ */
    String FK_PARENT_FILE_REF_FILE = "FK_PARENT_FILE_REF_FILE";
    String FK_TAGS_REF_PARENT_FILE = "FK_TAGS_REF_PARENT_FILE";

    /* ================================================================
     * StudentParentLink
     * ================================================================ */
    String FK_LINK_REF_STUDENT = "FK_LINK_REF_STUDENT";
    String FK_LINK_REF_FATHER = "FK_LINK_REF_FATHER";
    String FK_LINK_REF_MOTHER = "FK_LINK_REF_MOTHER";

    String FK_BUDGET_LINE_ITEM_REF_BUDGET = "FK_BUDGET_LINE_ITEM_REF_BUDGET";
    String FK_BUDGET_ALLOCATION_REF_BUDGET = "FK_BUDGET_ALLOCATION_REF_BUDGET";
    String FK_TIME_TABLE_SLOT_REF_TIME_TABLE = "FK_TIME_TABLE_SLOT_REF_TIME_TABLE";
    String FK_TEACHER_REF_STAFF = "FK_TEACHER_REF_STAFF";
    String FK_ADD_FILES_REF_CALENDAR_EVENT = "FK_ADD_FILES_REF_CALENDAR_EVENT";

    /* ================================================================
     * Department / Service
     * ================================================================ */
    String FK_SERVICE_REF_DEPARTMENT = "FK_SERVICE_REF_DEPARTMENT";
    String FK_SERVICE_REF_PARENT_DEPARTMENT = "FK_SERVICE_REF_PARENT_DEPARTMENT";
    String FK_DEPARTMENT_FILE_REF_FILE = "FK_DEPARTMENT_FILE_REF_FILE";
    String FK_SERVICE_FILE_REF_FILE = "FK_SERVICE_FILE_REF_FILE";
    String FK_TAGS_REF_DEPARTMENT_FILE = "FK_TAGS_REF_DEPARTMENT_FILE";
    String FK_TAGS_REF_SERVICE_FILE = "FK_TAGS_REF_SERVICE_FILE";
    String FK_ADD_FILES_REF_DEPARTMENT = "FK_ADD_FILES_REF_DEPARTMENT";
    String FK_ADD_FILES_REF_SERVICE = "FK_ADD_FILES_REF_SERVICE";
    String FK_QUALIFS_REF_STAFF = "FK_QUALIFS_REF_STAFF";
    String FK_CAL_EVENT_REF_OWNER_STAFF = "FK_CAL_EVENT_REF_OWNER_STAFF";
    String FK_SCHOOL_CLASS_REF_SECTION = "FK_SCHOOL_CLASS_REF_SECTION";
    String FK_SUBJECT_FOR_LEVEL_REF_LEVEL = "FK_SUBJECT_FOR_LEVEL_REF_LEVEL";
    String FK_SUBJECT_FOR_LEVEL_REF_SUBJECT = "FK_SUBJECT_FOR_LEVEL_REF_SUBJECT";
    String FK_EMAILS_REF_RECIPIENT_GROUP = "FK_EMAILS_REF_RECIPIENT_GROUP";
    String FK_SCHOOL_CLASSES_REF_RECIPIENT_GROUP = "FK_SCHOOL_CLASSES_REF_RECIPIENT_GROUP";
    String FK_SCHOOL_LEVELS_REF_RECIPIENT_GROUP = "FK_SCHOOL_LEVELS_REF_RECIPIENT_GROUP";
}