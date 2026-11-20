package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.util.Map;

/**
 * Platform / institution settings.
 * <p>
 * Holds the operational configuration that governs how the application
 * behaves: notifications, security, integrations, reports, UI defaults,
 * and advanced system options. Scoped per tenant — one row per tenant.
 * <p>
 * Out of scope: institution identity, contact, branding — see
 * {@link InstitutionProfile}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_SETTINGS,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_SETTINGS_TENANT,
                columnNames = {SchemaColumnConstantName.C_TENANT}))
public class Settings extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "settings_seq_generator", sequenceName = "settings_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "settings_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    // =================================================================
    // Localization (complement to InstitutionProfile — time only)
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_TIME_FORMAT, length = SchemaConstantSize.DATE_FORMAT)
    private String timeFormat;

    // =================================================================
    // Notifications
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_EMAIL_NOTIFICATIONS)
    private Boolean emailNotifications;

    @Column(name = SchemaColumnConstantName.C_PUSH_NOTIFICATIONS)
    private Boolean pushNotifications;

    @Column(name = SchemaColumnConstantName.C_SMS_NOTIFICATIONS)
    private Boolean smsNotifications;

    @Column(name = SchemaColumnConstantName.C_NOTIFICATION_LEVEL, length = SchemaConstantSize.NOTIFICATION_LEVEL)
    private String notificationLevel;

    @Column(name = SchemaColumnConstantName.C_EMAIL_SENDER, length = SchemaConstantSize.EMAIL)
    private String emailSender;

    @Column(name = SchemaColumnConstantName.C_EMAIL_REPLY_TO, length = SchemaConstantSize.EMAIL)
    private String emailReplyTo;

    @Column(name = SchemaColumnConstantName.C_SMS_PROVIDER, length = SchemaConstantSize.PROVIDER)
    private String smsProvider;

    @Column(name = SchemaColumnConstantName.C_SMS_API_KEY, length = SchemaConstantSize.API_KEY)
    private String smsApiKey;

    // =================================================================
    // Security
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_SESSION_TIMEOUT_MINUTES)
    private Integer sessionTimeoutMinutes;

    @Column(name = SchemaColumnConstantName.C_MAX_LOGIN_ATTEMPTS)
    private Integer maxLoginAttempts;

    @Column(name = SchemaColumnConstantName.C_TWO_FACTOR_AUTH_REQUIRED)
    private Boolean twoFactorAuthRequired;

    @Column(name = SchemaColumnConstantName.C_PASSWORD_POLICY, length = SchemaConstantSize.PASSWORD_POLICY)
    private String passwordPolicy;

    @Column(name = SchemaColumnConstantName.C_PASSWORD_MIN_LENGTH)
    private Integer passwordMinLength;

    @Column(name = SchemaColumnConstantName.C_REQUIRE_SPECIAL_CHAR)
    private Boolean requireSpecialChar;

    @Column(name = SchemaColumnConstantName.C_REQUIRE_NUMBER)
    private Boolean requireNumber;

    @Column(name = SchemaColumnConstantName.C_REQUIRE_UPPERCASE)
    private Boolean requireUppercase;

    @Column(name = SchemaColumnConstantName.C_LOCKOUT_DURATION_MINUTES)
    private Integer lockoutDurationMinutes;

    // =================================================================
    // Integrations
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_API_KEY, length = SchemaConstantSize.API_KEY)
    private String apiKey;

    @Column(name = SchemaColumnConstantName.C_API_SECRET, length = SchemaConstantSize.API_KEY)
    private String apiSecret;

    @Column(name = SchemaColumnConstantName.C_WEBHOOK_URL, length = SchemaConstantSize.URL_LONG)
    private String webhookUrl;

    @Column(name = SchemaColumnConstantName.C_EXTERNAL_SYSTEM, length = SchemaConstantSize.PROVIDER)
    private String externalSystem;

    @Column(name = SchemaColumnConstantName.C_SYNC_ENABLED)
    private Boolean syncEnabled;

    @Column(name = SchemaColumnConstantName.C_SYNC_FREQUENCY, length = SchemaConstantSize.FREQUENCY)
    private String syncFrequency;

    @Column(name = SchemaColumnConstantName.C_SYNC_ENDPOINT, length = SchemaConstantSize.URL_LONG)
    private String syncEndpoint;

    @Column(name = SchemaColumnConstantName.C_ALLOW_PUBLIC_API)
    private Boolean allowPublicApi;

    // =================================================================
    // Reports
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_DEFAULT_REPORT_FORMAT, length = SchemaConstantSize.REPORT_FORMAT)
    private String defaultReportFormat;

    @Column(name = SchemaColumnConstantName.C_DEFAULT_TEMPLATE, length = SchemaConstantSize.S_NAME)
    private String defaultTemplate;

    @Column(name = SchemaColumnConstantName.C_AUTO_GENERATE_REPORTS)
    private Boolean autoGenerateReports;

    @Column(name = SchemaColumnConstantName.C_REPORT_FOOTER, length = SchemaConstantSize.DESCRIPTION)
    private String reportFooter;

    @Column(name = SchemaColumnConstantName.C_INCLUDE_SCHOOL_LOGO_IN_REPORT)
    private Boolean includeSchoolLogoInReport;

    @Column(name = SchemaColumnConstantName.C_REPORT_WATERMARK, length = SchemaConstantSize.S_NAME)
    private String reportWatermark;

    // =================================================================
    // User Interface
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_DEFAULT_THEME, length = SchemaConstantSize.THEME)
    private String defaultTheme;

    @Column(name = SchemaColumnConstantName.C_COMPACT_LAYOUT)
    private Boolean compactLayout;

    @Column(name = SchemaColumnConstantName.C_SHOW_TIPS)
    private Boolean showTips;

    @Column(name = SchemaColumnConstantName.C_MENU_COLLAPSE_MODE, length = SchemaConstantSize.MENU_MODE)
    private String menuCollapseMode;

    // =================================================================
    // Advanced / System
    // =================================================================

    @Column(name = SchemaColumnConstantName.C_DEBUG_MODE)
    private Boolean debugMode;

    @Column(name = SchemaColumnConstantName.C_LOG_LEVEL, length = SchemaConstantSize.LOG_LEVEL)
    private String logLevel;

    @Column(name = SchemaColumnConstantName.C_ENABLE_AUDIT_TRAIL)
    private Boolean enableAuditTrail;

    @Column(name = SchemaColumnConstantName.C_DATA_RETENTION_DAYS)
    private Integer dataRetentionDays;

    @Column(name = SchemaColumnConstantName.C_BACKUP_SCHEDULE, length = SchemaConstantSize.FREQUENCY)
    private String backupSchedule;

    @Column(name = SchemaColumnConstantName.C_SYSTEM_EMAIL, length = SchemaConstantSize.EMAIL)
    private String systemEmail;

    @Column(name = SchemaColumnConstantName.C_ENABLE_CACHING)
    private Boolean enableCaching;

    // =================================================================
    // Extensibility
    // =================================================================

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", name = SchemaColumnConstantName.C_EXTRA_SETTINGS)
    private Map<String, String> extraSettings;
}