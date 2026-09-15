package eu.isygoit.ui.edyra.pilot.views.administration.settings;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.api.SettingsServiceApi;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.administration.settings.panels.*;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/settings", layout = EdyraPilotMainLayout.class)
@PageTitle("Paramètres")
@PermitAll
public class SettingsView extends ManagementVerticalView {

    /** Interface only — no mock-specific methods. */
    private final SettingsServiceApi service;

    /** Shared instance referenced by every panel. */
    private final SettingsDto settings;

    private final Map<Tab, BaseSettingsPanel> panelMap = new LinkedHashMap<>();

    private final Tabs tabs = new Tabs();
    private final VerticalLayout tabContent = new VerticalLayout();

    @Autowired
    public SettingsView(SettingsServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("settings-view");
        addClassName("management-view");

        // ─── Load (or create) the singleton settings record via the API ───
        this.settings = loadOrCreateSettings();

        // ─── Header ─────────────────────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("settings-header");
        H2 header = new H2(I18n.t("settings.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        Paragraph subtitle = new Paragraph(I18n.t("settings.view.subtitle"));
        subtitle.addClassName("settings-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Tabs ───────────────────────────────────────────────────
        Tab localizationTab  = buildTab(VaadinIcon.GLOBE,        I18n.t("settings.tab.localization"));
        Tab notificationsTab = buildTab(VaadinIcon.BELL,         I18n.t("settings.tab.notifications"));
        Tab securityTab      = buildTab(VaadinIcon.LOCK,         I18n.t("settings.tab.security"));
        Tab integrationsTab  = buildTab(VaadinIcon.PUZZLE_PIECE, I18n.t("settings.tab.integrations"));
        Tab reportsTab       = buildTab(VaadinIcon.CHART,        I18n.t("settings.tab.reports"));
        Tab uiTab            = buildTab(VaadinIcon.DESKTOP,      I18n.t("settings.tab.ui"));
        Tab advancedTab      = buildTab(VaadinIcon.TOOLS,        I18n.t("settings.tab.advanced"));

        // ─── Panels ─────────────────────────────────────────────────
        LocalizationSettingsPanel  localizationPanel  = new LocalizationSettingsPanel(settings);
        NotificationsSettingsPanel notificationsPanel = new NotificationsSettingsPanel(settings);
        SecuritySettingsPanel      securityPanel      = new SecuritySettingsPanel(settings);
        IntegrationsSettingsPanel  integrationsPanel  = new IntegrationsSettingsPanel(settings);
        ReportsSettingsPanel       reportsPanel       = new ReportsSettingsPanel(settings);
        UISettingsPanel            uiPanel            = new UISettingsPanel(settings);
        AdvancedSettingsPanel      advancedPanel      = new AdvancedSettingsPanel(settings);

        panelMap.put(localizationTab,  localizationPanel);
        panelMap.put(notificationsTab, notificationsPanel);
        panelMap.put(securityTab,      securityPanel);
        panelMap.put(integrationsTab,  integrationsPanel);
        panelMap.put(reportsTab,       reportsPanel);
        panelMap.put(uiTab,            uiPanel);
        panelMap.put(advancedTab,      advancedPanel);

        tabs.add(localizationTab, notificationsTab, securityTab,
                integrationsTab, reportsTab, uiTab, advancedTab);
        tabs.setSelectedTab(localizationTab);
        tabs.setWidthFull();
        tabs.addClassName("settings-tabs");
        add(tabs);

        tabContent.setPadding(false);
        tabContent.setSpacing(false);
        tabContent.setWidthFull();
        add(tabContent);

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            BaseSettingsPanel panel = panelMap.get(event.getSelectedTab());
            if (panel != null) {
                tabContent.add(panel);
            }
        });

        tabContent.add(panelMap.get(localizationTab));

        // ─── Footer: Discard + Save ────────────────────────────────
        Button discardButton = new Button(I18n.t("settings.discard.button"), VaadinIcon.REFRESH.create());
        discardButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        discardButton.addClickListener(e -> discardSettings());

        Button saveButton = new Button(I18n.t("settings.save.button"), VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> saveSettings());

        HorizontalLayout footer = new HorizontalLayout(discardButton, saveButton);
        footer.setWidthFull();
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        footer.addClassName(LumoUtility.Padding.Top.LARGE);
        footer.addClassName("settings-footer");
        add(footer);
    }

    // ==================================================================
    // Load / Save / Discard — all via the SettingsServiceApi contract
    // ==================================================================

    /**
     * Load the singleton settings record through the CRUD API.
     * If none exists yet, create a default one via {@code create(...)}.
     */
    private SettingsDto loadOrCreateSettings() {
        // 1) Try to read the existing record(s)
        ResponseEntity<List<SettingsDto>> listResponse = service.findAllList();
        if (listResponse.getStatusCode().is2xxSuccessful()
                && listResponse.getBody() != null
                && !listResponse.getBody().isEmpty()) {
            Long id = listResponse.getBody().get(0).getId();
            ResponseEntity<SettingsDto> full = service.findById(id);
            if (full.getStatusCode().is2xxSuccessful() && full.getBody() != null) {
                return full.getBody();
            }
            // Fallback: use the item from the list
            return listResponse.getBody().get(0);
        }

        // 2) Nothing persisted yet — create a default record
        ResponseEntity<SettingsDto> created = service.create(new SettingsDto());
        if (created.getStatusCode().is2xxSuccessful() && created.getBody() != null) {
            return created.getBody();
        }

        // 3) Last-resort fallback (should not happen with the mock)
        log.warn("Could not load or create Settings via API; using in-memory default");
        return new SettingsDto();
    }

    private void saveSettings() {
        // Validate every panel and write into the shared instance
        boolean allValid = true;
        for (BaseSettingsPanel panel : panelMap.values()) {
            if (!panel.validateAndWrite()) {
                allValid = false;
                break;
            }
        }
        if (!allValid) {
            Notification.show(I18n.t("settings.save.invalid"), 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
            return;
        }

        try {
            ResponseEntity<SettingsDto> response = (settings.getId() == null)
                    ? service.create(settings)
                    : service.update(settings.getId(), settings);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalStateException("HTTP " + response.getStatusCode());
            }

            // Keep the shared instance in sync with what the backend returned
            if (response.getBody() != null) {
                copyInto(response.getBody(), settings);
            }
            panelMap.values().forEach(BaseSettingsPanel::onSaveSuccess);

            Notification.show(I18n.t("settings.save.success"), 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (Exception e) {
            log.error("Failed to save settings", e);
            Notification.show(I18n.t("settings.save.error", e.getMessage()), 5000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void discardSettings() {
        // Nothing persisted yet → reset to a fresh DTO in memory
        if (settings.getId() == null) {
            copyInto(new SettingsDto(), settings);
        } else {
            ResponseEntity<SettingsDto> response = service.findById(settings.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                copyInto(response.getBody(), settings);
            }
        }
        panelMap.values().forEach(BaseSettingsPanel::onDiscard);
        Notification.show(I18n.t("settings.discard.success"), 3000, Notification.Position.BOTTOM_END);
    }

    // ==================================================================
    // Helpers
    // ==================================================================

    private Tab buildTab(VaadinIcon icon, String label) {
        Icon iconComponent = icon.create();
        iconComponent.setSize("16px");
        iconComponent.addClassName("tab-icon");
        Span labelSpan = new Span(label);
        HorizontalLayout layout = new HorizontalLayout(iconComponent, labelSpan);
        layout.setAlignItems(FlexComponent.Alignment.CENTER);
        layout.setSpacing(true);
        return new Tab(layout);
    }

    /** In-place copy so the shared reference stays stable across all panels. */
    private void copyInto(SettingsDto src, SettingsDto dst) {
        if (src == null || dst == null) return;
        dst.setId(src.getId());
        dst.setTimeFormat(src.getTimeFormat());
        dst.setEmailNotifications(src.isEmailNotifications());
        dst.setPushNotifications(src.isPushNotifications());
        dst.setSmsNotifications(src.isSmsNotifications());
        dst.setNotificationLevel(src.getNotificationLevel());
        dst.setEmailSender(src.getEmailSender());
        dst.setEmailReplyTo(src.getEmailReplyTo());
        dst.setSmsProvider(src.getSmsProvider());
        dst.setSmsApiKey(src.getSmsApiKey());
        dst.setSessionTimeoutMinutes(src.getSessionTimeoutMinutes());
        dst.setMaxLoginAttempts(src.getMaxLoginAttempts());
        dst.setTwoFactorAuthRequired(src.isTwoFactorAuthRequired());
        dst.setPasswordPolicy(src.getPasswordPolicy());
        dst.setPasswordMinLength(src.getPasswordMinLength());
        dst.setRequireSpecialChar(src.isRequireSpecialChar());
        dst.setRequireNumber(src.isRequireNumber());
        dst.setRequireUppercase(src.isRequireUppercase());
        dst.setLockoutDurationMinutes(src.getLockoutDurationMinutes());
        dst.setApiKey(src.getApiKey());
        dst.setApiSecret(src.getApiSecret());
        dst.setWebhookUrl(src.getWebhookUrl());
        dst.setExternalSystem(src.getExternalSystem());
        dst.setSyncEnabled(src.isSyncEnabled());
        dst.setSyncFrequency(src.getSyncFrequency());
        dst.setSyncEndpoint(src.getSyncEndpoint());
        dst.setAllowPublicApi(src.isAllowPublicApi());
        dst.setDefaultReportFormat(src.getDefaultReportFormat());
        dst.setDefaultTemplate(src.getDefaultTemplate());
        dst.setAutoGenerateReports(src.isAutoGenerateReports());
        dst.setReportFooter(src.getReportFooter());
        dst.setIncludeSchoolLogoInReport(src.isIncludeSchoolLogoInReport());
        dst.setReportWatermark(src.getReportWatermark());
        dst.setDefaultTheme(src.getDefaultTheme());
        dst.setCompactLayout(src.isCompactLayout());
        dst.setShowTips(src.isShowTips());
        dst.setMenuCollapseMode(src.getMenuCollapseMode());
        dst.setDebugMode(src.isDebugMode());
        dst.setLogLevel(src.getLogLevel());
        dst.setEnableAuditTrail(src.isEnableAuditTrail());
        dst.setDataRetentionDays(src.getDataRetentionDays());
        dst.setBackupSchedule(src.getBackupSchedule());
        dst.setSystemEmail(src.getSystemEmail());
        dst.setEnableCaching(src.isEnableCaching());
        dst.setExtraSettings(src.getExtraSettings() == null
                ? new java.util.HashMap<>()
                : new java.util.HashMap<>(src.getExtraSettings()));
    }
}