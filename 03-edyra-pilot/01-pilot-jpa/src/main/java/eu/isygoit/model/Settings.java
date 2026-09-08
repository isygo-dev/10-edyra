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

import java.util.Map;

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
    @SequenceGenerator(name = "settings_seq", sequenceName = "settings_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "settings_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    // General
    private String siteName;
    private String siteShortName;
    private String defaultLanguage;
    private String timezone;
    private String dateFormat;
    private String timeFormat;
    private Boolean maintenanceMode;
    private String maintenanceMessage;

    // Branding
    private String logoUrl;
    private String faviconUrl;
    private String primaryColor;
    private String secondaryColor;
    private String loginBackgroundImage;
    private Boolean showPoweredBy;

    // Notifications
    private Boolean emailNotifications;
    private Boolean pushNotifications;
    private Boolean smsNotifications;
    private String notificationLevel;
    private String emailSender;
    private String emailReplyTo;
    private String smsProvider;
    private String smsApiKey;

    // Security
    private Integer sessionTimeoutMinutes;
    private Integer maxLoginAttempts;
    private Boolean twoFactorAuthRequired;
    private String passwordPolicy;
    private Integer passwordMinLength;
    private Boolean requireSpecialChar;
    private Boolean requireNumber;
    private Boolean requireUppercase;
    private Integer lockoutDurationMinutes;

    // Integrations
    private String apiKey;
    private String apiSecret;
    private String webhookUrl;
    private String externalSystem;
    private Boolean syncEnabled;
    private String syncFrequency;
    private String syncEndpoint;
    private Boolean allowPublicApi;

    // Reports
    private String defaultReportFormat;
    private String defaultTemplate;
    private Boolean autoGenerateReports;
    private String reportFooter;
    private Boolean includeSchoolLogoInReport;
    private String reportWatermark;

    // UI
    private String defaultTheme;
    private Boolean compactLayout;
    private Boolean showTips;
    private String menuCollapseMode;

    // Advanced
    private Boolean debugMode;
    private String logLevel;
    private Boolean enableAuditTrail;
    private Integer dataRetentionDays;
    private String backupSchedule;
    private String systemEmail;
    private Boolean enableCaching;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", name = SchemaColumnConstantName.C_EXTRA_SETTINGS)
    private Map<String, String> extraSettings;
}