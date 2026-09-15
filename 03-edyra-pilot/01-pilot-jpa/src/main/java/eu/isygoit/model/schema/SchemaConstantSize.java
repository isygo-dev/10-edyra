package eu.isygoit.model.schema;

/**
 * The interface Schema constant size.
 */
public interface SchemaConstantSize extends ComSchemaConstantSize {

    // ================================================================
    // Generic
    // ================================================================
    int S_TOKEN = 512;
    int DESCRIPTION = 500;
    int DESCRIPTION_LONG = 1000;
    int COLOR_CODE = 10;
    int ICON = 50;
    int GRADE = 20;

    // ================================================================
    // Names & codes
    // ================================================================
    int S_NAME = 100;
    int LEGAL_NAME = 200;
    int SHORT_NAME = 50;
    int CODE = 20;

    // ================================================================
    // Institution
    // ================================================================
    int INSTITUTION_TYPE = 30;
    int LEGAL_FORM = 50;
    int REGISTRATION_NUMBER = 50;

    // ================================================================
    // Address
    // ================================================================
    int ADDRESS_LINE = 200;
    int CITY = 100;
    int STATE = 100;
    int POSTAL_CODE = 20;
    int COUNTRY = 100;

    // ================================================================
    // Contact
    // ================================================================
    int PHONE = 30;
    int EMAIL = 150;
    int URL = 200;
    int URL_LONG = 500;

    // ================================================================
    // Localization & academic
    // ================================================================
    int LANGUAGE = 10;
    int TIMEZONE = 50;
    int DATE_FORMAT = 20;
    int GRADING_SYSTEM = 20;

    // ================================================================
    // Operational
    // ================================================================
    int OPENING_HOURS = 100;

    // ── Settings-specific sizes ──
    int PROVIDER = 50;
    int API_KEY = 255;
    int FREQUENCY = 20;
    int NOTIFICATION_LEVEL = 20;
    int PASSWORD_POLICY = 20;
    int REPORT_FORMAT = 20;
    int THEME = 20;
    int MENU_MODE = 20;
    int LOG_LEVEL = 10;
    int KEY  = 100;
    int FQN  = 255;   // fully-qualified class names
    int HASH = 64;    // SHA-256 hex length
}