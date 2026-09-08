package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettingsDto {

    // ─── General ────────────────────────────────────────────────
    private String siteName;
    private String siteShortName;
    private String defaultLanguage;
    private String timezone;
    private String dateFormat;
    private String timeFormat;
    private boolean maintenanceMode;
    private String maintenanceMessage;

    // ─── Branding & Appearance ──────────────────────────────────
    private String logoUrl;
    private String faviconUrl;
    private String primaryColor;
    private String secondaryColor;
    private String loginBackgroundImage;
    private boolean showPoweredBy;

    // ─── Notifications ──────────────────────────────────────────
    private boolean emailNotifications;
    private boolean pushNotifications;
    private boolean smsNotifications;
    private String notificationLevel; // ALL, IMPORTANT_ONLY, NONE
    private String emailSender;
    private String emailReplyTo;
    private String smsProvider;
    private String smsApiKey;

    // ─── Security & Access ──────────────────────────────────────
    private int sessionTimeoutMinutes;
    private int maxLoginAttempts;
    private boolean twoFactorAuthRequired;
    private String passwordPolicy; // LOW, MEDIUM, STRONG
    private int passwordMinLength;
    private boolean requireSpecialChar;
    private boolean requireNumber;
    private boolean requireUppercase;
    private int lockoutDurationMinutes;

    // ─── Integrations ────────────────────────────────────────────
    private String apiKey;
    private String apiSecret;
    private String webhookUrl;
    private String externalSystem; // e.g., ENT, SIS
    private boolean syncEnabled;
    private String syncFrequency; // DAILY, WEEKLY, MONTHLY
    private String syncEndpoint;
    private boolean allowPublicApi;

    // ─── Reports & Templates ────────────────────────────────────
    private String defaultReportFormat; // PDF, CSV, XLSX
    private String defaultTemplate;
    private boolean autoGenerateReports;
    private String reportFooter;
    private boolean includeSchoolLogoInReport;
    private String reportWatermark;

    // ─── User Interface ──────────────────────────────────────────
    private String defaultTheme; // LIGHT, DARK, SYSTEM
    private boolean compactLayout;
    private boolean showTips;
    private String menuCollapseMode; // EXPANDED, COLLAPSED, AUTO

    // ─── Advanced / System ──────────────────────────────────────
    private boolean debugMode;
    private String logLevel;
    private boolean enableAuditTrail;
    private int dataRetentionDays;
    private String backupSchedule;
    private String systemEmail;
    private boolean enableCaching;

    // ─── Extra extensibility ────────────────────────────────────
    @Builder.Default
    private Map<String, String> extraSettings = new HashMap<>();
}