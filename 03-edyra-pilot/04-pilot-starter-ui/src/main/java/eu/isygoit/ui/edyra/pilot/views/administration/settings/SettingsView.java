package eu.isygoit.ui.edyra.pilot.views.administration.settings;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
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
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.theme.lumo.LumoUtility;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.SettingsService;
import eu.isygoit.ui.common.view.ManagementVerticalView;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/settings", layout = EdyraPilotMainLayout.class)
@PageTitle("Paramètres")
@PermitAll
public class SettingsView extends ManagementVerticalView {

    private final SettingsService service;
    private SettingsDto settings;

    private final Binder<SettingsDto> binder = new Binder<>(SettingsDto.class);

    // --- General ---
    private TextField siteNameField;
    private TextField logoUrlField;
    private ComboBox<String> languageCombo;
    private ComboBox<String> timezoneCombo;
    private Checkbox maintenanceCheckbox;

    // --- Notifications ---
    private Checkbox emailNotificationsCheck;
    private Checkbox pushNotificationsCheck;
    private Checkbox smsNotificationsCheck;
    private ComboBox<String> notificationLevelCombo;

    // --- Access ---
    private IntegerField sessionTimeoutField;
    private IntegerField maxLoginAttemptsField;
    private Checkbox twoFactorCheck;
    private ComboBox<String> passwordPolicyCombo;

    // --- Integrations ---
    private TextField apiKeyField;
    private TextField webhookUrlField;
    private TextField externalSystemField;
    private Checkbox syncEnabledCheck;

    // --- Reports ---
    private ComboBox<String> reportFormatCombo;
    private TextField defaultTemplateField;
    private Checkbox autoGenerateCheck;
    private TextField reportFooterField;

    private final Tabs tabs = new Tabs();
    private final VerticalLayout tabContent = new VerticalLayout();

    private Tab generalTab;
    private Tab notificationsTab;
    private Tab accessTab;
    private Tab integrationsTab;
    private Tab reportsTab;

    @Autowired
    public SettingsView(SettingsService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("settings-view");
        addClassName("management-view");  // reuse common management style

        settings = service.getSettings();

        // ─── Header (same as SubjectView) ────────────────────────────────
        Div headerBlock = new Div();
        headerBlock.addClassName("settings-header");
        H2 header = new H2(I18n.t("settings.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        Paragraph subtitle = new Paragraph(I18n.t("settings.view.subtitle"));
        subtitle.addClassName("settings-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // ─── Tabs ───────────────────────────────────────────────────────────
        generalTab = buildTab(VaadinIcon.COG, I18n.t("settings.tab.general"));
        notificationsTab = buildTab(VaadinIcon.BELL, I18n.t("settings.tab.notifications"));
        accessTab = buildTab(VaadinIcon.LOCK, I18n.t("settings.tab.access"));
        integrationsTab = buildTab(VaadinIcon.PUZZLE_PIECE, I18n.t("settings.tab.integrations"));
        reportsTab = buildTab(VaadinIcon.CHART, I18n.t("settings.tab.reports"));

        tabs.add(generalTab, notificationsTab, accessTab, integrationsTab, reportsTab);
        tabs.setSelectedTab(generalTab);
        tabs.setWidthFull();
        tabs.addClassName("settings-tabs");
        add(tabs);

        // ─── Tab content container ─────────────────────────────────────────
        tabContent.setPadding(false);
        tabContent.setSpacing(false);
        tabContent.setWidthFull();
        add(tabContent);

        // ─── Build panels ──────────────────────────────────────────────────
        VerticalLayout generalPanel = buildGeneralPanel();
        VerticalLayout notificationsPanel = buildNotificationsPanel();
        VerticalLayout accessPanel = buildAccessPanel();
        VerticalLayout integrationsPanel = buildIntegrationsPanel();
        VerticalLayout reportsPanel = buildReportsPanel();

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            if (event.getSelectedTab().equals(generalTab)) {
                tabContent.add(generalPanel);
            } else if (event.getSelectedTab().equals(notificationsTab)) {
                tabContent.add(notificationsPanel);
            } else if (event.getSelectedTab().equals(accessTab)) {
                tabContent.add(accessPanel);
            } else if (event.getSelectedTab().equals(integrationsTab)) {
                tabContent.add(integrationsPanel);
            } else if (event.getSelectedTab().equals(reportsTab)) {
                tabContent.add(reportsPanel);
            }
        });

        // Show initial tab
        tabContent.add(generalPanel);

        // ─── Save button (styled like toolbar right group) ─────────────────
        Button saveButton = new Button(I18n.t("settings.save.button"), VaadinIcon.CHECK.create());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> saveSettings());

        HorizontalLayout footer = new HorizontalLayout(saveButton);
        footer.setWidthFull();
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        footer.addClassName(LumoUtility.Padding.Top.LARGE);
        footer.addClassName("settings-footer");
        add(footer);

        bindFields();
    }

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

    // ─── Panel builders ─────────────────────────────────────────────────────

    private VerticalLayout buildGeneralPanel() {
        VerticalLayout container = new VerticalLayout();
        container.setPadding(true);
        container.setSpacing(true);
        container.addClassName("settings-panel");

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.addClassName("settings-form");

        siteNameField = new TextField(I18n.t("settings.general.siteName"));
        siteNameField.setPlaceholder(I18n.t("settings.general.siteName.placeholder"));
        logoUrlField = new TextField(I18n.t("settings.general.logoUrl"));
        logoUrlField.setPlaceholder(I18n.t("settings.general.logoUrl.placeholder"));
        languageCombo = new ComboBox<>(I18n.t("settings.general.defaultLanguage"));
        languageCombo.setItems("fr", "en", "es", "de");
        timezoneCombo = new ComboBox<>(I18n.t("settings.general.timezone"));
        timezoneCombo.setItems("Europe/Paris", "Europe/London", "America/New_York", "Asia/Tokyo");
        maintenanceCheckbox = new Checkbox(I18n.t("settings.general.maintenanceMode"));

        form.add(siteNameField, logoUrlField, languageCombo, timezoneCombo);
        form.add(maintenanceCheckbox, 2);

        container.add(form);
        return container;
    }

    private VerticalLayout buildNotificationsPanel() {
        VerticalLayout container = new VerticalLayout();
        container.setPadding(true);
        container.setSpacing(true);
        container.addClassName("settings-panel");

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        form.addClassName("settings-form");

        emailNotificationsCheck = new Checkbox(I18n.t("settings.notifications.email"));
        pushNotificationsCheck = new Checkbox(I18n.t("settings.notifications.push"));
        smsNotificationsCheck = new Checkbox(I18n.t("settings.notifications.sms"));
        notificationLevelCombo = new ComboBox<>(I18n.t("settings.notifications.level"));
        notificationLevelCombo.setItems("ALL", "IMPORTANT_ONLY", "NONE");

        form.add(emailNotificationsCheck, pushNotificationsCheck, smsNotificationsCheck, notificationLevelCombo);
        container.add(form);
        return container;
    }

    private VerticalLayout buildAccessPanel() {
        VerticalLayout container = new VerticalLayout();
        container.setPadding(true);
        container.setSpacing(true);
        container.addClassName("settings-panel");

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.addClassName("settings-form");

        sessionTimeoutField = new IntegerField(I18n.t("settings.access.sessionTimeout"));
        sessionTimeoutField.setPlaceholder(I18n.t("settings.access.sessionTimeout.placeholder"));
        sessionTimeoutField.setSuffixComponent(new Span("min"));
        sessionTimeoutField.setMin(5);
        sessionTimeoutField.setMax(240);

        maxLoginAttemptsField = new IntegerField(I18n.t("settings.access.maxLoginAttempts"));
        maxLoginAttemptsField.setMin(1);
        maxLoginAttemptsField.setMax(20);

        twoFactorCheck = new Checkbox(I18n.t("settings.access.twoFactor"));
        passwordPolicyCombo = new ComboBox<>(I18n.t("settings.access.passwordPolicy"));
        passwordPolicyCombo.setItems("LOW", "MEDIUM", "STRONG");

        form.add(sessionTimeoutField, maxLoginAttemptsField, twoFactorCheck, passwordPolicyCombo);
        container.add(form);
        return container;
    }

    private VerticalLayout buildIntegrationsPanel() {
        VerticalLayout container = new VerticalLayout();
        container.setPadding(true);
        container.setSpacing(true);
        container.addClassName("settings-panel");

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));
        form.addClassName("settings-form");

        apiKeyField = new TextField(I18n.t("settings.integrations.apiKey"));
        apiKeyField.setPlaceholder(I18n.t("settings.integrations.apiKey.placeholder"));
        webhookUrlField = new TextField(I18n.t("settings.integrations.webhookUrl"));
        webhookUrlField.setPlaceholder(I18n.t("settings.integrations.webhookUrl.placeholder"));
        externalSystemField = new TextField(I18n.t("settings.integrations.externalSystem"));
        externalSystemField.setPlaceholder(I18n.t("settings.integrations.externalSystem.placeholder"));
        syncEnabledCheck = new Checkbox(I18n.t("settings.integrations.syncEnabled"));

        form.add(apiKeyField, webhookUrlField, externalSystemField, syncEnabledCheck);
        container.add(form);
        return container;
    }

    private VerticalLayout buildReportsPanel() {
        VerticalLayout container = new VerticalLayout();
        container.setPadding(true);
        container.setSpacing(true);
        container.addClassName("settings-panel");

        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );
        form.addClassName("settings-form");

        reportFormatCombo = new ComboBox<>(I18n.t("settings.reports.defaultFormat"));
        reportFormatCombo.setItems("PDF", "CSV", "XLSX");
        defaultTemplateField = new TextField(I18n.t("settings.reports.defaultTemplate"));
        defaultTemplateField.setPlaceholder(I18n.t("settings.reports.defaultTemplate.placeholder"));
        autoGenerateCheck = new Checkbox(I18n.t("settings.reports.autoGenerate"));
        reportFooterField = new TextField(I18n.t("settings.reports.footer"));
        reportFooterField.setPlaceholder(I18n.t("settings.reports.footer.placeholder"));

        form.add(reportFormatCombo, defaultTemplateField, autoGenerateCheck, reportFooterField);
        container.add(form);
        return container;
    }

    // ─── Binder ─────────────────────────────────────────────────────────────

    private void bindFields() {
        // General
        binder.forField(siteNameField)
                .asRequired(I18n.t("settings.error.siteName.required"))
                .bind(SettingsDto::getSiteName, SettingsDto::setSiteName);
        binder.forField(logoUrlField).bind(SettingsDto::getLogoUrl, SettingsDto::setLogoUrl);
        binder.forField(languageCombo).bind(SettingsDto::getDefaultLanguage, SettingsDto::setDefaultLanguage);
        binder.forField(timezoneCombo).bind(SettingsDto::getTimezone, SettingsDto::setTimezone);
        binder.forField(maintenanceCheckbox).bind(SettingsDto::isMaintenanceMode, SettingsDto::setMaintenanceMode);

        // Notifications
        binder.forField(emailNotificationsCheck).bind(SettingsDto::isEmailNotifications, SettingsDto::setEmailNotifications);
        binder.forField(pushNotificationsCheck).bind(SettingsDto::isPushNotifications, SettingsDto::setPushNotifications);
        binder.forField(smsNotificationsCheck).bind(SettingsDto::isSmsNotifications, SettingsDto::setSmsNotifications);
        binder.forField(notificationLevelCombo).bind(SettingsDto::getNotificationLevel, SettingsDto::setNotificationLevel);

        // Access
        binder.forField(sessionTimeoutField)
                .withValidator(new IntegerRangeValidator(I18n.t("settings.error.sessionTimeout.range"), 5, 240))
                .bind(SettingsDto::getSessionTimeoutMinutes, SettingsDto::setSessionTimeoutMinutes);
        binder.forField(maxLoginAttemptsField)
                .withValidator(new IntegerRangeValidator(I18n.t("settings.error.maxLoginAttempts.range"), 1, 20))
                .bind(SettingsDto::getMaxLoginAttempts, SettingsDto::setMaxLoginAttempts);
        binder.forField(twoFactorCheck).bind(SettingsDto::isTwoFactorAuthRequired, SettingsDto::setTwoFactorAuthRequired);
        binder.forField(passwordPolicyCombo).bind(SettingsDto::getPasswordPolicy, SettingsDto::setPasswordPolicy);

        // Integrations
        binder.forField(apiKeyField).bind(SettingsDto::getApiKey, SettingsDto::setApiKey);
        binder.forField(webhookUrlField).bind(SettingsDto::getWebhookUrl, SettingsDto::setWebhookUrl);
        binder.forField(externalSystemField).bind(SettingsDto::getExternalSystem, SettingsDto::setExternalSystem);
        binder.forField(syncEnabledCheck).bind(SettingsDto::isSyncEnabled, SettingsDto::setSyncEnabled);

        // Reports
        binder.forField(reportFormatCombo).bind(SettingsDto::getDefaultReportFormat, SettingsDto::setDefaultReportFormat);
        binder.forField(defaultTemplateField).bind(SettingsDto::getDefaultTemplate, SettingsDto::setDefaultTemplate);
        binder.forField(autoGenerateCheck).bind(SettingsDto::isAutoGenerateReports, SettingsDto::setAutoGenerateReports);
        binder.forField(reportFooterField).bind(SettingsDto::getReportFooter, SettingsDto::setReportFooter);

        binder.readBean(settings);
    }

    // ─── Save ───────────────────────────────────────────────────────────────

    private void saveSettings() {
        if (binder.writeBeanIfValid(settings)) {
            try {
                service.saveSettings(settings);
                Notification.show(I18n.t("settings.save.success"), 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception e) {
                Notification.show(I18n.t("settings.save.error", e.getMessage()), 5000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        } else {
            Notification.show(I18n.t("settings.save.invalid"), 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_WARNING);
        }
    }
}