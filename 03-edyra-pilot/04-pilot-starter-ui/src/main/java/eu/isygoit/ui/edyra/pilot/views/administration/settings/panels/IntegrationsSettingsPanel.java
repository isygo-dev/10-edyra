package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.ValidationResult;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

public class IntegrationsSettingsPanel extends BaseSettingsPanel {

    private TextField apiKeyField;
    private PasswordField apiSecretField;
    private TextField webhookUrlField;
    private TextField externalSystemField;
    private Checkbox syncEnabledCheck;
    private ComboBox<String> syncFrequencyCombo;
    private TextField syncEndpointField;
    private Checkbox allowPublicApiCheck;

    public IntegrationsSettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected String getTitleKey() {
        return "settings.integrations.title";
    }

    @Override
    protected void buildForm() {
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

        add(form);
    }

    @Override
    protected void bindFields() {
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
    }
}