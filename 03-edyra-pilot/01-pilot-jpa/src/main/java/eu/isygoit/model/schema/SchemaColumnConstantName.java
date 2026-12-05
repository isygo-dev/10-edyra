package eu.isygoit.model.schema;

/**
 * The interface Schema column constant name.
 */
public interface SchemaColumnConstantName extends ComSchemaColumnConstantName {

    /* ================================================================
     * Security / account / KMS
     * ================================================================ */
    String C_ACCOUNT = "ACCOUNT ";
    String C_ACCOUNT_CODE = "ACCOUNT_CODE";
    String C_TOKEN_TYPE = "TOKEN_TYPE";
    String C_ACCOUNT_DETAILS = "ACCOUNT_DETAILS ";
    String C_ALLOWED_TOOL = "ALLOWED_TOOL";
    String C_ROLE_INFO = "ROLE_INFO";
    String C_ALGORITHM = "ALGORITHM";
    String C_KEY_OBTENTION_ITERATIONS = "KEY_OBTENTION_ITERATIONS";
    String C_SALT_GENERATOR = "SALT_GENERATOR";
    String C_IV_GENERATOR = "IV_GENERATOR";
    String C_PROVIDER_NAME = "PROVIDER_NAME";
    String C_POOL_SIZE = "POOL_SIZE";
    String C_ITERATIONS = "ITERATIONS";
    String C_SALT_SIZE_BYTES = "SALT_SIZE_BYTES";
    String C_INV_POS_SALT_MESS_BEFORE_DIG = "INV_POS_SALT_MESS_BEFORE_DIG";
    String C_INV_POS_PLAIN_SALT_IN_ENC_RES = "INV_POS_PLAIN_SALT_IN_ENC_RES";
    String C_USE_LENIENT_SALT_SIZE_CHECK = "USE_LENIENT_SALT_SIZE_CHECK";
    String C_PEB_CONFG = "PEB_CONFG";
    String C_DIGESTER_CONFIG = "DIGESTER_CONFIG";
    String C_INITIAL = "INITIAL_PWD";
    String C_PWD_MIN_LENGTH = "PWD_MIN_LENGTH";
    String C_PWD_MAX_LENGTH = "PWD_MAX_LENGTH";
    String C_LIFE_DAYS = "LIFE_DAYS";
    String C_ENCRYPTOR_TYPE = "ENCRYPTOR_TYPE";
    String C_INCIDENT_ID = "INCIDENT_ID";
    String C_STUDENT_ID = "STUDENT_ID";
    String C_TEACHER_ID = "TEACHER_ID";
    String C_STAFF_ID = "STAFF_ID";
    String C_STRING_OUTPUT_TYPE = "STRING_OUTPUT_TYPE";
    String C_UNICODE_NORMALIZATION_IGNORED = "UNICODE_NORMALIZATION_IGNORED";
    String C_PROVIDER_CLASS_NAME = "PROVIDER_CLASS_NAME";
    String C_LIFE_TIME_MS = "LIFE_TIME_MS";
    String C_SECRET_KEY = "SECRET_KEY";
    String C_TOKEN_CONFIG = "TOKEN_CONFIG";
    String C_PASSWORD_CONFIG = "PASSWORD_CONFIG";
    String C_ISSUER = "ISSUER";
    String C_AUDIENCE = "AUDIENCE";
    String C_OTP_LIFE_MINUTES = "OTP_LIFE_MINUTES";
    String C_OTP_LENGTH = "OTP_LENGTH";
    String C_AUTH_TYPE = "AUTH_TYPE";
    String C_APPLICATION = "APPLICATION";
    String C_LIFE_TIME = "LIFE_TIME";
    String C_FULL_NAME = "FULL_NAME";
    String C_STORE_NAME = "STORE_NAME";
    String C_KEY_ALIAS = "KEY_ALIAS";
    String C_KEY_STORE_PASSWORD = "KEY_STORE_PASSWORD";
    String C_STORE_TYPE = "STORE_TYPE";
    String C_CREATED_AT = "CREATED_AT";
    String C_UPDATED_AT = "UPDATED_AT";
    String C_LAST_SUCCESSFUL_CONNECTION = "LAST_SUCCESSFUL_CONNECTION";
    String C_LAST_CONNECTION_ATTEMPT = "LAST_CONNECTION_ATTEMPT";
    String C_LAST_HEALTH_CHECK = "LAST_HEALTH_CHECK";
    String C_HEALTH_STATUS = "HEALTH_STATUS";
    String C_CONNECTION_ERROR = "CONNECTION_ERROR";
    String C_CONNECTION = "CONNECTION ";
    String C_CLOUDHSM_CLUSTER = "CLOUDHSM_CLUSTER ";
    String C_TRUST_ANCHOR_CERTIFICATE = "TRUST_ANCHOR_CERTIFICATE";
    String C_XKS_PROXY_URI_PATH = "XKS_PROXY_URI_PATH";
    String C_XKS_PROXY_AUTH_CREDENTIAL = "XKS_PROXY_AUTH_CREDENTIAL";
    String C_STORE_SPECIFIC_DATA = "STORE_SPECIFIC_DATA";
    String C_XKS_PROXY_URI_ENDPOINT = "XKS_PROXY_URI_ENDPOINT";
    String C_MAX_KEYS = "MAX_KEYS";
    String C_METADATA = "METADATA";
    String C_ALIAS_NAME = "ALIAS_NAME";
    String C_KEY = "KEY ";
    String C_CREATION_DATE = "CREATION_DATE";
    String C_ACTION = "ACTION";
    String C_PRINCIPAL = "PRINCIPAL";
    String C_IP_ADDRESS = "IP_ADDRESS";
    String C_TIMESTAMP = "TIMESTAMP";
    String C_STATUS = "STATUS";
    String C_ERROR_MESSAGE = "ERROR_MESSAGE";
    String C_REQUEST_DETAILS = "REQUEST_DETAILS";
    String C_RESPONSE_DETAILS = "RESPONSE_DETAILS";
    String C_EXECUTION_TIME_MS = "EXECUTION_TIME_MS";
    String C_KEY_WRN = "KEY_WRN";
    String C_KEY_PURPOSE = "KEY_PURPOSE";
    String C_CURRENT_VERSION = "CURRENT_VERSION ";
    String C_ROTATION_ENABLED = "ROTATION_ENABLED";
    String C_ROTATION_PERIOD_DAYS = "ROTATION_PERIOD_DAYS";
    String C_LAST_ROTATION_DATE = "LAST_ROTATION_DATE";
    String C_DELETION_DATE = "DELETION_DATE";
    String C_PENDING_DELETION_WINDOW_DAYS = "PENDING_DELETION_WINDOW_DAYS";
    String C_KEY_MATERIAL = "KEY_MATERIAL";
    String C_IMPORTED = "IMPORTED";
    String C_IMPORT_DATE = "IMPORT_DATE";
    String C_EXPIRATION_DATE = "EXPIRATION_DATE";
    String C_ORIGIN = "ORIGIN";
    String C_REGION = "REGION";
    String C_KEY_STORE = "KEY_STORE ";
    String C_KEY_SPEC = "KEY_SPEC";
    String C_DESCRIPTION = "DESCRIPTION";
    String C_MULTI_REGION = "MULTI_REGION";
    String C_PRIMARY_KEY = "PRIMARY_KEY ";
    String C_PRIMARY_REGION = "PRIMARY_REGION";
    String C_REPLICA_REGIONS = "REPLICA_REGIONS";
    String C_EXPIRATION_MODEL = "EXPIRATION_MODEL";
    String C_GRANT = "GRANT ";
    String C_OPERATIONS = "OPERATIONS";
    String C_CONSTRAINTS = "CONSTRAINTS";
    String C_REVOCATION_DATE = "REVOCATION_DATE";
    String C_POLICY_DOCUMENT = "POLICY_DOCUMENT";
    String C_VERSION = "VERSION ";
    String C_DEACTIVATION_DATE = "DEACTIVATION_DATE";
    String C_SIGNING_ALGORITHM = "SIGNING_ALGORITHM";
    String C_TAG_KEY = "TAG_KEY";
    String C_TAG_VALUE = "TAG_VALUE";
    String C_RETIRING_PRINCIPAL = "RETIRING_PRINCIPAL";
    String C_RETIREMENT_DATE = "RETIREMENT_DATE";
    String C_IS_PRIMARY = "IS_PRIMARY";
    String C_XKS_PROXY_CONNECTIVITY = "XKS_PROXY_CONNECTIVITY";
    String C_PUBLIC_KEY = "PUBLIC_KEY";
    String C_IMPORT_TOKEN = "IMPORT_TOKEN";
    String C_IMPORT_TOKEN_VALID_TO = "IMPORT_TOKEN_VALID_TO";
    String C_PRIVATE_WRAPPING_KEY = "PRIVATE_WRAPPING_KEY";
    String C_KMS_KEY = "KMS_KEY ";

    /* ================================================================
     * Cross-domain reference columns
     * ================================================================ */
    String C_SCHOOL_LEVEL = "LEVEL ";
    String C_STUDENT = "STUDENT ";
    String C_SCHOOL_CLASS = "SCHOOL_CLASS ";
    String C_TEACHING_GROUP = "TEACHING_GROUP";
    String C_TEACHING_REQUIREMENT = "TEACHING_REQUIREMENT";
    String C_ENROLLMENT = "ENROLLMENT ";
    String C_TIME_TABLE = "TIME_TABLE ";
    String C_TIMETABLE_PLAN_RUN = "TIMETABLE_PLAN_RUN";
    String C_PLAN_CLIENT_REF = "PLAN_CLIENT_REF";
    String C_PLAN_JOB_ID = "PLAN_JOB_ID";
    String C_PLAN_STATUS = "PLAN_STATUS";
    String C_PLAN_RESULT_STATUS = "PLAN_RESULT_STATUS";
    String C_PLAN_MESSAGE = "PLAN_MESSAGE";
    String C_GENERATED_TIMETABLE_COUNT = "GENERATED_TIMETABLE_COUNT";
    String C_PLAN_APPLIED_AT = "PLAN_APPLIED_AT";
    String C_PLAN_STARTED_AT = "PLAN_STARTED_AT";
    String C_PLAN_FINISHED_AT = "PLAN_FINISHED_AT";
    String C_PLAN_PROGRESS_JSON = "PLAN_PROGRESS_JSON";
    String C_PLAN_METRICS_JSON = "PLAN_METRICS_JSON";
    String C_PLAN_OBJECTIVE = "PLAN_OBJECTIVE";
    String C_PLAN_RESULT_AVAILABLE = "PLAN_RESULT_AVAILABLE";
    String C_PLAN_PROFILE = "PLAN_PROFILE";
    String C_PLAN_MODE = "PLAN_MODE";
    String C_PLAN_PARENT_RUN_ID = "PLAN_PARENT_RUN_ID";
    String C_PLAN_SCENARIO_ID = "PLAN_SCENARIO_ID";
    String C_PLAN_MAX_TIME_SECONDS = "PLAN_MAX_TIME_SECONDS";
    String C_PLAN_GENERATION_LEVEL = "PLAN_GENERATION_LEVEL";
    String C_PLAN_UNLIMITED_TIME = "PLAN_UNLIMITED_TIME";
    String C_PLAN_REPRODUCIBLE = "PLAN_REPRODUCIBLE";
    String C_PLAN_UNPLANNED_JSON = "PLAN_UNPLANNED_JSON";
    String C_QUALITY_JSON = "QUALITY_JSON";
    String C_TIMETABLE_ID = "TIMETABLE_ID";
    String C_PREVIOUS_PUBLICATION_ID = "PREVIOUS_PUBLICATION_ID";
    String C_PUBLISHED_AT = "PUBLISHED_AT";
    String C_PUBLISHED_BY = "PUBLISHED_BY";
    String C_SNAPSHOT_JSON = "SNAPSHOT_JSON";
    String C_DIFF_JSON = "DIFF_JSON";
    String C_SUBJECT = "SUBJECT ";
    String C_TEACHER = "TEACHER ";
    String C_ROOM = "ROOM ";
    String C_EXPECTED_HEADCOUNT = "EXPECTED_HEADCOUNT";
    String C_SESSIONS_PER_WEEK = "SESSIONS_PER_WEEK";
    String C_SESSION_DURATION_MINUTES = "SESSION_DURATION_MINUTES";
    String C_CONSECUTIVE_SLOTS = "CONSECUTIVE_SLOTS";
    String C_PREFERRED_PERIOD = "PREFERRED_PERIOD";
    String C_TEACHER_PLANNING_PROFILE = "TEACHER_PLANNING_PROFILE";
    String C_TEACHER_CODE = "TEACHER_CODE";
    String C_WORKING = "WORKING";
    String C_TIME_RULE_TYPE = "TIME_RULE_TYPE";
    String C_PREFERENCE_WEIGHT = "PREFERENCE_WEIGHT";
    String C_MAX_WEEKLY_MINUTES = "MAX_WEEKLY_MINUTES";
    String C_MAX_DAILY_MINUTES = "MAX_DAILY_MINUTES";
    String C_MAX_DAYS_PER_WEEK = "MAX_DAYS_PER_WEEK";
    String C_MAX_CONSECUTIVE_SESSIONS = "MAX_CONSECUTIVE_SESSIONS";
    String C_MAX_SESSIONS_PER_DAY = "MAX_SESSIONS_PER_DAY";
    String C_REQUIRED_ROOM_TYPE = "REQUIRED_ROOM_TYPE";
    String C_REQUIRED_EQUIPMENT_CODE = "REQUIRED_EQUIPMENT_CODE";
    String C_BUDGET = "BUDGET ";
    String C_PROJECT = "PROJECT ";
    String C_MESSAGE = "MESSAGE ";
    String C_QUESTION = "QUESTION ";
    String C_SURVEY = "SURVEY ";
    String C_STAFF = "STAFF ";
    String C_EVENT = "EVENT ";
    String C_EVENT_CLASS_CODE = "EVENT_CLASS_CODE";
    String C_EVENT_ROOM_CODE = "EVENT_ROOM_CODE";
    String C_MAX_DAILY_ASSESSMENTS = "MAX_DAILY_ASSESSMENTS";

    /* ================================================================
     * Core fields
     * ================================================================ */
    String C_START_DATE = "START_DATE";
    String C_END_DATE = "END_DATE";
    String C_ACTIVE = "ACTIVE";
    String C_NAME = "NAME";
    String C_CODE = "CODE";
    String C_TYPE = "TYPE";
    String C_CYCLE = "CYCLE";
    String C_ORDER_INDEX = "ORDER_INDEX";
    String C_SECTION = "SECTION";
    String C_MAX_STUDENTS = "MAX_STUDENTS";
    String C_FIRST_NAME = "FIRST_NAME";
    String C_LAST_NAME = "LAST_NAME";
    String C_BIRTH_DATE = "BIRTH_DATE";
    String C_EMAIL = "EMAIL";
    String C_PHONE = "PHONE";
    String C_ENROLLMENT_DATE = "ENROLLMENT_DATE";
    String C_SPECIALIZATION = "SPECIALIZATION";
    String C_QUALIFICATION = "QUALIFICATION";
    String C_HIRE_DATE = "HIRE_DATE";
    String C_ROLE = "ROLE";
    String C_DEPARTMENT = "DEPARTMENT";
    String C_QUALIFICATIONS = "QUALIFICATIONS";
    String C_CONTRACT_TYPE = "CONTRACT_TYPE";
    String C_WORKLOAD = "WORKLOAD";
    String C_REMAINING_LEAVE_DAYS = "REMAINING_LEAVE_DAYS";
    String C_TRAINING = "TRAINING";
    String C_WEEKLY_HOURS = "WEEKLY_HOURS";
    String C_COEFFICIENT = "COEFFICIENT";
    String C_CATEGORY = "CATEGORY";
    String C_REGISTRATION_DATE = "REGISTRATION_DATE";
    String C_CONTACT_PHONE = "CONTACT_PHONE";
    String C_CONTACT_EMAIL = "CONTACT_EMAIL";
    String C_ADDRESS = "ADDRESS";
    String C_EMERGENCY_CONTACT = "EMERGENCY_CONTACT";
    String C_MEDICAL_INFO = "MEDICAL_INFO";
    String C_PREVIOUS_SCHOOL = "PREVIOUS_SCHOOL";
    String C_PREVIOUS_CLASS = "PREVIOUS_CLASS";
    String C_COHORT = "COHORT";
    String C_SOURCE = "SOURCE";
    String C_CAMPAIGN = "CAMPAIGN";
    String C_INQUIRY_DATE = "INQUIRY_DATE";
    String C_ADMISSION_STAGE = "ADMISSION_STAGE";
    String C_PROSPECT_ID = "PROSPECT_ID";
    String C_FROM_STAGE = "FROM_STAGE";
    String C_TO_STAGE = "TO_STAGE";
    String C_CHANGED_AT = "CHANGED_AT";
    String C_CHANGED_BY = "CHANGED_BY";
    String C_APPLICANT_NAME = "APPLICANT_NAME";
    String C_CONTACT_PREFERENCE = "CONTACT_PREFERENCE";
    String C_CONTACT_CONSENT = "CONTACT_CONSENT";
    String C_CONSENT_DATE = "CONSENT_DATE";
    String C_IS_REPEATING = "IS_REPEATING";
    String C_ASSIGNMENT_DATE = "ASSIGNMENT_DATE";
    String C_TITLE = "TITLE";
    String C_OWNER = "OWNER";
    String C_LOCATION = "LOCATION";
    String C_DAY_OF_WEEK = "DAY_OF_WEEK";
    String C_START_TIME = "START_TIME";
    String C_END_TIME = "END_TIME";
    String C_TIME_TABLE_CONFIGURATION = "TIME_TABLE_CONFIGURATION";
    String C_WEEK_PATTERN = "WEEK_PATTERN";
    String C_SLOT_DURATION_MINUTES = "SLOT_DURATION_MINUTES";
    String C_GENERATION_LEVEL = "GENERATION_LEVEL";
    String C_GENERATION_REPRODUCIBLE = "GENERATION_REPRODUCIBLE";
    String C_BREAK_TYPE = "BREAK_TYPE";
    String C_DAY_SCHEDULE = "DAY_SCHEDULE";
    String C_CALENDAR_EXCEPTION_TYPE = "CALENDAR_EXCEPTION_TYPE";
    String C_EXCEPTION_DATE = "EXCEPTION_DATE";
    String C_SLOT_ID = "SLOT_ID";
    String C_REPLACEMENT_DATE = "REPLACEMENT_DATE";
    String C_PLAN_TASK_ID = "PLAN_TASK_ID";
    String C_SLOT_LOCKED = "SLOT_LOCKED";
    String C_SLOT_LOCKED_BY = "SLOT_LOCKED_BY";
    String C_SLOT_LOCKED_AT = "SLOT_LOCKED_AT";
    String C_SLOT_SOURCE = "SLOT_SOURCE";
    String C_PREVIOUS_TEACHER = "PREVIOUS_TEACHER";
    String C_NEW_TEACHER = "NEW_TEACHER";
    String C_PREVIOUS_ROOM = "PREVIOUS_ROOM";
    String C_NEW_ROOM = "NEW_ROOM";
    String C_REQUESTED_BY = "REQUESTED_BY";
    String C_REQUESTED_AT = "REQUESTED_AT";
    String C_REVIEWED_BY = "REVIEWED_BY";
    String C_REVIEWED_AT = "REVIEWED_AT";
    String C_REVIEW_COMMENT = "REVIEW_COMMENT";
    String C_REASON = "REASON";
    String C_COVER_WORK = "COVER_WORK";
    String C_CHANGE_TYPE = "CHANGE_TYPE";
    String C_HAS_PROJECTOR = "HAS_PROJECTOR";
    String C_HAS_WHITEBOARD = "HAS_WHITEBOARD";
    String C_HAS_WIFI = "HAS_WIFI";
    String C_ACCESSIBLE = "ACCESSIBLE";
    String C_REQUIRES_ACCESSIBLE_ROOM = "REQUIRES_ACCESSIBLE_ROOM";
    String C_HOME_ROOM = "HOME_ROOM";
    String C_EQUIPMENT = "EQUIPMENT";
    String C_SUB_CATEGORY = "SUB_CATEGORY";
    String C_ACQUISITION_DATE = "ACQUISITION_DATE";
    String C_LIFETIME_YEARS = "LIFETIME_YEARS";
    String C_PURCHASE_COST = "PURCHASE_COST";
    String C_SUPPLIER = "SUPPLIER";
    String C_SERIAL_NUMBER = "SERIAL_NUMBER";
    String C_RESPONSIBLE = "RESPONSIBLE";
    String C_ASSIGNED_TO = "ASSIGNED_TO";
    String C_AMOUNT = "AMOUNT";
    String C_PAYMENT_DATE = "PAYMENT_DATE";
    String C_PAYMENT_METHOD = "PAYMENT_METHOD";
    String C_REFERENCE = "REFERENCE";
    String C_BUDGET_YEAR = "BUDGET_YEAR";
    String C_PLANNED_AMOUNT = "PLANNED_AMOUNT";
    String C_ACTUAL_AMOUNT = "ACTUAL_AMOUNT";
    String C_ALLOCATION_TYPE = "ALLOCATION_TYPE";
    String C_TARGET = "TARGET ";
    String C_TARGET_NAME = "TARGET_NAME";
    String C_ALLOCATED_AMOUNT = "ALLOCATED_AMOUNT";
    String C_PERCENTAGE = "PERCENTAGE";
    String C_PROGRESS = "PROGRESS";
    String C_DUE_DATE = "DUE_DATE";
    String C_COMPLETED = "COMPLETED";
    String C_UNIT = "UNIT";
    String C_CURRENT_VALUE = "CURRENT_VALUE";
    String C_TARGET_VALUE = "TARGET_VALUE";
    String C_ALERT_THRESHOLD = "ALERT_THRESHOLD";
    String C_CALCULATION_FREQUENCY = "CALCULATION_FREQUENCY";
    String C_LAST_CALCULATED = "LAST_CALCULATED";
    String C_FORMULA = "FORMULA";
    String C_POPULATION = "POPULATION";
    String C_EXCLUSIONS = "EXCLUSIONS";
    String C_DEFINITION_OWNER = "DEFINITION_OWNER";
    String C_DEFINITION_SOURCE = "DEFINITION_SOURCE";
    String C_WIDGET_TYPE = "WIDGET_TYPE";
    String C_PARAMETERS = "PARAMETERS";
    String C_SCHEDULE = "SCHEDULE";
    String C_LAST_GENERATED_AT = "LAST_GENERATED_AT";
    String C_LAST_GENERATED_BY = "LAST_GENERATED_BY";
    String C_TOTAL_RESPONSES = "TOTAL_RESPONSES";
    String C_TEXT = "TEXT";
    String C_OPTION = "OPTION";
    String C_REQUIRED = "REQUIRED";
    String C_RESPONDENT_PROFILE = "RESPONDENT_PROFILE";
    String C_RESPONDENT = "RESPONDENT ";
    String C_VALUE = "VALUE";
    String C_SUBMITTED_AT = "SUBMITTED_AT";
    String C_CONTENT = "CONTENT";
    String C_SENDER = "SENDER";
    String C_SEND_DATE = "SEND_DATE";
    String C_EXPIRY_DATE = "EXPIRY_DATE";
    String C_PRIORITY = "PRIORITY";
    String C_TARGET_PROFILE = "TARGET_PROFILE";
    String C_TARGET_LEVEL = "TARGET_LEVEL";
    String C_TARGET_CLASS = "TARGET_CLASS";
    String C_TOTAL_RECIPIENTS = "TOTAL_RECIPIENTS";
    String C_READ_COUNT = "READ_COUNT";
    String C_ATTACHMENT_URL = "ATTACHMENT_URL";
    String C_RECIPIENT_NAME = "RECIPIENT_NAME";
    String C_RECIPIENT_PROFILE = "RECIPIENT_PROFILE";
    String C_READ = "READ";
    String C_READ_DATE = "READ_DATE";
    String C_SITE_NAME = "SITE_NAME";
    String C_SITE_SHORT_NAME = "SITE_SHORT_NAME";
    String C_SITE_ID = "SITE_ID";
    String C_CLOSED_DATE = "CLOSED_DATE";
    String C_DEFAULT_LANGUAGE = "DEFAULT_LANGUAGE";
    String C_TIMEZONE = "TIMEZONE";
    String C_DATE_FORMAT = "DATE_FORMAT";
    String C_NUMERAL_SYSTEM = "NUMERAL_SYSTEM";
    String C_TIME_FORMAT = "TIME_FORMAT";
    String C_MAINTENANCE_MODE = "MAINTENANCE_MODE";
    String C_MAINTENANCE_MESSAGE = "MAINTENANCE_MESSAGE";
    String C_LOGO_URL = "LOGO_URL";
    String C_FAVICON_URL = "FAVICON_URL";
    String C_PRIMARY_COLOR = "PRIMARY_COLOR";
    String C_SECONDARY_COLOR = "SECONDARY_COLOR";
    String C_LOGIN_BACKGROUND_IMAGE = "LOGIN_BACKGROUND_IMAGE";
    String C_SHOW_POWERED_BY = "SHOW_POWERED_BY";
    String C_EMAIL_NOTIFICATIONS = "EMAIL_NOTIFICATIONS";
    String C_PUSH_NOTIFICATIONS = "PUSH_NOTIFICATIONS";
    String C_SMS_NOTIFICATIONS = "SMS_NOTIFICATIONS";
    String C_NOTIFICATION_LEVEL = "NOTIFICATION_LEVEL";
    String C_EMAIL_SENDER = "EMAIL_SENDER";
    String C_EMAIL_REPLY_TO = "EMAIL_REPLY_TO";
    String C_SMS_PROVIDER = "SMS_PROVIDER";
    String C_SMS_API_KEY = "SMS_API_KEY";
    String C_SESSION_TIMEOUT_MINUTES = "SESSION_TIMEOUT_MINUTES";
    String C_MAX_LOGIN_ATTEMPTS = "MAX_LOGIN_ATTEMPTS";
    String C_TWO_FACTOR_AUTH_REQUIRED = "TWO_FACTOR_AUTH_REQUIRED";
    String C_PASSWORD_POLICY = "PASSWORD_POLICY";
    String C_PASSWORD_MIN_LENGTH = "PASSWORD_MIN_LENGTH";
    String C_REQUIRE_SPECIAL_CHAR = "REQUIRE_SPECIAL_CHAR";
    String C_REQUIRE_NUMBER = "REQUIRE_NUMBER";
    String C_REQUIRE_UPPERCASE = "REQUIRE_UPPERCASE";
    String C_LOCKOUT_DURATION_MINUTES = "LOCKOUT_DURATION_MINUTES";
    String C_API_KEY = "API_KEY";
    String C_API_SECRET = "API_SECRET";
    String C_WEBHOOK_URL = "WEBHOOK_URL";
    String C_EXTERNAL_SYSTEM = "EXTERNAL_SYSTEM";
    String C_SYNC_ENABLED = "SYNC_ENABLED";
    String C_SYNC_FREQUENCY = "SYNC_FREQUENCY";
    String C_SYNC_ENDPOINT = "SYNC_ENDPOINT";
    String C_ALLOW_PUBLIC_API = "ALLOW_PUBLIC_API";
    String C_DEFAULT_REPORT_FORMAT = "DEFAULT_REPORT_FORMAT";
    String C_DEFAULT_TEMPLATE = "DEFAULT_TEMPLATE";
    String C_AUTO_GENERATE_REPORTS = "AUTO_GENERATE_REPORTS";
    String C_REPORT_FOOTER = "REPORT_FOOTER";
    String C_INCLUDE_SCHOOL_LOGO_IN_REPORT = "INCLUDE_SCHOOL_LOGO_IN_REPORT";
    String C_REPORT_WATERMARK = "REPORT_WATERMARK";
    String C_DEFAULT_THEME = "DEFAULT_THEME";
    String C_COMPACT_LAYOUT = "COMPACT_LAYOUT";
    String C_SHOW_TIPS = "SHOW_TIPS";
    String C_MENU_COLLAPSE_MODE = "MENU_COLLAPSE_MODE";
    String C_DEBUG_MODE = "DEBUG_MODE";
    String C_LOG_LEVEL = "LOG_LEVEL";
    String C_ENABLE_AUDIT_TRAIL = "ENABLE_AUDIT_TRAIL";
    String C_DATA_RETENTION_DAYS = "DATA_RETENTION_DAYS";
    String C_BACKUP_SCHEDULE = "BACKUP_SCHEDULE";
    String C_SYSTEM_EMAIL = "SYSTEM_EMAIL";
    String C_ENABLE_CACHING = "ENABLE_CACHING";
    String C_EXTRA_SETTINGS = "EXTRA_SETTINGS";
    String C_ALL_DAY = "ALL_DAY";
    String C_COLOR = "COLOR";
    String C_PARTICIPANT = "PARTICIPANT";
    String C_REMINDER = "REMINDER";
    String C_DOCUMENT_URL = "DOCUMENT_URL";
    String C_CREATED_BY = "CREATED_BY";
    String C_RECIPIENT = "RECIPIENT";
    String C_FORMAT = "FORMAT";
    String C_FLOOR = "FLOOR";
    String C_BUILDING = "BUILDING";
    String C_CAPACITY = "CAPACITY";
    String C_NOTES = "NOTES";
    String C_REPORT = "REPORT ";

    /* ================================================================
     * Compliance domain
     * ================================================================ */
    String C_USER = "USER ";
    String C_USER_NAME = "USER_NAME";
    String C_USER_AGENT = "USER_AGENT";
    String C_RESULT = "RESULT";
    String C_DETAILS = "DETAILS";
    String C_ASSESSMENT_DATE = "ASSESSMENT_DATE";
    String C_NEXT_ASSESSMENT_DATE = "NEXT_ASSESSMENT_DATE";
    String C_SEVERITY = "SEVERITY";
    String C_REPORTED_DATE = "REPORTED_DATE";
    String C_RESOLVED_DATE = "RESOLVED_DATE";
    String C_REPORTED_BY = "REPORTED_BY";
    String C_RESOLUTION_NOTES = "RESOLUTION_NOTES";
    String C_DATA_CATEGORY = "DATA_CATEGORY";
    String C_RETENTION_YEARS = "RETENTION_YEARS";
    String C_AUTO_PURGE = "AUTO_PURGE";
    String C_EFFECTIVE_DATE = "EFFECTIVE_DATE";
    String C_RISK_LEVEL = "RISK_LEVEL";
    String C_REVIEW_DATE = "REVIEW_DATE";
    String C_MITIGATION_PLAN = "MITIGATION_PLAN";
    String C_SCHOOL_YEAR = "SCHOOL_YEAR";
    String C_MIN_AGE = "MIN_AGE";
    String C_MAX_AGE = "MAX_AGE";
    String C_START_GRADE = "START_GRADE";
    String C_END_GRADE = "END_GRADE";
    String C_COLOR_CODE = "COLOR_CODE";
    String C_ICON = "ICON";
    String C_ACADEMIC_PERIOD = "ACADEMIC_PERIOD";

    /* ================================================================
     * Institution profile — identity / address / contact / leadership
     * ================================================================ */
    String C_FUNDING_TYPE = "FUNDING_TYPE";
    String C_LEGAL_FORM = "LEGAL_FORM";
    String C_REGISTRATION_NUMBER = "REGISTRATION_NUMBER";
    String C_TAX_IDENTIFIER = "TAX_IDENTIFIER";
    String C_ACCREDITATION_BODY = "ACCREDITATION_BODY";
    String C_CAMPUS_NAME = "CAMPUS_NAME";
    String C_LATITUDE = "LATITUDE";
    String C_LONGITUDE = "LONGITUDE";
    String C_FAX = "FAX";
    String C_EMAIL_ALT = "EMAIL_ALT";
    String C_FACEBOOK_URL = "FACEBOOK_URL";
    String C_TWITTER_URL = "TWITTER_URL";
    String C_LINKEDIN_URL = "LINKEDIN_URL";
    String C_INSTAGRAM_URL = "INSTAGRAM_URL";
    String C_VICE_PRINCIPAL_EMAIL = "VICE_PRINCIPAL_EMAIL";
    String C_VICE_PRINCIPAL_PHONE = "VICE_PRINCIPAL_PHONE";
    String C_ACADEMIC_DIRECTOR_NAME = "ACADEMIC_DIRECTOR_NAME";
    String C_TEACHER_COUNT = "TEACHER_COUNT";
    String C_STAFF_COUNT = "STAFF_COUNT";
    String C_MAX_STUDENT_CAPACITY = "MAX_STUDENT_CAPACITY";
    String C_OPENING_HOURS = "OPENING_HOURS";
    String C_LEGAL_NAME = "LEGAL_NAME";
    String C_DISPLAY_NAME = "DISPLAY_NAME";
    String C_SHORT_NAME = "SHORT_NAME";
    String C_INSTITUTION_CODE = "INSTITUTION_CODE";
    String C_INSTITUTION_TYPE = "INSTITUTION_TYPE";
    String C_FOUNDED_YEAR = "FOUNDED_YEAR";
    String C_ADDRESS_LINE1 = "ADDRESS_LINE1";
    String C_ADDRESS_LINE2 = "ADDRESS_LINE2";
    String C_CITY = "CITY";
    String C_STATE = "STATE";
    String C_POSTAL_CODE = "POSTAL_CODE";
    String C_COUNTRY = "COUNTRY";
    String C_PHONE_ALT = "PHONE_ALT";
    String C_WEBSITE = "WEBSITE";
    String C_PRINCIPAL_NAME = "PRINCIPAL_NAME";
    String C_PRINCIPAL_EMAIL = "PRINCIPAL_EMAIL";
    String C_PRINCIPAL_PHONE = "PRINCIPAL_PHONE";
    String C_VICE_PRINCIPAL_NAME = "VICE_PRINCIPAL_NAME";
    String C_ACADEMIC_SCHOOL_LEVELS = "ACADEMIC_SCHOOL_LEVELS";
    String C_STUDENT_COUNT = "STUDENT_COUNT";
    String C_CURRENT_SCHOOL_YEAR_CODE = "CURRENT_SCHOOL_YEAR_CODE";
    String C_CURRENT_ACADEMIC_PERIOD_CODE = "CURRENT_ACADEMIC_PERIOD_CODE";
    String C_GRADING_SYSTEM = "GRADING_SYSTEM";
    String C_PASSING_GRADE = "PASSING_GRADE";
    String C_MAX_GRADE = "MAX_GRADE";
    String C_ESTABLISHED_DATE = "ESTABLISHED_DATE";
    String C_INSTITUTION_PROFILE = "INSTITUTION_PROFILE";
    String C_INSTITUTION = "INSTITUTION";
    String C_IMAGE_PATH = "IMAGE_PATH";

    /* ================================================================
     * Regulation
     * ================================================================ */
    String C_MODE = "MODE";
    String C_VALUE_TYPE = "VALUE_TYPE";
    String C_SCRIPT_LANGUAGE = "SCRIPT_LANGUAGE";
    String C_SCRIPT = "SCRIPT";
    String C_INPUT_TYPE = "INPUT_TYPE";
    String C_OUTPUT_TYPE = "OUTPUT_TYPE";
    String C_SCRIPT_HASH = "SCRIPT_HASH";
    String C_SCOPE_TYPE = "SCOPE_TYPE";
    String C_SCOPE_REF = "SCOPE_REF";
    String C_EFFECTIVE_FROM = "EFFECTIVE_FROM";
    String C_EFFECTIVE_TO = "EFFECTIVE_TO";
    String C_SERVICE = "SERVICE ";
    String C_QUANTITY = "QUANTITY";
    String C_CURRENCY = "CURRENCY";
    String C_ROUTE_CODE = "ROUTE_CODE";
    String C_TRANSPORT_RESPONSIBLE = "TRANSPORT_RESPONSIBLE";
    String C_PICKUP_LOCATION = "PICKUP_LOCATION";
    String C_DROPOFF_LOCATION = "DROPOFF_LOCATION";
    String C_MENU_CODE = "MENU_CODE";
    String C_MEAL_DATE = "MEAL_DATE";
    String C_MENU_DESCRIPTION = "MENU_DESCRIPTION";
    String C_ALLERGENS = "ALLERGENS";
    String C_PUBLISHED = "PUBLISHED";
    String C_RESERVATION_STATUS = "RESERVATION_STATUS";
    String C_BILLING_ENTRY_TYPE = "BILLING_ENTRY_TYPE";
    String C_TRANSACTION_DATE = "TRANSACTION_DATE";
    String C_PAYMENT_STATUS = "PAYMENT_STATUS";
    String C_PRICE = "PRICE";

    /* ================================================================
     * Budget
     * ================================================================ */
    String C_SUBMITTED_BY = "SUBMITTED_BY ";
    String C_APPROVED_BY = "APPROVED_BY ";
    String C_APPROVED_AT = "APPROVED_AT";
    String C_REJECTION_REASON = "REJECTION_REASON";
    String C_INCURRED_DATE = "INCURRED_DATE";
    String C_POSITION = "POSITION";
    String C_RESOURCE = "RESOURCE ";
    String C_ALLOCATED_AT = "ALLOCATED_AT";

    /* ================================================================
     * Staff — identity
     * ================================================================ */
    String C_GENDER = "GENDER";
    String C_NATIONAL_IDENTIFIER = "NATIONAL_IDENTIFIER ";
    String C_EMERGENCY_CONTACT_NAME = "EMERGENCY_CONTACT_NAME";
    String C_EMERGENCY_CONTACT_PHONE = "EMERGENCY_CONTACT_PHONE";

    /* ================================================================
     * Staff — professional assignment
     * ================================================================ */
    String C_STAFF_CATEGORY = "STAFF_CATEGORY";
    String C_JOB_TITLE = "JOB_TITLE";
    String C_GRADE = "GRADE";
    String C_SITE = "SITE";
    String C_SITE_SCOPE_KEY = "SITE_SCOPE_KEY";
    String C_MANAGER = "MANAGER ";

    /* ================================================================
     * Staff — contract / HR
     * ================================================================ */
    String C_CONTRACT_START_DATE = "CONTRACT_START_DATE";
    String C_CONTRACT_END_DATE = "CONTRACT_END_DATE";
    String C_PROBATION_END_DATE = "PROBATION_END_DATE";
    String C_FTE = "FTE";
    String C_WORK_SCHEDULE = "WORK_SCHEDULE";

    /* ================================================================
     * Staff — teaching profile
     * ================================================================ */
    String C_MAIN_SUBJECT = "MAIN_SUBJECT";
    String C_LANGUAGE = "LANGUAGE";
    String C_CERTIFICATION = "CERTIFICATION";
    String C_SKILL = "SKILL";
    String C_STAFF_CODE = "STAFF_CODE";

    /* ================================================================
     * File entity shared columns
     * ================================================================ */
    String C_FILE_NAME = "FILE_NAME";
    String C_ORIGINAL_FILE_NAME = "ORIGINAL_FILE_NAME";
    String C_PATH = "PATH";
    String C_EXTENSION = "EXTENSION";
    String C_TAG_OWNER = "TAG_OWNER";
    String STAFF = "STAFF";

    /* ================================================================
     * Student — identity
     * ================================================================ */
    String C_BIRTH_PLACE = "BIRTH_PLACE";
    String C_NATIONALITY = "NATIONALITY";

    /* ================================================================
     * Student — academic record
     * ================================================================ */
    String C_STUDENT_CATEGORY = "STUDENT_CATEGORY";
    String C_ADMISSION_NUMBER = "ADMISSION_NUMBER";

    /* ================================================================
     * Student — learning profile
     * ================================================================ */
    String C_HAS_SPECIAL_NEEDS = "HAS_SPECIAL_NEEDS";
    String C_SPECIAL_NEEDS_DESCRIPTION = "SPECIAL_NEEDS_DESCRIPTION";
    String C_HAS_SCHOLARSHIP = "HAS_SCHOLARSHIP";
    String C_SCHOLARSHIP_REFERENCE = "SCHOLARSHIP_REFERENCE";

    /* ================================================================
     * Student — medical
     * ================================================================ */
    String C_BLOOD_TYPE = "BLOOD_TYPE";
    String C_ALLERGIES = "ALLERGIES";
    String C_MEDICAL_NOTES = "MEDICAL_NOTES";

    /* ================================================================
     * Parent — identity / professional
     * ================================================================ */
    String C_OCCUPATION = "OCCUPATION";
    String C_EMPLOYER = "EMPLOYER";

    /* ================================================================
     * Parent — platform / messaging preferences
     * ================================================================ */
    String C_PREFERRED_LANGUAGE = "PREFERRED_LANGUAGE";
    String C_RECEIVE_EMAIL_NOTIFICATIONS = "RECEIVE_EMAIL_NOTIFICATIONS";
    String C_RECEIVE_SMS_NOTIFICATIONS = "RECEIVE_SMS_NOTIFICATIONS";
    String C_RECEIVE_PUSH_NOTIFICATIONS = "RECEIVE_PUSH_NOTIFICATIONS";

    /* ================================================================
     * Parent — file join column
     * ================================================================ */
    String C_PARENT = "PARENT";
    String PARENT = "PARENT";
    String C_PARENT_CODE = "PARENT_CODE";

    /* ================================================================
     * StudentParentLink — references, situation, and responsibility selections
     * ================================================================ */
    String C_FATHER = "FATHER ";
    String C_MOTHER = "MOTHER ";
    String C_PARENT_SITUATION = "PARENT_SITUATION";

    String C_PARENT_PRIMARY_CONTACT = "PARENT_PRIMARY_CONTACT";
    String C_PARENT_FINANCIAL_RESPONSIBLE = "PARENT_FINANCIAL_RESPONSIBLE";
    String C_PARENT_LEGAL_GUARDIAN = "PARENT_LEGAL_GUARDIAN";
    String C_PARENT_EMERGENCY_CONTACT = "PARENT_EMERGENCY_CONTACT";
    String C_RECURRENCE_RULE = "RECURRENCE_RULE";
    String C_RECURRENCE_END = "RECURRENCE_END";
    String C_CANCELLATION_REASON = "CANCELLATION_REASON";
    String C_VIDEO_CONFERENCE_URL = "VIDEO_CONFERENCE_URL";
    String C_CALENDAR_EVENT = "CALENDAR_EVENT";
    String C_STUDENT_CODE = "STUDENT_CODE";
    String C_SCHOOL_CLASS_CODE = "SCHOOL_CLASS_CODE";
    String C_ATTENDANCE_DATE = "ATTENDANCE_DATE";
    String C_ATTENDANCE_STATUS = "ATTENDANCE_STATUS";
    String C_ARRIVAL_TIME = "ARRIVAL_TIME";
    String C_ATTENDANCE_NOTES = "ATTENDANCE_NOTES";
    String C_RECORDED_BY = "RECORDED_BY";
    String C_HEALTH_EVENT_AT = "HEALTH_EVENT_AT";
    String C_HEALTH_EVENT_CATEGORY = "HEALTH_EVENT_CATEGORY";
    String C_HEALTH_EVENT_STATUS = "HEALTH_EVENT_STATUS";
    String C_GUARDIAN_NOTIFIED = "GUARDIAN_NOTIFIED";
    String C_GUARDIAN_NOTIFIED_AT = "GUARDIAN_NOTIFIED_AT";
    String C_FOLLOW_UP_DATE = "FOLLOW_UP_DATE";
    String C_HANDLED_BY = "HANDLED_BY";
    String C_ABSENCE_THRESHOLD = "ABSENCE_THRESHOLD";
    String C_LATE_THRESHOLD = "LATE_THRESHOLD";
    String C_ABSENCE_ESCALATION_THRESHOLD = "ABSENCE_ESCALATION_THRESHOLD";
    String C_LATE_ESCALATION_THRESHOLD = "LATE_ESCALATION_THRESHOLD";
    String C_WINDOW_DAYS = "WINDOW_DAYS";
    String C_POLICY_REVISION = "POLICY_REVISION";
    String C_POLICY_STATE = "POLICY_STATE";
    String C_POLICY_SUBMITTED_BY = "POLICY_SUBMITTED_BY";
    String C_POLICY_APPROVED_BY = "POLICY_APPROVED_BY";
    String C_CLASS_CODE = "CLASS_CODE";
    String C_FOLLOW_UP_TYPE = "FOLLOW_UP_TYPE";
    String C_PERIOD_START = "PERIOD_START";
    String C_PERIOD_END = "PERIOD_END";
    String C_OCCURRENCE_COUNT = "OCCURRENCE_COUNT";
    String C_FOLLOW_UP_STATUS = "FOLLOW_UP_STATUS";
    String C_RESOLVED_AT = "RESOLVED_AT";
    String C_FOLLOW_UP_ID = "FOLLOW_UP_ID";
    String C_ACTION_AT = "ACTION_AT";
    String C_PERFORMED_BY = "PERFORMED_BY";
    String C_ACTION_TEXT = "ACTION_TEXT";

    /* ================================================================
     * Department / Service
     * ================================================================ */
    String C_RESPONSIBLE_STAFF_CODE = "RESPONSIBLE_STAFF_CODE";
    String C_PARENT_DEPARTMENT = "PARENT_DEPARTMENT";
    String C_DEPARTMENT_TYPE = "DEPARTMENT_TYPE";
    String C_SERVICE_TYPE = "SERVICE_TYPE";
    String C_ORDER = "ORDER";
    String C_KIND = "KIND";
    String C_SCOPE = "SCOPE";
    String C_RECIPIENT_GROUP = "RECIPIENT_GROUP";
    String C_TARGET_GROUP = "TARGET_GROUP";

    /* ================================================================
     * Pedagogical review
     * ================================================================ */
    String C_GRADING_POLICY_REVISION = "REVISION";
    String C_GRADING_POLICY_STATE = "STATE";
    String C_GRADING_POLICY_SUBMITTED_BY = "SUBMITTED_BY";
    String C_GRADING_POLICY_SUBMITTED_AT = "SUBMITTED_AT";
    String C_GRADING_POLICY_APPROVED_BY = "APPROVED_BY";
    String C_GRADING_POLICY_APPROVED_AT = "APPROVED_AT";
    String C_GRADING_SCALE_MAXIMUM = "SCALE_MAXIMUM";
    String C_GRADING_PASS_THRESHOLD = "PASS_THRESHOLD";
    String C_GRADING_AGGREGATION_METHOD = "AGGREGATION_METHOD";
    String C_PERIOD_CODE = "PERIOD_CODE";
    String C_SCHOOL_LEVEL_CODE = "SCHOOL_LEVEL_CODE";
    String C_SUBJECT_CODE = "SUBJECT_CODE";
    String C_COMPARISON_KEY = "COMPARISON_KEY";
    String C_ASSESSMENT_MAXIMUM_SCORE = "MAXIMUM_SCORE";
    String C_ASSESSMENT_WEIGHT = "WEIGHT";
    String C_GRADING_POLICY_ID = "GRADING_POLICY_ID";
    String C_BENCHMARK_SCORE = "BENCHMARK_SCORE";
    String C_BENCHMARK_SOURCE = "BENCHMARK_SOURCE";
    String C_BENCHMARK_SOURCE_URL = "BENCHMARK_SOURCE_URL";
    String C_BENCHMARK_REFERENCE_DATE = "BENCHMARK_REFERENCE_DATE";
    String C_ASSESSMENT_ID = "ASSESSMENT_ID";
    String C_ASSESSMENT_SCORE = "SCORE";
    String C_BASELINE_PERIOD_CODE = "BASELINE_PERIOD_CODE";
    String C_REEVALUATION_PERIOD_CODE = "REEVALUATION_PERIOD_CODE";
    String C_BASELINE_AVERAGE = "BASELINE_AVERAGE";
    String C_IMPROVEMENT_ACTION_STATUS = "STATUS";
    String C_SUBJECT_TYPE = "SUBJECT_TYPE";
    String C_SUBJECT_REF = "SUBJECT_REF";
    String C_FROM_STATUS = "FROM_STATUS";
    String C_TO_STATUS = "TO_STATUS";
    String C_STATUS_COMMENT = "STATUS_COMMENT";
    String C_FROM_ARRIVAL_TIME = "FROM_ARRIVAL_TIME";
    String C_TO_ARRIVAL_TIME = "TO_ARRIVAL_TIME";
    String C_REQUEST_STATE = "REQUEST_STATE";
    String C_REVIEW_REASON = "REVIEW_REASON";

    // SchemaColumnConstantName — additions
    String C_GROUP_ID = "GROUP_ID";
    String C_GROUP_NAME = "GROUP_NAME";
    String C_ORGANIZATION_NAME = "ORGANIZATION_NAME";
    String C_DATE_OF_BIRTH = "DATE_OF_BIRTH";
    String C_INTENDED_LEVEL = "INTENDED_LEVEL";
    String C_INTAKE = "INTAKE";
    String C_NEXT_FOLLOW_UP_DATE = "NEXT_FOLLOW_UP_DATE";
    String C_LOST_REASON = "LOST_REASON";
    String C_LOST_DATE = "LOST_DATE";
    String C_CONVERTED_STUDENT_ID = "CONVERTED_STUDENT_ID";
    String C_CONVERSION_DATE = "CONVERSION_DATE";
    String C_CONVERTED_ENROLLMENT = "CONVERTED_ENROLLMENT";
    String C_ACTIVITY_TYPE = "ACTIVITY_TYPE";

    String C_OCCURRED_AT = "OCCURRED_AT";
    String C_CONSENT_TYPE = "CONSENT_TYPE";
    String C_GRANTED = "GRANTED";
    String C_CHANNEL = "CHANNEL";
    String C_SOURCE_IP = "SOURCE_IP";
    String C_EXPECTED_SIZE = "EXPECTED_SIZE";
    String C_COORDINATOR_NAME = "COORDINATOR_NAME";
    String C_COORDINATOR_EMAIL = "COORDINATOR_EMAIL";
    String C_COORDINATOR_PHONE = "COORDINATOR_PHONE";
    String C_VISIT_DATE = "VISIT_DATE";
    String C_ALLERGY = "ALLERGY";
}
