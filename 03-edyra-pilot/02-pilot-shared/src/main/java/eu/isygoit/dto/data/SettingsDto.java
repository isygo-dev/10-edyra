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
    private String logoUrl;
    private String defaultLanguage;
    private String timezone;
    private boolean maintenanceMode;

    // ─── Notifications ──────────────────────────────────────────
    private boolean emailNotifications;
    private boolean pushNotifications;
    private boolean smsNotifications;
    private String notificationLevel; // ALL, IMPORTANT_ONLY, NONE

    // ─── Access & Security ──────────────────────────────────────
    private int sessionTimeoutMinutes;
    private int maxLoginAttempts;
    private boolean twoFactorAuthRequired;
    private String passwordPolicy; // e.g., "MEDIUM", "STRONG"

    // ─── Integrations ────────────────────────────────────────────
    private String apiKey;
    private String webhookUrl;
    private String externalSystem; // e.g., "ENT", "SIS"
    private boolean syncEnabled;

    // ─── Reports ─────────────────────────────────────────────────
    private String defaultReportFormat; // PDF, CSV, XLSX
    private String defaultTemplate;
    private boolean autoGenerateReports;
    private String reportFooter;

    // Additional key-value pairs (for extensibility)
    @Builder.Default
    private Map<String, String> extraSettings = new HashMap<>();
}