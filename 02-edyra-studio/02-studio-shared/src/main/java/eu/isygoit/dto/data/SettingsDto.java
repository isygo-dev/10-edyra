package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Platform / institution settings — mirrors {@code Settings}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SettingsDto extends AuditableIdAssignableDto<Long> {

    private Long id;

    // ─── Localization (complement) ──────────────────────────────
    private String timeFormat;

    // ─── Notifications ──────────────────────────────────────────
    private boolean emailNotifications;
    private boolean pushNotifications;
    private boolean smsNotifications;
    private String notificationLevel;
    private String emailSender;
    private String emailReplyTo;
    private String smsProvider;
    private String smsApiKey;

    // ─── Security ───────────────────────────────────────────────
    private int sessionTimeoutMinutes;
    private int maxLoginAttempts;
    private boolean twoFactorAuthRequired;
    private String passwordPolicy;
    private int passwordMinLength;
    private boolean requireSpecialChar;
    private boolean requireNumber;
    private boolean requireUppercase;
    private int lockoutDurationMinutes;

    // ─── Integrations ───────────────────────────────────────────
    private String apiKey;
    private String apiSecret;
    private String webhookUrl;
    private String externalSystem;
    private boolean syncEnabled;
    private String syncFrequency;
    private String syncEndpoint;
    private boolean allowPublicApi;

    // ─── Reports ────────────────────────────────────────────────
    private String defaultReportFormat;
    private String defaultTemplate;
    private boolean autoGenerateReports;
    private String reportFooter;
    private boolean includeSchoolLogoInReport;
    private String reportWatermark;

    // ─── User Interface ──────────────────────────────────────────
    private String defaultTheme;
    private boolean compactLayout;
    private boolean showTips;
    private String menuCollapseMode;

    // ─── Advanced / System ──────────────────────────────────────
    private boolean debugMode;
    private String logLevel;
    private boolean enableAuditTrail;
    private int dataRetentionDays;
    private String backupSchedule;
    private String systemEmail;
    private boolean enableCaching;

    // ─── Extensibility ──────────────────────────────────────────
    @Builder.Default
    private Map<String, String> extraSettings = new HashMap<>();
}