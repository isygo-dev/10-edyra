package eu.isygoit.model.schema;

/**
 * The interface Schema constant size.
 */
public interface SchemaConstantSize extends ComSchemaConstantSize {

    /* ================================================================
     * Generic
     * ================================================================ */
    int S_TOKEN = 512;
    int DESCRIPTION = 500;
    int DESCRIPTION_LONG = 1000;
    int COLOR_CODE = 10;
    int ICON = 50;
    int GRADE = 20;

    /* ================================================================
     * Names & codes
     * ================================================================ */
    int S_NAME = 100;
    int LEGAL_NAME = 200;
    int SHORT_NAME = 50;
    int CODE = 20;
    int TENANT = 50;

    /* ================================================================
     * Institution
     * ================================================================ */
    int INSTITUTION_TYPE = 30;
    int LEGAL_FORM = 50;
    int REGISTRATION_NUMBER = 50;

    /* ================================================================
     * Address
     * ================================================================ */
    int ADDRESS_LINE = 200;
    int CITY = 100;
    int STATE = 100;
    int POSTAL_CODE = 20;
    int COUNTRY = 100;

    /* ================================================================
     * Contact
     * ================================================================ */
    int PHONE = 30;
    int EMAIL = 150;
    int URL = 200;
    int URL_LONG = 500;

    /* ================================================================
     * Localization & academic
     * ================================================================ */
    int LANGUAGE = 10;
    int TIMEZONE = 50;
    int DATE_FORMAT = 20;
    int GRADING_SYSTEM = 20;

    /* ================================================================
     * Operational
     * ================================================================ */
    int OPENING_HOURS = 100;

    /* ================================================================
     * Settings-specific
     * ================================================================ */
    int PROVIDER = 50;
    int API_KEY = 255;
    int FREQUENCY = 20;
    int NOTIFICATION_LEVEL = 20;
    int PASSWORD_POLICY = 20;
    int REPORT_FORMAT = 20;
    int THEME = 20;
    int MENU_MODE = 20;
    int LOG_LEVEL = 10;
    int KEY = 100;
    int FQN = 255;
    int HASH = 64;

    /* ================================================================
     * Staff-specific
     * ================================================================ */
    int TITLE = 20;
    int GENDER = 20;
    int NATIONAL_ID = 50;
    int EMERGENCY_CONTACT_NAME = 100;
    int EMERGENCY_CONTACT_PHONE = 30;
    int STAFF_CATEGORY = 50;
    int JOB_TITLE = 100;
    int SERVICE = 100;
    int SITE = 100;
    int WORK_SCHEDULE = 100;
    int CERTIFICATION = 200;
    int SKILL = 100;
    int TRAINING = 200;
    int WORKLOAD_ENUM = 20;
    int LANGUAGE_CODE = 2;
    int SUBJECT_NAME = 100;
    int LEVEL_NAME = 100;

    /* ================================================================
     * Student-specific
     * ================================================================ */
    int BIRTH_PLACE = 100;
    int NATIONALITY = 100;
    int STUDENT_CATEGORY = 50;
    int ADMISSION_NUMBER = 50;
    int PREVIOUS_SCHOOL = 200;
    int PREVIOUS_CLASS = 50;
    int SPECIAL_NEEDS_DESCRIPTION = 1000;
    int SCHOLARSHIP_REFERENCE = 200;
    int BLOOD_TYPE = 10;
    int ALLERGIES = 500;

    /* ================================================================
     * Parent-specific
     * ================================================================ */
    int OCCUPATION = 100;
    int EMPLOYER = 100;
}