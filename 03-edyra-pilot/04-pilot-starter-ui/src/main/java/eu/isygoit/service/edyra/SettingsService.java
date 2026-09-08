package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.SettingsDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Slf4j
@Service
public class SettingsService {

    private SettingsDto currentSettings;

    public SettingsService() {
        initDefaultSettings();
    }

    private void initDefaultSettings() {
        currentSettings = SettingsDto.builder()
                // General
                .siteName("Établissement EDYRA")
                .siteShortName("EDYRA")
                .defaultLanguage("fr")
                .timezone("Europe/Paris")
                .dateFormat("DD/MM/YYYY")
                .timeFormat("HH:mm")
                .maintenanceMode(false)
                .maintenanceMessage("L'application est en maintenance. Nous revenons bientôt.")

                // Branding
                .logoUrl("/images/logo.png")
                .faviconUrl("/images/favicon.ico")
                .primaryColor("#2563eb")
                .secondaryColor("#0891b2")
                .loginBackgroundImage("/images/login-bg.jpg")
                .showPoweredBy(true)

                // Notifications
                .emailNotifications(true)
                .pushNotifications(true)
                .smsNotifications(false)
                .notificationLevel("ALL")
                .emailSender("noreply@edyra-education.com")
                .emailReplyTo("contact@edyra-education.com")
                .smsProvider("Twilio")
                .smsApiKey("")

                // Security
                .sessionTimeoutMinutes(30)
                .maxLoginAttempts(5)
                .twoFactorAuthRequired(false)
                .passwordPolicy("MEDIUM")
                .passwordMinLength(8)
                .requireSpecialChar(true)
                .requireNumber(true)
                .requireUppercase(true)
                .lockoutDurationMinutes(15)

                // Integrations
                .apiKey("")
                .apiSecret("")
                .webhookUrl("")
                .externalSystem("")
                .syncEnabled(false)
                .syncFrequency("DAILY")
                .syncEndpoint("")
                .allowPublicApi(false)

                // Reports
                .defaultReportFormat("PDF")
                .defaultTemplate("standard")
                .autoGenerateReports(true)
                .reportFooter("Généré par EDYRA PILOT")
                .includeSchoolLogoInReport(true)
                .reportWatermark("")

                // UI
                .defaultTheme("LIGHT")
                .compactLayout(false)
                .showTips(true)
                .menuCollapseMode("AUTO")

                // Advanced
                .debugMode(false)
                .logLevel("INFO")
                .enableAuditTrail(true)
                .dataRetentionDays(365)
                .backupSchedule("DAILY")
                .systemEmail("admin@edyra-education.com")
                .enableCaching(true)

                .extraSettings(new HashMap<>())
                .build();
    }

    public SettingsDto getSettings() {
        // Return a deep copy (simplified here)
        return SettingsDto.builder()
                .siteName(currentSettings.getSiteName())
                .siteShortName(currentSettings.getSiteShortName())
                .defaultLanguage(currentSettings.getDefaultLanguage())
                .timezone(currentSettings.getTimezone())
                .dateFormat(currentSettings.getDateFormat())
                .timeFormat(currentSettings.getTimeFormat())
                .maintenanceMode(currentSettings.isMaintenanceMode())
                .maintenanceMessage(currentSettings.getMaintenanceMessage())
                .logoUrl(currentSettings.getLogoUrl())
                .faviconUrl(currentSettings.getFaviconUrl())
                .primaryColor(currentSettings.getPrimaryColor())
                .secondaryColor(currentSettings.getSecondaryColor())
                .loginBackgroundImage(currentSettings.getLoginBackgroundImage())
                .showPoweredBy(currentSettings.isShowPoweredBy())
                .emailNotifications(currentSettings.isEmailNotifications())
                .pushNotifications(currentSettings.isPushNotifications())
                .smsNotifications(currentSettings.isSmsNotifications())
                .notificationLevel(currentSettings.getNotificationLevel())
                .emailSender(currentSettings.getEmailSender())
                .emailReplyTo(currentSettings.getEmailReplyTo())
                .smsProvider(currentSettings.getSmsProvider())
                .smsApiKey(currentSettings.getSmsApiKey())
                .sessionTimeoutMinutes(currentSettings.getSessionTimeoutMinutes())
                .maxLoginAttempts(currentSettings.getMaxLoginAttempts())
                .twoFactorAuthRequired(currentSettings.isTwoFactorAuthRequired())
                .passwordPolicy(currentSettings.getPasswordPolicy())
                .passwordMinLength(currentSettings.getPasswordMinLength())
                .requireSpecialChar(currentSettings.isRequireSpecialChar())
                .requireNumber(currentSettings.isRequireNumber())
                .requireUppercase(currentSettings.isRequireUppercase())
                .lockoutDurationMinutes(currentSettings.getLockoutDurationMinutes())
                .apiKey(currentSettings.getApiKey())
                .apiSecret(currentSettings.getApiSecret())
                .webhookUrl(currentSettings.getWebhookUrl())
                .externalSystem(currentSettings.getExternalSystem())
                .syncEnabled(currentSettings.isSyncEnabled())
                .syncFrequency(currentSettings.getSyncFrequency())
                .syncEndpoint(currentSettings.getSyncEndpoint())
                .allowPublicApi(currentSettings.isAllowPublicApi())
                .defaultReportFormat(currentSettings.getDefaultReportFormat())
                .defaultTemplate(currentSettings.getDefaultTemplate())
                .autoGenerateReports(currentSettings.isAutoGenerateReports())
                .reportFooter(currentSettings.getReportFooter())
                .includeSchoolLogoInReport(currentSettings.isIncludeSchoolLogoInReport())
                .reportWatermark(currentSettings.getReportWatermark())
                .defaultTheme(currentSettings.getDefaultTheme())
                .compactLayout(currentSettings.isCompactLayout())
                .showTips(currentSettings.isShowTips())
                .menuCollapseMode(currentSettings.getMenuCollapseMode())
                .debugMode(currentSettings.isDebugMode())
                .logLevel(currentSettings.getLogLevel())
                .enableAuditTrail(currentSettings.isEnableAuditTrail())
                .dataRetentionDays(currentSettings.getDataRetentionDays())
                .backupSchedule(currentSettings.getBackupSchedule())
                .systemEmail(currentSettings.getSystemEmail())
                .enableCaching(currentSettings.isEnableCaching())
                .extraSettings(new HashMap<>(currentSettings.getExtraSettings()))
                .build();
    }

    public void saveSettings(SettingsDto settings) {
        this.currentSettings = settings;
        log.info("Settings saved: {}", settings);
    }
}