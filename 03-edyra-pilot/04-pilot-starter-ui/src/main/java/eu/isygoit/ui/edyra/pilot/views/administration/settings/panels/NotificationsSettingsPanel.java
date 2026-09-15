package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.ValidationResult;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

public class NotificationsSettingsPanel extends BaseSettingsPanel {

    private Checkbox emailNotificationsCheck;
    private Checkbox pushNotificationsCheck;
    private Checkbox smsNotificationsCheck;
    private ComboBox<String> notificationLevelCombo;
    private TextField emailSenderField;
    private TextField emailReplyToField;
    private TextField smsProviderField;
    private PasswordField smsApiKeyField;

    public NotificationsSettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected String getTitleKey() {
        return "settings.notifications.title";
    }

    @Override
    protected void buildForm() {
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

        add(form);
    }

    @Override
    protected void bindFields() {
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
    }
}