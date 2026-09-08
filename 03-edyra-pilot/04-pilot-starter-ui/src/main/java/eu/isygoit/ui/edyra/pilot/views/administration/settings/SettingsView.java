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
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import com.vaadin.flow.data.validator.StringLengthValidator;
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
    private TextField siteShortNameField;
    private ComboBox<String> languageCombo;
    private ComboBox<String> timezoneCombo;
    private ComboBox<String> dateFormatCombo;
    private ComboBox<String> timeFormatCombo;
    private Checkbox maintenanceCheckbox;
    private TextArea maintenanceMessageField;

    // --- Branding ---
    private TextField logoUrlField;
    private TextField faviconUrlField;
    private TextField primaryColorField;
    private TextField secondaryColorField;
    private TextField loginBackgroundField;
    private Checkbox showPoweredByCheck;

    // --- Notifications ---
    private Checkbox emailNotificationsCheck;
    private Checkbox pushNotificationsCheck;
    private Checkbox smsNotificationsCheck;
    private ComboBox<String> notificationLevelCombo;
    private TextField emailSenderField;
    private TextField emailReplyToField;
    private TextField smsProviderField;
    private PasswordField smsApiKeyField;

    // --- Security ---
    private IntegerField sessionTimeoutField;
    private IntegerField maxLoginAttemptsField;
    private Checkbox twoFactorCheck;
    private ComboBox<String> passwordPolicyCombo;
    private IntegerField passwordMinLengthField;
    private Checkbox requireSpecialCharCheck;
    private Checkbox requireNumberCheck;
    private Checkbox requireUppercaseCheck;
    private IntegerField lockoutDurationField;

    // --- Integrations ---
    private TextField apiKeyField;
    private PasswordField apiSecretField;
    private TextField webhookUrlField;
    private TextField externalSystemField;
    private Checkbox syncEnabledCheck;
    private ComboBox<String> syncFrequencyCombo;
    private TextField syncEndpointField;
    private Checkbox allowPublicApiCheck;

    // --- Reports ---
    private ComboBox<String> reportFormatCombo;
    private TextField defaultTemplateField;
    private Checkbox autoGenerateCheck;
    private TextField reportFooterField;
    private Checkbox includeLogoCheck;
    private TextField reportWatermarkField;

    // --- UI ---
    private ComboBox<String> defaultThemeCombo;
    private Checkbox compactLayoutCheck;
    private Checkbox showTipsCheck;
    private ComboBox<String> menuCollapseCombo;

    // --- Advanced ---
    private Checkbox debugModeCheck;
    private ComboBox<String> logLevelCombo;
    private Checkbox auditTrailCheck;
    private IntegerField dataRetentionField;
    private ComboBox<String> backupScheduleCombo;
    private TextField systemEmailField;
    private Checkbox cachingCheck;

    private final Tabs tabs = new Tabs();
    private final VerticalLayout tabContent = new VerticalLayout();

    private Tab generalTab;
    private Tab brandingTab;
    private Tab notificationsTab;
    private Tab securityTab;
    private Tab integrationsTab;
    private Tab reportsTab;
    private Tab uiTab;
    private Tab advancedTab;

    @Autowired
    public SettingsView(SettingsService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("settings-view");
        addClassName("management-view");

        settings = service.getSettings();

        // Header
        Div headerBlock = new Div();
        headerBlock.addClassName("settings-header");
        H2 header = new H2(I18n.t("settings.view.title"));
        header.addClassName(LumoUtility.FontSize.XXLARGE);
        header.addClassName(LumoUtility.Margin.Bottom.NONE);
        Paragraph subtitle = new Paragraph(I18n.t("settings.view.subtitle"));
        subtitle.addClassName("settings-subtitle");
        headerBlock.add(header, subtitle);
        add(headerBlock);

        // Tabs
        generalTab = buildTab(VaadinIcon.COG, I18n.t("settings.tab.general"));
        brandingTab = buildTab(VaadinIcon.PALETTE, I18n.t("settings.tab.branding"));
        notificationsTab = buildTab(VaadinIcon.BELL, I18n.t("settings.tab.notifications"));
        securityTab = buildTab(VaadinIcon.LOCK, I18n.t("settings.tab.security"));
        integrationsTab = buildTab(VaadinIcon.PUZZLE_PIECE, I18n.t("settings.tab.integrations"));
        reportsTab = buildTab(VaadinIcon.CHART, I18n.t("settings.tab.reports"));
        uiTab = buildTab(VaadinIcon.DESKTOP, I18n.t("settings.tab.ui"));
        advancedTab = buildTab(VaadinIcon.TOOLS, I18n.t("settings.tab.advanced"));

        tabs.add(generalTab, brandingTab, notificationsTab, securityTab,
                integrationsTab, reportsTab, uiTab, advancedTab);
        tabs.setSelectedTab(generalTab);
        tabs.setWidthFull();
        tabs.addClassName("settings-tabs");
        add(tabs);

        tabContent.setPadding(false);
        tabContent.setSpacing(false);
        tabContent.setWidthFull();
        add(tabContent);

        // Build panels
        VerticalLayout generalPanel = buildGeneralPanel();
        VerticalLayout brandingPanel = buildBrandingPanel();
        VerticalLayout notificationsPanel = buildNotificationsPanel();
        VerticalLayout securityPanel = buildSecurityPanel();
        VerticalLayout integrationsPanel = buildIntegrationsPanel();
        VerticalLayout reportsPanel = buildReportsPanel();
        VerticalLayout uiPanel = buildUIPanel();
        VerticalLayout advancedPanel = buildAdvancedPanel();

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            if (event.getSelectedTab().equals(generalTab)) tabContent.add(generalPanel);
            else if (event.getSelectedTab().equals(brandingTab)) tabContent.add(brandingPanel);
            else if (event.getSelectedTab().equals(notificationsTab)) tabContent.add(notificationsPanel);
            else if (event.getSelectedTab().equals(securityTab)) tabContent.add(securityPanel);
            else if (event.getSelectedTab().equals(integrationsTab)) tabContent.add(integrationsPanel);
            else if (event.getSelectedTab().equals(reportsTab)) tabContent.add(reportsPanel);
            else if (event.getSelectedTab().equals(uiTab)) tabContent.add(uiPanel);
            else if (event.getSelectedTab().equals(advancedTab)) tabContent.add(advancedPanel);
        });

        tabContent.add(generalPanel);

        // Save button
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
        siteShortNameField = new TextField(I18n.t("settings.general.siteShortName"));
        siteShortNameField.setPlaceholder(I18n.t("settings.general.siteShortName.placeholder"));
        languageCombo = new ComboBox<>(I18n.t("settings.general.defaultLanguage"));
        languageCombo.setItems("fr", "en", "es", "de", "it", "pt");
        timezoneCombo = new ComboBox<>(I18n.t("settings.general.timezone"));
        timezoneCombo.setItems("Europe/Paris", "Europe/London", "America/New_York", "Asia/Tokyo", "Australia/Sydney");
        dateFormatCombo = new ComboBox<>(I18n.t("settings.general.dateFormat"));
        dateFormatCombo.setItems("DD/MM/YYYY", "MM/DD/YYYY", "YYYY-MM-DD");
        timeFormatCombo = new ComboBox<>(I18n.t("settings.general.timeFormat"));
        timeFormatCombo.setItems("HH:mm", "hh:mm a");
        maintenanceCheckbox = new Checkbox(I18n.t("settings.general.maintenanceMode"));
        maintenanceMessageField = new TextArea(I18n.t("settings.general.maintenanceMessage"));
        maintenanceMessageField.setPlaceholder(I18n.t("settings.general.maintenanceMessage.placeholder"));

        // Add components (2 columns layout)
        form.add(siteNameField, siteShortNameField);
        form.add(languageCombo, timezoneCombo);
        form.add(dateFormatCombo, timeFormatCombo);
        form.add(maintenanceCheckbox);
        form.setColspan(maintenanceCheckbox, 2);
        form.add(maintenanceMessageField);
        form.setColspan(maintenanceMessageField, 2);

        container.add(form);
        return container;
    }

    private VerticalLayout buildBrandingPanel() {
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

        logoUrlField = new TextField(I18n.t("settings.branding.logoUrl"));
        logoUrlField.setPlaceholder(I18n.t("settings.branding.logoUrl.placeholder"));
        faviconUrlField = new TextField(I18n.t("settings.branding.faviconUrl"));
        faviconUrlField.setPlaceholder(I18n.t("settings.branding.faviconUrl.placeholder"));
        primaryColorField = new TextField(I18n.t("settings.branding.primaryColor"));
        primaryColorField.setPlaceholder("#2563eb");
        secondaryColorField = new TextField(I18n.t("settings.branding.secondaryColor"));
        secondaryColorField.setPlaceholder("#0891b2");
        loginBackgroundField = new TextField(I18n.t("settings.branding.loginBackground"));
        loginBackgroundField.setPlaceholder(I18n.t("settings.branding.loginBackground.placeholder"));
        showPoweredByCheck = new Checkbox(I18n.t("settings.branding.showPoweredBy"));

        form.add(logoUrlField, faviconUrlField);
        form.add(primaryColorField, secondaryColorField);
        form.add(loginBackgroundField);
        form.setColspan(loginBackgroundField, 2);
        form.add(showPoweredByCheck);
        form.setColspan(showPoweredByCheck, 2);

        container.add(form);
        return container;
    }

    private VerticalLayout buildNotificationsPanel() {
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

        emailNotificationsCheck = new Checkbox(I18n.t("settings.notifications.email"));
        pushNotificationsCheck = new Checkbox(I18n.t("settings.notifications.push"));
        smsNotificationsCheck = new Checkbox(I18n.t("settings.notifications.sms"));
        notificationLevelCombo = new ComboBox<>(I18n.t("settings.notifications.level"));
        notificationLevelCombo.setItems("ALL", "IMPORTANT_ONLY", "NONE");
        emailSenderField = new TextField(I18n.t("settings.notifications.emailSender"));
        emailSenderField.setPlaceholder(I18n.t("settings.notifications.emailSender.placeholder"));
        emailReplyToField = new TextField(I18n.t("settings.notifications.emailReplyTo"));
        emailReplyToField.setPlaceholder(I18n.t("settings.notifications.emailReplyTo.placeholder"));
        smsProviderField = new TextField(I18n.t("settings.notifications.smsProvider"));
        smsProviderField.setPlaceholder(I18n.t("settings.notifications.smsProvider.placeholder"));
        smsApiKeyField = new PasswordField(I18n.t("settings.notifications.smsApiKey"));
        smsApiKeyField.setPlaceholder(I18n.t("settings.notifications.smsApiKey.placeholder"));

        form.add(emailNotificationsCheck, pushNotificationsCheck);
        form.add(smsNotificationsCheck, notificationLevelCombo);
        form.add(emailSenderField, emailReplyToField);
        form.add(smsProviderField, smsApiKeyField);

        container.add(form);
        return container;
    }

    private VerticalLayout buildSecurityPanel() {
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

        sessionTimeoutField = new IntegerField(I18n.t("settings.security.sessionTimeout"));
        sessionTimeoutField.setPlaceholder(I18n.t("settings.security.sessionTimeout.placeholder"));
        sessionTimeoutField.setSuffixComponent(new Span("min"));
        sessionTimeoutField.setMin(5);
        sessionTimeoutField.setMax(240);

        maxLoginAttemptsField = new IntegerField(I18n.t("settings.security.maxLoginAttempts"));
        maxLoginAttemptsField.setMin(1);
        maxLoginAttemptsField.setMax(20);

        twoFactorCheck = new Checkbox(I18n.t("settings.security.twoFactor"));
        passwordPolicyCombo = new ComboBox<>(I18n.t("settings.security.passwordPolicy"));
        passwordPolicyCombo.setItems("LOW", "MEDIUM", "STRONG");

        passwordMinLengthField = new IntegerField(I18n.t("settings.security.passwordMinLength"));
        passwordMinLengthField.setMin(6);
        passwordMinLengthField.setMax(20);
        lockoutDurationField = new IntegerField(I18n.t("settings.security.lockoutDuration"));
        lockoutDurationField.setSuffixComponent(new Span("min"));
        lockoutDurationField.setMin(1);
        lockoutDurationField.setMax(120);

        requireSpecialCharCheck = new Checkbox(I18n.t("settings.security.requireSpecialChar"));
        requireNumberCheck = new Checkbox(I18n.t("settings.security.requireNumber"));
        requireUppercaseCheck = new Checkbox(I18n.t("settings.security.requireUppercase"));

        form.add(sessionTimeoutField, maxLoginAttemptsField);
        form.add(twoFactorCheck, passwordPolicyCombo);
        form.add(passwordMinLengthField, lockoutDurationField);
        form.add(requireSpecialCharCheck, requireNumberCheck);
        form.add(requireUppercaseCheck);
        form.setColspan(requireUppercaseCheck, 2);

        container.add(form);
        return container;
    }

    private VerticalLayout buildIntegrationsPanel() {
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

        apiKeyField = new TextField(I18n.t("settings.integrations.apiKey"));
        apiKeyField.setPlaceholder(I18n.t("settings.integrations.apiKey.placeholder"));
        apiSecretField = new PasswordField(I18n.t("settings.integrations.apiSecret"));
        apiSecretField.setPlaceholder(I18n.t("settings.integrations.apiSecret.placeholder"));
        webhookUrlField = new TextField(I18n.t("settings.integrations.webhookUrl"));
        webhookUrlField.setPlaceholder(I18n.t("settings.integrations.webhookUrl.placeholder"));
        externalSystemField = new TextField(I18n.t("settings.integrations.externalSystem"));
        externalSystemField.setPlaceholder(I18n.t("settings.integrations.externalSystem.placeholder"));
        syncEnabledCheck = new Checkbox(I18n.t("settings.integrations.syncEnabled"));
        syncFrequencyCombo = new ComboBox<>(I18n.t("settings.integrations.syncFrequency"));
        syncFrequencyCombo.setItems("DAILY", "WEEKLY", "MONTHLY");
        syncEndpointField = new TextField(I18n.t("settings.integrations.syncEndpoint"));
        syncEndpointField.setPlaceholder(I18n.t("settings.integrations.syncEndpoint.placeholder"));
        allowPublicApiCheck = new Checkbox(I18n.t("settings.integrations.allowPublicApi"));

        form.add(apiKeyField, apiSecretField);
        form.add(webhookUrlField, externalSystemField);
        form.add(syncEnabledCheck, syncFrequencyCombo);
        form.add(syncEndpointField);
        form.setColspan(syncEndpointField, 2);
        form.add(allowPublicApiCheck);
        form.setColspan(allowPublicApiCheck, 2);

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
        reportFormatCombo.setItems("PDF", "CSV", "XLSX", "HTML");
        defaultTemplateField = new TextField(I18n.t("settings.reports.defaultTemplate"));
        defaultTemplateField.setPlaceholder(I18n.t("settings.reports.defaultTemplate.placeholder"));
        autoGenerateCheck = new Checkbox(I18n.t("settings.reports.autoGenerate"));
        includeLogoCheck = new Checkbox(I18n.t("settings.reports.includeLogo"));
        reportFooterField = new TextField(I18n.t("settings.reports.footer"));
        reportFooterField.setPlaceholder(I18n.t("settings.reports.footer.placeholder"));
        reportWatermarkField = new TextField(I18n.t("settings.reports.watermark"));
        reportWatermarkField.setPlaceholder(I18n.t("settings.reports.watermark.placeholder"));

        form.add(reportFormatCombo, defaultTemplateField);
        form.add(autoGenerateCheck, includeLogoCheck);
        form.add(reportFooterField);
        form.setColspan(reportFooterField, 2);
        form.add(reportWatermarkField);
        form.setColspan(reportWatermarkField, 2);

        container.add(form);
        return container;
    }

    private VerticalLayout buildUIPanel() {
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

        defaultThemeCombo = new ComboBox<>(I18n.t("settings.ui.defaultTheme"));
        defaultThemeCombo.setItems("LIGHT", "DARK", "SYSTEM");
        compactLayoutCheck = new Checkbox(I18n.t("settings.ui.compactLayout"));
        showTipsCheck = new Checkbox(I18n.t("settings.ui.showTips"));
        menuCollapseCombo = new ComboBox<>(I18n.t("settings.ui.menuCollapseMode"));
        menuCollapseCombo.setItems("EXPANDED", "COLLAPSED", "AUTO");

        form.add(defaultThemeCombo, compactLayoutCheck);
        form.add(showTipsCheck, menuCollapseCombo);

        container.add(form);
        return container;
    }

    private VerticalLayout buildAdvancedPanel() {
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

        debugModeCheck = new Checkbox(I18n.t("settings.advanced.debugMode"));
        logLevelCombo = new ComboBox<>(I18n.t("settings.advanced.logLevel"));
        logLevelCombo.setItems("TRACE", "DEBUG", "INFO", "WARN", "ERROR");
        auditTrailCheck = new Checkbox(I18n.t("settings.advanced.auditTrail"));
        dataRetentionField = new IntegerField(I18n.t("settings.advanced.dataRetentionDays"));
        dataRetentionField.setMin(1);
        dataRetentionField.setMax(3650);
        dataRetentionField.setSuffixComponent(new Span("jours"));
        backupScheduleCombo = new ComboBox<>(I18n.t("settings.advanced.backupSchedule"));
        backupScheduleCombo.setItems("DAILY", "WEEKLY", "MONTHLY", "NONE");
        systemEmailField = new TextField(I18n.t("settings.advanced.systemEmail"));
        systemEmailField.setPlaceholder(I18n.t("settings.advanced.systemEmail.placeholder"));
        cachingCheck = new Checkbox(I18n.t("settings.advanced.enableCaching"));

        form.add(debugModeCheck, logLevelCombo);
        form.add(auditTrailCheck);
        form.setColspan(auditTrailCheck, 2);
        form.add(dataRetentionField);
        form.setColspan(dataRetentionField, 2);
        form.add(backupScheduleCombo, systemEmailField);
        form.add(cachingCheck);
        form.setColspan(cachingCheck, 2);

        container.add(form);
        return container;
    }

    // ─── Binder ─────────────────────────────────────────────────────────────

    private void bindFields() {
        // General
        binder.forField(siteNameField)
                .asRequired(I18n.t("settings.error.siteName.required"))
                .bind(SettingsDto::getSiteName, SettingsDto::setSiteName);
        binder.forField(siteShortNameField)
                .withValidator(new StringLengthValidator(I18n.t("settings.error.siteShortName.length"), 2, 10))
                .bind(SettingsDto::getSiteShortName, SettingsDto::setSiteShortName);
        binder.forField(languageCombo).bind(SettingsDto::getDefaultLanguage, SettingsDto::setDefaultLanguage);
        binder.forField(timezoneCombo).bind(SettingsDto::getTimezone, SettingsDto::setTimezone);
        binder.forField(dateFormatCombo).bind(SettingsDto::getDateFormat, SettingsDto::setDateFormat);
        binder.forField(timeFormatCombo).bind(SettingsDto::getTimeFormat, SettingsDto::setTimeFormat);
        binder.forField(maintenanceCheckbox).bind(SettingsDto::isMaintenanceMode, SettingsDto::setMaintenanceMode);
        binder.forField(maintenanceMessageField).bind(SettingsDto::getMaintenanceMessage, SettingsDto::setMaintenanceMessage);

        // Branding
        binder.forField(logoUrlField).bind(SettingsDto::getLogoUrl, SettingsDto::setLogoUrl);
        binder.forField(faviconUrlField).bind(SettingsDto::getFaviconUrl, SettingsDto::setFaviconUrl);
        binder.forField(primaryColorField)
                .withValidator((value, ctx) -> {
                    if (value != null && !value.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$")) {
                        return ValidationResult.error(I18n.t("settings.error.invalidColor"));
                    }
                    return ValidationResult.ok();
                })
                .bind(SettingsDto::getPrimaryColor, SettingsDto::setPrimaryColor);
        binder.forField(secondaryColorField)
                .withValidator((value, ctx) -> {
                    if (value != null && !value.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$")) {
                        return ValidationResult.error(I18n.t("settings.error.invalidColor"));
                    }
                    return ValidationResult.ok();
                })
                .bind(SettingsDto::getSecondaryColor, SettingsDto::setSecondaryColor);
        binder.forField(loginBackgroundField).bind(SettingsDto::getLoginBackgroundImage, SettingsDto::setLoginBackgroundImage);
        binder.forField(showPoweredByCheck).bind(SettingsDto::isShowPoweredBy, SettingsDto::setShowPoweredBy);

        // Notifications
        binder.forField(emailNotificationsCheck).bind(SettingsDto::isEmailNotifications, SettingsDto::setEmailNotifications);
        binder.forField(pushNotificationsCheck).bind(SettingsDto::isPushNotifications, SettingsDto::setPushNotifications);
        binder.forField(smsNotificationsCheck).bind(SettingsDto::isSmsNotifications, SettingsDto::setSmsNotifications);
        binder.forField(notificationLevelCombo).bind(SettingsDto::getNotificationLevel, SettingsDto::setNotificationLevel);
        binder.forField(emailSenderField)
                .withValidator((value, ctx) -> {
                    if (value != null && !value.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                        return ValidationResult.error(I18n.t("settings.error.invalidEmail"));
                    }
                    return ValidationResult.ok();
                })
                .bind(SettingsDto::getEmailSender, SettingsDto::setEmailSender);
        binder.forField(emailReplyToField)
                .withValidator((value, ctx) -> {
                    if (value != null && !value.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                        return ValidationResult.error(I18n.t("settings.error.invalidEmail"));
                    }
                    return ValidationResult.ok();
                })
                .bind(SettingsDto::getEmailReplyTo, SettingsDto::setEmailReplyTo);
        binder.forField(smsProviderField).bind(SettingsDto::getSmsProvider, SettingsDto::setSmsProvider);
        binder.forField(smsApiKeyField).bind(SettingsDto::getSmsApiKey, SettingsDto::setSmsApiKey);

        // Security
        binder.forField(sessionTimeoutField)
                .withValidator(new IntegerRangeValidator(I18n.t("settings.error.sessionTimeout.range"), 5, 240))
                .bind(SettingsDto::getSessionTimeoutMinutes, SettingsDto::setSessionTimeoutMinutes);
        binder.forField(maxLoginAttemptsField)
                .withValidator(new IntegerRangeValidator(I18n.t("settings.error.maxLoginAttempts.range"), 1, 20))
                .bind(SettingsDto::getMaxLoginAttempts, SettingsDto::setMaxLoginAttempts);
        binder.forField(twoFactorCheck).bind(SettingsDto::isTwoFactorAuthRequired, SettingsDto::setTwoFactorAuthRequired);
        binder.forField(passwordPolicyCombo).bind(SettingsDto::getPasswordPolicy, SettingsDto::setPasswordPolicy);
        binder.forField(passwordMinLengthField)
                .withValidator(new IntegerRangeValidator(I18n.t("settings.error.passwordMinLength.range"), 6, 20))
                .bind(SettingsDto::getPasswordMinLength, SettingsDto::setPasswordMinLength);
        binder.forField(requireSpecialCharCheck).bind(SettingsDto::isRequireSpecialChar, SettingsDto::setRequireSpecialChar);
        binder.forField(requireNumberCheck).bind(SettingsDto::isRequireNumber, SettingsDto::setRequireNumber);
        binder.forField(requireUppercaseCheck).bind(SettingsDto::isRequireUppercase, SettingsDto::setRequireUppercase);
        binder.forField(lockoutDurationField)
                .withValidator(new IntegerRangeValidator(I18n.t("settings.error.lockoutDuration.range"), 1, 120))
                .bind(SettingsDto::getLockoutDurationMinutes, SettingsDto::setLockoutDurationMinutes);

        // Integrations
        binder.forField(apiKeyField).bind(SettingsDto::getApiKey, SettingsDto::setApiKey);
        binder.forField(apiSecretField).bind(SettingsDto::getApiSecret, SettingsDto::setApiSecret);
        binder.forField(webhookUrlField)
                .withValidator((value, ctx) -> {
                    if (value != null && !value.isEmpty() && !value.startsWith("http")) {
                        return ValidationResult.error(I18n.t("settings.error.invalidUrl"));
                    }
                    return ValidationResult.ok();
                })
                .bind(SettingsDto::getWebhookUrl, SettingsDto::setWebhookUrl);
        binder.forField(externalSystemField).bind(SettingsDto::getExternalSystem, SettingsDto::setExternalSystem);
        binder.forField(syncEnabledCheck).bind(SettingsDto::isSyncEnabled, SettingsDto::setSyncEnabled);
        binder.forField(syncFrequencyCombo).bind(SettingsDto::getSyncFrequency, SettingsDto::setSyncFrequency);
        binder.forField(syncEndpointField).bind(SettingsDto::getSyncEndpoint, SettingsDto::setSyncEndpoint);
        binder.forField(allowPublicApiCheck).bind(SettingsDto::isAllowPublicApi, SettingsDto::setAllowPublicApi);

        // Reports
        binder.forField(reportFormatCombo).bind(SettingsDto::getDefaultReportFormat, SettingsDto::setDefaultReportFormat);
        binder.forField(defaultTemplateField).bind(SettingsDto::getDefaultTemplate, SettingsDto::setDefaultTemplate);
        binder.forField(autoGenerateCheck).bind(SettingsDto::isAutoGenerateReports, SettingsDto::setAutoGenerateReports);
        binder.forField(reportFooterField).bind(SettingsDto::getReportFooter, SettingsDto::setReportFooter);
        binder.forField(includeLogoCheck).bind(SettingsDto::isIncludeSchoolLogoInReport, SettingsDto::setIncludeSchoolLogoInReport);
        binder.forField(reportWatermarkField).bind(SettingsDto::getReportWatermark, SettingsDto::setReportWatermark);

        // UI
        binder.forField(defaultThemeCombo).bind(SettingsDto::getDefaultTheme, SettingsDto::setDefaultTheme);
        binder.forField(compactLayoutCheck).bind(SettingsDto::isCompactLayout, SettingsDto::setCompactLayout);
        binder.forField(showTipsCheck).bind(SettingsDto::isShowTips, SettingsDto::setShowTips);
        binder.forField(menuCollapseCombo).bind(SettingsDto::getMenuCollapseMode, SettingsDto::setMenuCollapseMode);

        // Advanced
        binder.forField(debugModeCheck).bind(SettingsDto::isDebugMode, SettingsDto::setDebugMode);
        binder.forField(logLevelCombo).bind(SettingsDto::getLogLevel, SettingsDto::setLogLevel);
        binder.forField(auditTrailCheck).bind(SettingsDto::isEnableAuditTrail, SettingsDto::setEnableAuditTrail);
        binder.forField(dataRetentionField)
                .withValidator(new IntegerRangeValidator(I18n.t("settings.error.dataRetention.range"), 1, 3650))
                .bind(SettingsDto::getDataRetentionDays, SettingsDto::setDataRetentionDays);
        binder.forField(backupScheduleCombo).bind(SettingsDto::getBackupSchedule, SettingsDto::setBackupSchedule);
        binder.forField(systemEmailField)
                .withValidator((value, ctx) -> {
                    if (value != null && !value.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                        return ValidationResult.error(I18n.t("settings.error.invalidEmail"));
                    }
                    return ValidationResult.ok();
                })
                .bind(SettingsDto::getSystemEmail, SettingsDto::setSystemEmail);
        binder.forField(cachingCheck).bind(SettingsDto::isEnableCaching, SettingsDto::setEnableCaching);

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