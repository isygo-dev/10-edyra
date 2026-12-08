package eu.isygoit.model.schema;

/**
 * The interface Schema table constant name.
 */
public interface SchemaTableConstantName extends ComSchemaTableConstantName {

    /* ================================================================
     * Security / account / KMS
     * ================================================================ */
    String T_ACCOUNT = "T_ACCOUNT";
    String T_PASSWORD_INFO = "T_PASSWORD_INFO";
    String T_ACCESS_TOKEN = "T_ACCESS_TOKEN";
    String T_ACCOUNT_DETAILS = "T_ACCOUNT_DETAILS";
    String T_ROLE_INFO = "T_ROLE_INFO";
    String T_ROLE_INFO_TOOLS = "T_ROLE_INFO_TOOLS";
    String T_PEB_CONFIG = "T_PEB_CONFIG";
    String T_DIGESTER_CONFIG = "T_DIGESTER_CONFIG";
    String T_USER = "T_USER";
    String T_PASSWORD_CONFIG = "T_PASSWORD_CONFIG";
    String T_TOKEN_CONFIG = "T_TOKEN_CONFIG";
    String T_RANDOM_KEY = "T_RANDOM_KEY";
    String T_KMS_CUSTOM_KEY_STORE = "T_KMS_CUSTOM_KEY_STORE";
    String T_KMS_ALIAS = "T_KMS_ALIAS";
    String T_KMS_AUDIT_LOG = "T_KMS_AUDIT_LOG";
    String T_KMS_KEY = "T_KMS_KEY";
    String T_KMS_KEY_GRANT = "T_KMS_KEY_GRANT";
    String T_KMS_KEY_POLICY = "T_KMS_KEY_POLICY";
    String T_KMS_KEY_VERSION = "T_KMS_KEY_VERSION";
    String T_KMS_TAG = "T_KMS_TAG";
    String T_TOKEN_AUDIENCE = "T_TOKEN_AUDIENCE";

    /* ================================================================
     * Pilot domain — core entities
     * ================================================================ */
    String T_SCHOOL_YEAR = "T_SCHOOL_YEAR";
    String T_SCHOOL_LEVEL = "T_SCHOOL_LEVEL";
    String T_SCHOOL_CLASS = "T_SCHOOL_CLASS";
    String T_STUDENT = "T_STUDENT";
    String T_TEACHER = "T_TEACHER";
    String T_STAFF = "T_STAFF";
    String T_SUBJECT = "T_SUBJECT";
    String T_ENROLLMENT = "T_ENROLLMENT";
    String T_ASSIGNMENT = "T_ASSIGNMENT";
    String T_ACADEMIC_PERIOD = "T_ACADEMIC_PERIOD";
    String T_ACADEMIC_GRADING_POLICY = "T_ACADEMIC_GRADING_POLICY";
    String T_PEDAGOGICAL_ASSESSMENT = "T_PEDAGOGICAL_ASSESSMENT";
    String T_PEDAGOGICAL_ASSESSMENT_POPULATION = "T_PEDAGOGICAL_ASSESSMENT_POPULATION";
    String T_ACADEMIC_ASSESSMENT_RESULT = "T_ACADEMIC_ASSESSMENT_RESULT";
    String T_PEDAGOGICAL_IMPROVEMENT_ACTION = "T_PEDAGOGICAL_IMPROVEMENT_ACTION";
    String T_TIME_TABLE = "T_TIME_TABLE";
    String T_TIME_TABLE_PLAN_RUN = "T_TIME_TABLE_PLAN_RUN";
    String T_TIME_TABLE_PUBLICATION = "T_TIME_TABLE_PUBLICATION";
    String T_TIME_TABLE_SLOT = "T_TIME_TABLE_SLOT";
    String T_TIME_TABLE_CONFIGURATION = "T_TIME_TABLE_CONFIGURATION";
    String T_TIME_TABLE_DAY_SCHEDULE = "T_TIME_TABLE_DAY_SCHEDULE";
    String T_TIME_TABLE_BREAKS = "T_TIME_TABLE_BREAKS";
    String T_SCHOOL_CALENDAR_EXCEPTION = "T_SCHOOL_CALENDAR_EXCEPTION";
    String T_TEACHING_GROUP = "T_TEACHING_GROUP";
    String T_TEACHING_GROUP_CLASSES = "T_TEACHING_GROUP_CLASSES";
    String T_TEACHING_GROUP_STUDENTS = "T_TEACHING_GROUP_STUDENTS";
    String T_TEACHING_REQUIREMENT = "T_TEACHING_REQUIREMENT";
    String T_TEACHING_REQUIREMENT_EQUIPMENT = "T_TEACHING_REQUIREMENT_EQUIPMENT";
    String T_TEACHING_REQUIREMENT_TEACHERS = "T_TEACHING_REQUIREMENT_TEACHERS";
    String T_TEACHER_PLANNING_PROFILE = "T_TEACHER_PLANNING_PROFILE";
    String T_TEACHER_PLANNING_WORKING_DAYS = "T_TEACHER_PLANNING_WORKING_DAYS";
    String T_TEACHER_PLANNING_WEEKLY_RULES = "T_TEACHER_PLANNING_WEEKLY_RULES";
    String T_TEACHER_PLANNING_DATED_UNAVAILABILITIES = "T_TEACHER_PLANNING_DATED_UNAVAILABILITIES";
    String T_TEACHER_ABSENCE_REQUEST = "T_TEACHER_ABSENCE_REQUEST";
    String T_TIME_TABLE_REPLACEMENT_REQUEST = "T_TIME_TABLE_REPLACEMENT_REQUEST";
    String T_TIME_TABLE_CHANGE_HISTORY = "T_TIME_TABLE_CHANGE_HISTORY";
    String T_ROOM = "T_ROOM";
    String T_SCHOOL_SITE = "T_SCHOOL_SITE";
    String T_RESOURCE = "T_RESOURCE";
    String T_PAYMENT = "T_PAYMENT";
    String T_BUDGET = "T_BUDGET";
    String T_BUDGET_LINE_ITEM = "T_BUDGET_LINE_ITEM";
    String T_BUDGET_ALLOCATION = "T_BUDGET_ALLOCATION";
    String T_PROJECT = "T_PROJECT";
    String T_MILESTONE = "T_MILESTONE";
    String T_KPI = "T_KPI";
    String T_REPORT = "T_REPORT";
    String T_SURVEY = "T_SURVEY";
    String T_SURVEY_QUESTION = "T_SURVEY_QUESTION";
    String T_SURVEY_ANSWER = "T_SURVEY_ANSWER";
    String T_SURVEY_TARGET_PROFILES = "T_SURVEY_TARGET_PROFILES";
    String T_SURVEY_QUESTION_OPTIONS = "T_SURVEY_QUESTION_OPTIONS";
    String T_MESSAGE = "T_MESSAGE";
    String T_RECEIPT = "T_RECEIPT";
    String T_REGULATION = "T_REGULATION";
    String T_SETTINGS = "T_SETTINGS";
    String T_CALENDAR_EVENT = "T_CALENDAR_EVENT";
    String T_STUDENT_ATTENDANCE = "T_STUDENT_ATTENDANCE";
    String T_STUDENT_HEALTH_EVENT = "T_STUDENT_HEALTH_EVENT";
    String T_ATTENDANCE_FOLLOW_UP_POLICY = "T_ATTENDANCE_FOLLOW_UP_POLICY";
    String T_WELLBEING_FOLLOW_UP = "T_WELLBEING_FOLLOW_UP";
    String T_WELLBEING_FOLLOW_UP_ACTION = "T_WELLBEING_FOLLOW_UP_ACTION";
    String T_STUDENT_TRANSPORT_ASSIGNMENT = "T_STUDENT_TRANSPORT_ASSIGNMENT";
    String T_CANTEEN_MENU = "T_CANTEEN_MENU";
    String T_CANTEEN_RESERVATION = "T_CANTEEN_RESERVATION";
    String T_CANTEEN_BILLING_ENTRY = "T_CANTEEN_BILLING_ENTRY";
    String T_ADMISSION_PROSPECT = "T_ADMISSION_PROSPECT";
    String T_ADMISSION_STAGE_EVENT = "T_ADMISSION_STAGE_EVENT";

    /* ================================================================
     * Collection / join tables
     * ================================================================ */
    String T_TEACHER_QUALIFICATIONS = "T_TEACHER_QUALIFICATIONS";
    String T_ROOM_EQUIPMENT = "T_ROOM_EQUIPMENT";
    String T_ROOM_AVAILABILITY = "T_ROOM_AVAILABILITY";
    String T_ROOM_CLOSED_DATES = "T_ROOM_CLOSED_DATES";
    String T_ROOM_SCHOOL_YEAR_CLOSED_DATES = "T_ROOM_SCHOOL_YEAR_CLOSED_DATES";
    String T_REPORT_RECIPIENTS = "T_REPORT_RECIPIENTS";
    String T_MESSAGE_TARGET_PROFILES = "T_MESSAGE_TARGET_PROFILES";
    String T_MESSAGE_TARGET_LEVELS = "T_MESSAGE_TARGET_LEVELS";
    String T_MESSAGE_TARGET_CLASSES = "T_MESSAGE_TARGET_CLASSES";
    String T_MESSAGE_ATTACHMENTS = "T_MESSAGE_ATTACHMENTS";
    String T_CALENDAR_EVENT_PARTICIPANTS = "T_CALENDAR_EVENT_PARTICIPANTS";
    String T_CALENDAR_EVENT_REMINDERS = "T_CALENDAR_EVENT_REMINDERS";
    String T_CALENDAR_EVENT_DOCUMENTS = "T_CALENDAR_EVENT_DOCUMENTS";

    /* ================================================================
     * Compliance
     * ================================================================ */
    String T_AUDIT_LOG = "T_AUDIT_LOG";
    String T_COMPLIANCE = "T_COMPLIANCE";
    String T_INCIDENT = "T_INCIDENT";
    String T_RETENTION_POLICY = "T_RETENTION_POLICY";
    String T_RISK_ASSESSMENT = "T_RISK_ASSESSMENT";

    /* ================================================================
     * Linked files
     * ================================================================ */
    String T_SCHOOL_YEAR_LINKED_FILE = "T_SCHOOL_YEAR_LINKED_FILE";
    String T_SCHOOL_LEVEL_LINKED_FILE = "T_SCHOOL_LEVEL_LINKED_FILE";
    String T_ACADEMIC_PERIOD_LINKED_FILE = "T_ACADEMIC_PERIOD_LINKED_FILE";
    String T_BUDGET_ALLOCATION_LINKED_FILE = "T_BUDGET_ALLOCATION_LINKED_FILE";
    String T_BUDGET_LINKED_FILE = "T_BUDGET_LINKED_FILE";
    String T_BUDGET_LINE_LINKED_FILE = "T_BUDGET_LINE_LINKED_FILE";

    /* ================================================================
     * Institution family
     * ================================================================ */
    String T_INSTITUTION_PROFILE = "T_INSTITUTION_PROFILE";
    String T_INSTITUTION = "T_INSTITUTION";
    String T_INSTITUTION_FILE = "T_INSTITUTION_FILE";
    String T_INSTITUTION_FILE_TAGS = "T_INSTITUTION_FILE_TAGS";
    String T_INSTITUTION_LINKED_FILE = "T_INSTITUTION_LINKED_FILE";

    /* ================================================================
     * Staff family
     * ================================================================ */
    String T_STAFF_FILE = "T_STAFF_FILE";
    String T_STAFF_FILE_TAGS = "T_STAFF_FILE_TAGS";
    String T_STAFF_LINKED_FILE = "T_STAFF_LINKED_FILE";

    /* ================================================================
     * Staff element / join collections
     * ================================================================ */
    String T_STAFF_TRAININGS = "T_STAFF_TRAININGS";
    String T_STAFF_LANGUAGES = "T_STAFF_LANGUAGES";
    String T_STAFF_CERTIFICATIONS = "T_STAFF_CERTIFICATIONS";
    String T_STAFF_SKILLS = "T_STAFF_SKILLS";

    /* ================================================================
     * Teacher ↔ Subject
     * ================================================================ */
    String T_TEACHER_SECONDARY_SUBJECTS = "T_TEACHER_SECONDARY_SUBJECTS";
    String T_TEACHER_TEACHING_LEVELS = "T_TEACHER_TEACHING_LEVELS";

    /* ================================================================
     * Student family
     * ================================================================ */
    String T_STUDENT_FILE = "T_STUDENT_FILE";
    String T_STUDENT_FILE_TAGS = "T_STUDENT_FILE_TAGS";
    String T_STUDENT_LINKED_FILE = "T_STUDENT_LINKED_FILE";

    /* ================================================================
     * Student element collections & join tables
     * ================================================================ */
    String T_STUDENT_LANGUAGES = "T_STUDENT_LANGUAGES";
    String T_STUDENT_LEVELS = "T_STUDENT_LEVELS";
    String T_STUDENT_CLASSES = "T_STUDENT_CLASSES";
    String T_STUDENT_INCIDENTS = "T_STUDENT_INCIDENTS";
    String T_TEACHER_INCIDENTS = "T_TEACHER_INCIDENTS";
    String T_STAFF_INCIDENTS = "T_STAFF_INCIDENTS";

    /* ================================================================
     * Parent family
     * ================================================================ */
    String T_PARENT = "T_PARENT";
    String T_PARENT_FILE = "T_PARENT_FILE";
    String T_PARENT_FILE_TAGS = "T_PARENT_FILE_TAGS";
    String T_PARENT_LINKED_FILE = "T_PARENT_LINKED_FILE";

    /* ================================================================
     * Student ↔ Parent association
     * ================================================================ */
    String T_STUDENT_PARENT_LINK = "T_STUDENT_PARENT_LINK";
    String T_CALENDAR_EVENT_LINKED_FILE = "T_CALENDAR_EVENT_LINKED_FILE";

    /* ================================================================
     * Department / Service
     * ================================================================ */
    String T_DEPARTMENT = "T_DEPARTMENT";
    String T_SERVICE = "T_SERVICE";
    String T_DEPARTMENT_FILE = "T_DEPARTMENT_FILE";
    String T_SERVICE_FILE = "T_SERVICE_FILE";
    String T_DEPARTMENT_FILE_TAGS = "T_DEPARTMENT_FILE_TAGS";
    String T_SERVICE_FILE_TAGS = "T_SERVICE_FILE_TAGS";
    String T_DEPARTMENT_LINKED_FILE = "T_DEPARTMENT_LINKED_FILE";
    String T_SERVICE_LINKED_FILE = "T_SERVICE_LINKED_FILE";
    String T_STAFF_QUALIFICATIONS = "T_STAFF_QUALIFICATIONS";
    String T_SCHOOL_SECTION = "T_SCHOOL_SECTION";
    String T_SUBJECT_FOR_LEVEL = "T_SUBJECT_FOR_LEVEL";
    String T_RECIPIENT_GROUP = "T_RECIPIENT_GROUP";
    String T_RECIPIENT_GROUP_EMAILS = "T_RECIPIENT_GROUP_EMAILS";
    String T_RECIPIENT_GROUP_SCHOOL_LEVELS = "T_RECIPIENT_GROUP_SCHOOL_LEVELS";
    String T_RECIPIENT_GROUP_SCHOOL_CLASSES = "T_RECIPIENT_GROUP_SCHOOL_CLASSES";
    String T_MESSAGE_TARGET_GROUPS = "T_MESSAGE_TARGET_GROUPS";
    String T_STATUS_CHANGE = "T_STATUS_CHANGE";
    String T_MESSAGE_LINKED_FILE = "T_MESSAGE_LINKED_FILE";

    // SchemaTableConstantName — additions
    String T_ADMISSION_PROSPECT_GROUP = "T_ADMISSION_PROSPECT_GROUP";
    String T_ADMISSION_PROSPECT_STAGE_HISTORY = "T_ADMISSION_PROSPECT_STAGE_HISTORY";
    String T_ADMISSION_PROSPECT_ACTIVITY = "T_ADMISSION_PROSPECT_ACTIVITY";
    String T_ADMISSION_PROSPECT_CONSENT_EVENT = "T_ADMISSION_PROSPECT_CONSENT_EVENT";
    String T_STUDENT_ALLERGIES = "T_STUDENT_ALLERGIES";
    String T_STUDENT_ATTENDANCE_CHANGE_HISTORY = "T_STUDENT_ATTENDANCE_CHANGE_HISTORY";
    String T_STUDENT_ATTENDANCE_CORRECTION_REQUEST = "T_STUDENT_ATTENDANCE_CORRECTION_REQUEST";
}
