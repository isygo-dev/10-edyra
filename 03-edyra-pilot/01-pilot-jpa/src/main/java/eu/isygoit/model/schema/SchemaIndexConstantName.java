package eu.isygoit.model.schema;

/**
 * The interface Schema index constant name.
 * Declares all @Index constant names used in KMS entities.
 */
public interface SchemaIndexConstantName {

    // ============================================================================
    // KMS KEY VERSION INDEXES
    // ============================================================================

    /**
     * The constant IDX_KMS_KEY_VERSION_TENANT_KEY.
     * Index on tenant and key_id columns for KmsKeyVersion.
     */
    String IDX_KMS_KEY_VERSION_TENANT_KEY = "IDX_KMS_KEY_VERSION_TENANT_KEY";

    /**
     * The constant IDX_KMS_KEY_VERSION_STATUS.
     * Index on status column for KmsKeyVersion.
     */
    String IDX_KMS_KEY_VERSION_STATUS = "IDX_KMS_KEY_VERSION_STATUS";

    /**
     * The constant IDX_KMS_KEY_VERSION_ROTATION_DATE.
     * Index on rotation_date column for KmsKeyVersion.
     */
    String IDX_KMS_KEY_VERSION_ROTATION_DATE = "IDX_KMS_KEY_VERSION_ROTATION_DATE";

    // ============================================================================
    // KMS KEY INDEXES
    // ============================================================================

    /**
     * The constant IDX_KMS_KEY_TENANT_STATUS.
     * Composite index on tenant and status columns for KmsKey.
     */
    String IDX_KMS_KEY_TENANT_STATUS = "IDX_KMS_KEY_TENANT_STATUS";

    /**
     * The constant IDX_KMS_KEY_ALIAS.
     * Composite index on tenant and key_alias columns for KmsKey.
     */
    String IDX_KMS_KEY_ALIAS = "IDX_KMS_KEY_ALIAS";

    /**
     * The constant IDX_KMS_KEY_IMPORTED.
     * Index on imported column for KmsKey.
     */
    String IDX_KMS_KEY_IMPORTED = "IDX_KMS_KEY_IMPORTED";

    /**
     * The constant IDX_KMS_KEY_EXPIRATION.
     * Index on expiration_date column for KmsKey.
     */
    String IDX_KMS_KEY_EXPIRATION = "IDX_KMS_KEY_EXPIRATION";

    /**
     * The constant IDX_KMS_KEY_KEY_STORE.
     * Composite index on tenant and key_store_id columns for KmsKey.
     */
    String IDX_KMS_KEY_KEY_STORE = "IDX_KMS_KEY_KEY_STORE";

    /**
     * The constant IDX_KMS_KEY_PRIMARY_KEY_ID.
     * Index on primary_key_id column for KmsKey.
     */
    String IDX_KMS_KEY_PRIMARY_KEY_ID = "IDX_KMS_KEY_PRIMARY_KEY_ID";

    /**
     * The constant IDX_KMS_KEY_REGION.
     * Index on region column for KmsKey.
     */
    String IDX_KMS_KEY_REGION = "IDX_KMS_KEY_REGION";

    // ============================================================================
    // KMS KEY GRANT INDEXES
    // ============================================================================

    /**
     * The constant IDX_KMS_KEY_GRANT_KEY_ID.
     * Index on key_id column for KmsKeyGrant.
     */
    String IDX_KMS_KEY_GRANT_KEY_ID = "IDX_KMS_KEY_GRANT_KEY_ID";

    /**
     * The constant IDX_KMS_KEY_GRANT_PRINCIPAL.
     * Index on principal column for KmsKeyGrant.
     */
    String IDX_KMS_KEY_GRANT_PRINCIPAL = "IDX_KMS_KEY_GRANT_PRINCIPAL";

    /**
     * The constant IDX_KMS_KEY_GRANT_STATUS.
     * Index on status column for KmsKeyGrant.
     */
    String IDX_KMS_KEY_GRANT_STATUS = "IDX_KMS_KEY_GRANT_STATUS";

    // ============================================================================
    // KMS KEY POLICY INDEXES
    // ============================================================================

    /**
     * The constant IDX_KMS_KEY_POLICY_KEY_ID.
     * Index on key_id column for KmsKeyPolicy.
     */
    String IDX_KMS_KEY_POLICY_KEY_ID = "IDX_KMS_KEY_POLICY_KEY_ID";

    // ============================================================================
    // KMS AUDIT LOG INDEXES
    // ============================================================================

    /**
     * The constant IDX_KMS_AUDIT_LOG_KEY_ID.
     * Index on key_id column for KmsAuditLog.
     */
    String IDX_KMS_AUDIT_LOG_KEY_ID = "IDX_KMS_AUDIT_LOG_KEY_ID";

    /**
     * The constant IDX_KMS_AUDIT_LOG_TENANT_ACTION.
     * Composite index on tenant and action columns for KmsAuditLog.
     */
    String IDX_KMS_AUDIT_LOG_TENANT_ACTION = "IDX_KMS_AUDIT_LOG_TENANT_ACTION";

    /**
     * The constant IDX_KMS_AUDIT_LOG_TIMESTAMP.
     * Index on timestamp column for KmsAuditLog.
     */
    String IDX_KMS_AUDIT_LOG_TIMESTAMP = "IDX_KMS_AUDIT_LOG_TIMESTAMP";

    /**
     * The constant IDX_KMS_AUDIT_LOG_PRINCIPAL.
     * Index on principal column for KmsAuditLog.
     */
    String IDX_KMS_AUDIT_LOG_PRINCIPAL = "IDX_KMS_AUDIT_LOG_PRINCIPAL";

    // ============================================================================
    // KMS ALIAS INDEXES
    // ============================================================================

    /**
     * The constant IDX_ALIAS_TENANT.
     * Index on tenant column for KmsAlias.
     */
    String IDX_ALIAS_TENANT = "IDX_ALIAS_TENANT";

    /**
     * The constant IDX_ALIAS_KEY_ID.
     * Index on key_id column for KmsAlias.
     */
    String IDX_ALIAS_KEY_ID = "IDX_ALIAS_KEY_ID";

    /**
     * The constant IDX_ALIAS_NAME.
     * Index on alias_name column for KmsAlias.
     */
    String IDX_ALIAS_NAME = "IDX_ALIAS_NAME";

    // ============================================================================
    // KMS TAG INDEXES
    // ============================================================================

    /**
     * The constant IDX_TAG_TENANT.
     * Index on tenant column for KmsTag.
     */
    String IDX_TAG_TENANT = "IDX_TAG_TENANT";

    /**
     * The constant IDX_TAG_KEY_ID.
     * Index on key_id column for KmsTag.
     */
    String IDX_TAG_KEY_ID = "IDX_TAG_KEY_ID";

    /**
     * The constant IDX_TAG_TAG_KEY.
     * Index on tag_key column for KmsTag.
     */
    String IDX_TAG_TAG_KEY = "IDX_TAG_TAG_KEY";

    /**
     * The constant IDX_TAG_TENANT_KEY.
     * Composite index on tenant and key_id columns for KmsTag.
     */
    String IDX_TAG_TENANT_KEY = "IDX_TAG_TENANT_KEY";

    // ============================================================================
    // CUSTOM KEY STORE INDEXES
    // ============================================================================

    /**
     * The constant IDX_CUSTOM_KEY_STORE_TENANT.
     * Index on tenant column for CustomKeyStore.
     */
    String IDX_CUSTOM_KEY_STORE_TENANT = "IDX_CUSTOM_KEY_STORE_TENANT";

    /**
     * The constant IDX_CUSTOM_KEY_STORE_STATUS.
     * Index on status column for CustomKeyStore.
     */
    String IDX_CUSTOM_KEY_STORE_STATUS = "IDX_CUSTOM_KEY_STORE_STATUS";

    /**
     * The constant IDX_CUSTOM_KEY_STORE_TYPE.
     * Index on store_type column for CustomKeyStore.
     */
    String IDX_CUSTOM_KEY_STORE_TYPE = "IDX_CUSTOM_KEY_STORE_TYPE";

    String IDX_SCHOOL_YEAR_TENANT = "IDX_SCHOOL_YEAR_TENANT";
    String IDX_SCHOOL_CLASS_TENANT = "IDX_SCHOOL_CLASS_TENANT";
    String IDX_SCHOOL_CLASS_LEVEL = "IDX_SCHOOL_CLASS_LEVEL";
    String IDX_SCHOOL_CLASS_YEAR = "IDX_SCHOOL_CLASS_YEAR";
    String IDX_STUDENT_TENANT = "IDX_STUDENT_TENANT";
    String IDX_TEACHER_TENANT = "IDX_TEACHER_TENANT";
    String IDX_STAFF_TENANT = "IDX_STAFF_TENANT";
    String IDX_ENROLLMENT_TENANT = "IDX_ENROLLMENT_TENANT";
    String IDX_ENROLLMENT_STUDENT = "IDX_ENROLLMENT_STUDENT";
    String IDX_ENROLLMENT_YEAR = "IDX_ENROLLMENT_YEAR";
    String IDX_ASSIGNMENT_ENROLLMENT = "IDX_ASSIGNMENT_ENROLLMENT";
    String IDX_ASSIGNMENT_CLASS = "IDX_ASSIGNMENT_CLASS";
    String IDX_TIMETABLE_CLASS = "IDX_TIMETABLE_CLASS";
    String IDX_SLOT_TIMETABLE = "IDX_SLOT_TIMETABLE";
    String IDX_SLOT_SUBJECT = "IDX_SLOT_SUBJECT";
    String IDX_SLOT_TEACHER = "IDX_SLOT_TEACHER";
    String IDX_SLOT_ROOM = "IDX_SLOT_ROOM";
    String IDX_PAYMENT_ENROLLMENT = "IDX_PAYMENT_ENROLLMENT";
    String IDX_LINE_ITEM_BUDGET = "IDX_LINE_ITEM_BUDGET";
    String IDX_ALLOCATION_BUDGET = "IDX_ALLOCATION_BUDGET";
    String IDX_ALLOCATION_TARGET = "IDX_ALLOCATION_TARGET";
    String IDX_MILESTONE_PROJECT = "IDX_MILESTONE_PROJECT";
    String IDX_QUESTION_SURVEY = "IDX_QUESTION_SURVEY";
    String IDX_ANSWER_QUESTION = "IDX_ANSWER_QUESTION";
    String IDX_RECEIPT_MESSAGE = "IDX_RECEIPT_MESSAGE";

    String IDX_AUDIT_LOG_TENANT = "IDX_AUDIT_LOG_TENANT";
    String IDX_AUDIT_LOG_USER = "IDX_AUDIT_LOG_USER";
    String IDX_AUDIT_LOG_ACTION = "IDX_AUDIT_LOG_ACTION";
    String IDX_AUDIT_LOG_TIMESTAMP = "IDX_AUDIT_LOG_TIMESTAMP";
    String IDX_SCHOOL_LEVEL_TENANT = "IDX_SCHOOL_LEVEL_TENANT";
    String IDX_SCHOOL_LEVEL_CYCLE = "IDX_SCHOOL_LEVEL_CYCLE";
    String IDX_ACADEMIC_PERIOD_TENANT = "IDX_ACADEMIC_PERIOD_TENANT";
    String IDX_ACADEMIC_PERIOD_SCHOOL_YEAR = "IDX_ACADEMIC_PERIOD_SCHOOL_YEAR";
    String IDX_RESOURCE_TENANT_CATEGORY = "IDX_RESOURCE_TENANT_CATEGORY";
    String IDX_RESOURCE_TENANT_STATUS   = "IDX_RESOURCE_TENANT_STATUS";
    String IDX_RESOURCE_TENANT_CLASS    = "IDX_RESOURCE_TENANT_CLASS";
    String IDX_RESOURCE_TENANT_SERVICE  = "IDX_RESOURCE_TENANT_SERVICE";
    String IDX_BUDGET_TENANT_CODE       = "idx_budget_tenant_code";
    String IDX_BUDGET_TENANT_YEAR       = "idx_budget_tenant_year";
    String IDX_BUDGET_TENANT_STATUS     = "idx_budget_tenant_status";
    String IDX_BUDGET_TENANT_CATEGORY   = "idx_budget_tenant_category";
    String IDX_BUDGET_TENANT_PROJECT    = "idx_budget_tenant_project";

    String IDX_LINE_ITEM_TENANT_BUDGET   = "IDX_LINE_ITEM_TENANT_BUDGET";
    String IDX_LINE_ITEM_TENANT_TYPE     = "IDX_LINE_ITEM_TENANT_TYPE";
    String IDX_LINE_ITEM_TENANT_CATEGORY = "IDX_LINE_ITEM_TENANT_CATEGORY";
    String IDX_LINE_ITEM_TENANT_DUE_DATE = "IDX_LINE_ITEM_TENANT_DUE_DATE";
    String IDX_LINE_ITEM_RESOURCE        = "IDX_LINE_ITEM_RESOURCE";

    String IDX_ALLOCATION_TENANT_BUDGET = "IDX_ALLOCATION_TENANT_BUDGET";
    String IDX_ALLOCATION_TENANT_TARGET = "IDX_ALLOCATION_TENANT_TARGET";
}

