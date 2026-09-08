package eu.isygoit.service.edyra;

import eu.isygoit.dto.data.SettingsDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Slf4j
@Service
public class SettingsService {

    // In a real application, this would be stored in a database or configuration file.
    // For demonstration, we keep it in memory.
    private SettingsDto currentSettings;

    public SettingsService() {
        initDefaultSettings();
    }

    private void initDefaultSettings() {
        currentSettings = SettingsDto.builder()
                .siteName("Établissement EDYRA")
                .logoUrl("/images/logo.png")
                .defaultLanguage("fr")
                .timezone("Europe/Paris")
                .maintenanceMode(false)
                .emailNotifications(true)
                .pushNotifications(true)
                .smsNotifications(false)
                .notificationLevel("ALL")
                .sessionTimeoutMinutes(30)
                .maxLoginAttempts(5)
                .twoFactorAuthRequired(false)
                .passwordPolicy("MEDIUM")
                .apiKey("")
                .webhookUrl("")
                .externalSystem("")
                .syncEnabled(false)
                .defaultReportFormat("PDF")
                .defaultTemplate("standard")
                .autoGenerateReports(true)
                .reportFooter("Généré par EDYRA PILOT")
                .extraSettings(new HashMap<>())
                .build();
    }

    public SettingsDto getSettings() {
        // Return a deep copy to avoid mutation issues
        return SettingsDto.builder()
                .siteName(currentSettings.getSiteName())
                .logoUrl(currentSettings.getLogoUrl())
                .defaultLanguage(currentSettings.getDefaultLanguage())
                .timezone(currentSettings.getTimezone())
                .maintenanceMode(currentSettings.isMaintenanceMode())
                .emailNotifications(currentSettings.isEmailNotifications())
                .pushNotifications(currentSettings.isPushNotifications())
                .smsNotifications(currentSettings.isSmsNotifications())
                .notificationLevel(currentSettings.getNotificationLevel())
                .sessionTimeoutMinutes(currentSettings.getSessionTimeoutMinutes())
                .maxLoginAttempts(currentSettings.getMaxLoginAttempts())
                .twoFactorAuthRequired(currentSettings.isTwoFactorAuthRequired())
                .passwordPolicy(currentSettings.getPasswordPolicy())
                .apiKey(currentSettings.getApiKey())
                .webhookUrl(currentSettings.getWebhookUrl())
                .externalSystem(currentSettings.getExternalSystem())
                .syncEnabled(currentSettings.isSyncEnabled())
                .defaultReportFormat(currentSettings.getDefaultReportFormat())
                .defaultTemplate(currentSettings.getDefaultTemplate())
                .autoGenerateReports(currentSettings.isAutoGenerateReports())
                .reportFooter(currentSettings.getReportFooter())
                .extraSettings(new HashMap<>(currentSettings.getExtraSettings()))
                .build();
    }

    public void saveSettings(SettingsDto settings) {
        // In a real app, you would persist to database or configuration file.
        // For now, we just update the in-memory object.
        this.currentSettings = settings;
        log.info("Settings saved: {}", settings);
    }

    // Additional helper methods if needed
}