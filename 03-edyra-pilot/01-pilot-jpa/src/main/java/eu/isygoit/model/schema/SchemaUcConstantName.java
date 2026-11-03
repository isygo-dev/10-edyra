package eu.isygoit.model.schema;

/**
 * The interface Schema uc constant name.
 */
public interface SchemaUcConstantName extends ComSchemaUcConstantName {

    /* ================================================================
     * Security / account
     * ================================================================ */
    String UC_ACCOUNT_CODE = "UC_ACCOUNT_CODE";
    String UC_ACCOUNT_LOGIN = "UC_ACCOUNT_LOGIN";
    String UC_ROLE_INFO_CODE = "UC_ROLE_INFO_CODE";
    String UC_PEB_CONFIG_CODE = "UC_PEB_CONFIG_CODE";
    String UC_DIGESTER_CONFIG_CODE = "UC_DIGESTER_CONFIG_CODE";
    String UC_USER_CODE = "UC_USER_CODE";
    String UC_PASSWORD_CONFIG_CODE = "UC_PASSWORD_CONFIG_CODE";
    String UC_TENANT_USER_NAME = "UC_TENANT_USER_NAME";
    String UC_TOKEN_CONFIG_CODE = "UC_TOKEN_CONFIG_CODE";
    String UC_RANDOM_KEY_TENANT = "UC_RANDOM_KEY_TENANT";
    String UC_TOKEN_CONFIG_TENANT = "UC_TOKEN_CONFIG_TENANT";
    String UC_PASSWORD_CONFIG_TENANT_TYPE = "UC_PASSWORD_CONFIG_TENANT_TYPE";
    String UC_PEB_CONFIG_TENANT = "UC_PEB_CONFIG_TENANT";
    String UC_DIGESTER_CONFIG_TENANT = "UC_DIGESTER_CONFIG_TENANT";
    String UC_TOKEN_CONFIG_TENANT_TYPE = "UC_TOKEN_CONFIG_TENANT_TYPE";
    String UC_RANDOM_KEY_TENANT_NAME = "UC_RANDOM_KEY_TENANT_NAME";

    /* ================================================================
     * KMS
     * ================================================================ */
    String UC_UK_ALIAS_NAME_TENANT = "UC_UK_ALIAS_NAME_TENANT";
    String UC_UK_CUSTOM_KEY_STORE_NAME_TENANT = "UC_UK_CUSTOM_KEY_STORE_NAME_TENANT";
    String UC_UK_CUSTOM_KEY_STORE_ID = "UC_UK_CUSTOM_KEY_STORE_ID";
    String UC_KMS_KEY_TENANT_ID = "UC_KMS_KEY_TENANT_ID";
    String UC_KMS_KEY_GRANT_ID = "UC_KMS_KEY_GRANT_ID";
    String UC_KMS_KEY_POLICY_KEY_ID_NAME = "UC_KMS_KEY_POLICY_KEY_ID";
    String UC_KMS_KEY_VERSION_ID = "UC_KMS_KEY_VERSION_ID";
    String UC_KMS_KEY_VERSION_NUMBER = "UC_KMS_KEY_VERSION_NUMBER";
    String UC_UK_TAG_KEY_TENANT_KEY = "UC_UK_TAG_KEY_TENANT_KEY";

    /* ================================================================
     * Pilot domain
     * ================================================================ */
    String UC_SCHOOL_YEAR_TENANT_NAME = "UC_SCHOOL_YEAR_TENANT_NAME";
    String UC_SCHOOL_LEVEL_TENANT_CODE = "UC_SCHOOL_LEVEL_TENANT_CODE";
    String UC_SCHOOL_CLASS_TENANT_NAME_YEAR = "UC_SCHOOL_CLASS_TENANT_NAME_YEAR";
    String UC_SUBJECT_TENANT_CODE = "UC_SUBJECT_TENANT_CODE";
    String UC_ENROLLMENT_TENANT_STUDENT_YEAR = "UC_ENROLLMENT_TENANT_STUDENT_YEAR";
    String UC_ENROLLMENT_CODE = "UC_ENROLLMENT_CODE";
    String UC_BUDGET_TENANT_CODE = "UC_BUDGET_TENANT_CODE";
    String UC_KPI_TENANT_NAME = "UC_KPI_TENANT_NAME";
    String UC_REGULATION_TENANT_CATEGORY_KEY = "UC_REGULATION_TENANT_CATEGORY_KEY";
    String UC_SETTINGS_TENANT = "UC_SETTINGS_TENANT";
    String UC_ROOM_TENANT_CODE = "UC_ROOM_TENANT_CODE";
    String UC_RESOURCE_TENANT_CODE = "UC_RESOURCE_TENANT_CODE";
    String UC_ACADEMIC_PERIOD_TENANT_NAME_YEAR = "UC_ACADEMIC_PERIOD_TENANT_NAME_YEAR";
    String UC_COMPLIANCE_TENANT_CODE = "UC_COMPLIANCE_TENANT_CODE";
    String UC_INCIDENT_TENANT_CODE = "UC_INCIDENT_TENANT_CODE";
    String UC_RETENTION_POLICY_TENANT_CODE = "UC_RETENTION_POLICY_TENANT_CODE";
    String UC_ACADEMIC_PERIOD_TENANT_CODE_YEAR = "UC_ACADEMIC_PERIOD_TENANT_CODE_YEAR";
    String UK_SCHOOL_YEAR_CODE = "UK_SCHOOL_YEAR_CODE";
    String UC_REGULATION_RESOLUTION = "UC_REGULATION_RESOLUTION";
    String UC_ALLOCATION_BUDGET_TYPE_TARGET = "UC_ALLOCATION_BUDGET_TYPE_TARGET";
    String UC_ACADEMIC_PERIOD_CODE = "UC_ACADEMIC_PERIOD_CODE";
    String UC_BUDGET_CODE = "UC_BUDGET_CODE";
    String UC_BUDGET_ALLOCATION_CODE = "UC_BUDGET_ALLOCATION_CODE";
    String UC_BUDGET_LINE_ITEM_CODE = "UC_BUDGET_LINE_ITEM_CODE";
    String UC_INCIDENT_CODE = "UC_INCIDENT_CODE";
    String UC_STUDENT_ATTENDANCE_TENANT_CODE = "UC_STUDENT_ATTENDANCE_TENANT_CODE";
    String UC_STUDENT_ATTENDANCE_CODE = "UC_STUDENT_ATTENDANCE_CODE";
    String UC_STUDENT_HEALTH_EVENT_TENANT_CODE = "UC_STUDENT_HEALTH_EVENT_TENANT_CODE";
    String UC_STUDENT_HEALTH_EVENT_CODE = "UC_STUDENT_HEALTH_EVENT_CODE";
    String UC_STUDENT_TRANSPORT_ASSIGNMENT_TENANT_CODE = "UC_STUDENT_TRANSPORT_ASSIGNMENT_TENANT_CODE";
    String UC_STUDENT_TRANSPORT_ASSIGNMENT_CODE = "UC_STUDENT_TRANSPORT_ASSIGNMENT_CODE";
    String UC_CANTEEN_MENU_TENANT_CODE = "UC_CANTEEN_MENU_TENANT_CODE";
    String UC_CANTEEN_MENU_CODE = "UC_CANTEEN_MENU_CODE";
    String UC_CANTEEN_RESERVATION_TENANT_CODE = "UC_CANTEEN_RESERVATION_TENANT_CODE";
    String UC_CANTEEN_RESERVATION_CODE = "UC_CANTEEN_RESERVATION_CODE";
    String UC_CANTEEN_BILLING_ENTRY_TENANT_CODE = "UC_CANTEEN_BILLING_ENTRY_TENANT_CODE";
    String UC_CANTEEN_BILLING_ENTRY_CODE = "UC_CANTEEN_BILLING_ENTRY_CODE";
    String UC_COMPLIANCE_CODE = "UC_COMPLIANCE_CODE";
    String UC_INSTITUTION_CODE = "UC_INSTITUTION_CODE";
    String UC_PROJECT_CODE = "UC_PROJECT_CODE";
    String UC_PAYMENT_CODE = "UC_PAYMENT_CODE";
    String UC_REPORT_CODE = "UC_REPORT_CODE";
    String UC_RETENTION_POLICY_CODE = "UC_RETENTION_POLICY_CODE";
    String UC_REGULATION_CODE = "UC_REGULATION_CODE";
    String UC_RESOURCE_CODE = "UC_RESOURCE_CODE";
    String UC_SCHOOL_CLASS_CODE = "UC_SCHOOL_CLASS_CODE";
    String UC_PARENT_CODE = "UC_PARENT_CODE";
    String UC_SCHOOL_LEVEL_CODE = "UC_SCHOOL_LEVEL_CODE";
    String UC_ROOM_CODE = "UC_ROOM_CODE";
    String UC_STAFF_CODE = "UC_STAFF_CODE";
    String UC_STUDENT_CODE = "UC_STUDENT_CODE";
    String UC_SUBJECT_CODE = "UC_SUBJECT_CODE";
    String UC_TEACHER_CODE = "UC_TEACHER_CODE";
    String UC_SURVEY_CODE = "UC_SURVEY_CODE";
    String UC_TIME_TABLE_CODE = "UC_TIME_TABLE_CODE";

    /* ================================================================
     * Institution family
     * ================================================================ */
    String UC_INSTITUTION_PROFILE_TENANT = "UC_INSTITUTION_PROFILE_TENANT";
    String UC_INSTITUTION_TENANT = "UC_INSTITUTION_TENANT";
    String UC_INSTITUTION_PROFILE_LEGAL_NAME = "UC_INSTITUTION_PROFILE_LEGAL_NAME";

    /* ================================================================
     * Staff family
     * ================================================================ */
    String UC_STAFF_TENANT_CODE = "UC_STAFF_TENANT_CODE";

    /* ================================================================
     * Student family
     * ================================================================ */
    String UC_STUDENT_TENANT_CODE = "UC_STUDENT_TENANT_CODE";

    /* ================================================================
     * Parent family
     * ================================================================ */
    String UC_PARENT_TENANT_CODE = "UC_PARENT_TENANT_CODE";

    /* ================================================================
     * StudentParentLink
     * ================================================================ */
    String UC_STUDENT_PARENT_LINK = "UC_STUDENT_PARENT_LINK";

    /* ================================================================
     * Department / Service
     * ================================================================ */
    String UC_DEPARTMENT_TENANT_CODE = "UC_DEPARTMENT_TENANT_CODE";
    String UC_DEPARTMENT_CODE = "UC_DEPARTMENT_CODE";
    String UC_SERVICE_TENANT_CODE = "UC_SERVICE_TENANT_CODE";
    String UC_SERVICE_CODE = "UC_SERVICE_CODE";
    String UC_SCHOOL_SECTION_CODE = "UC_SCHOOL_SECTION_CODE";
    String UC_SCHOOL_SECTION_TENANT_NAME = "UC_SCHOOL_SECTION_TENANT_NAME";
    String UC_SUBJECT_FOR_LEVEL_SUBJECT_LEVEL = "UC_SUBJECT_FOR_LEVEL_SUBJECT_LEVEL";
    String UC_RECIPIENT_GROUP_TENANT_CODE = "UC_RECIPIENT_GROUP_TENANT_CODE";
    String UC_RECIPIENT_GROUP_CODE = "UC_RECIPIENT_GROUP_CODE";

    /* ================================================================
     * Pedagogical review
     * ================================================================ */
    String UC_ACADEMIC_GRADING_POLICY_TENANT_REVISION = "UC_GRADING_POLICY_TENANT_REVISION";
    String UC_PEDAGOGICAL_ASSESSMENT_COMPARISON_KEY = "UC_PED_ASSESSMENT_COMPARISON_KEY";
    String UC_ACADEMIC_ASSESSMENT_RESULT_STUDENT = "UC_ASSESSMENT_RESULT_STUDENT";
}