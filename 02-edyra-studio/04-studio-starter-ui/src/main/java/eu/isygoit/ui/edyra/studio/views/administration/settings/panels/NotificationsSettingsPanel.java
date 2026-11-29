package eu.isygoit.ui.edyra.studio.views.administration.settings.panels;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.validation.CommonValidators;

public class NotificationsSettingsPanel extends BaseSettingsPanel {

    private Checkbox emailNotificationsCheck;
    private Checkbox pushNotificationsCheck;
    private Checkbox smsNotificationsCheck;
    private ComboBox<String> notificationLevelCombo;
    private EmailField emailSenderField;
    private EmailField emailReplyToField;
    private TextField smsProviderField;
    private PasswordField smsApiKeyField;

    public NotificationsSettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected VaadinIcon getSectionIcon() {
        return VaadinIcon.BELL;
    }

    @Override
    protected String getSectionTitleKey() {
        return "settings.notifications.title";
    }

    @Override
    protected void buildForm() {
        emailNotificationsCheck = new Checkbox(I18n.t("settings.notifications.email"));
        pushNotificationsCheck = new Checkbox(I18n.t("settings.notifications.push"));
        smsNotificationsCheck = new Checkbox(I18n.t("settings.notifications.sms"));

        notificationLevelCombo = new ComboBox<>(I18n.t("settings.notifications.level"));
        notificationLevelCombo.setItems("ALL", "IMPORTANT_ONLY", "NONE");
        notificationLevelCombo.setItemLabelGenerator(
                level -> I18n.t("settings.notifications.level." + level));

        emailSenderField = new EmailField(I18n.t("settings.notifications.emailSender"));
        emailSenderField.setPlaceholder(I18n.t("settings.notifications.emailSender.placeholder"));

        emailReplyToField = new EmailField(I18n.t("settings.notifications.emailReplyTo"));
        emailReplyToField.setPlaceholder(I18n.t("settings.notifications.emailReplyTo.placeholder"));

        smsProviderField = new TextField(I18n.t("settings.notifications.smsProvider"));
        smsProviderField.setPlaceholder(I18n.t("settings.notifications.smsProvider.placeholder"));

        smsApiKeyField = new PasswordField(I18n.t("settings.notifications.smsApiKey"));
        smsApiKeyField.setPlaceholder(I18n.t("settings.notifications.smsApiKey.placeholder"));

        form.add(emailNotificationsCheck, pushNotificationsCheck);
        form.add(smsNotificationsCheck, notificationLevelCombo);
        form.add(emailSenderField, emailReplyToField);
        form.add(smsProviderField, smsApiKeyField);
    }

    @Override
    protected void bindFields() {
        binder.forField(emailNotificationsCheck).bind(SettingsDto::isEmailNotifications, SettingsDto::setEmailNotifications);
        binder.forField(pushNotificationsCheck).bind(SettingsDto::isPushNotifications, SettingsDto::setPushNotifications);
        binder.forField(smsNotificationsCheck).bind(SettingsDto::isSmsNotifications, SettingsDto::setSmsNotifications);
        binder.forField(notificationLevelCombo).bind(SettingsDto::getNotificationLevel, SettingsDto::setNotificationLevel);
        binder.forField(emailSenderField)
                .withValidator(CommonValidators.email(I18n.t("settings.error.invalidEmail")))
                .bind(SettingsDto::getEmailSender, SettingsDto::setEmailSender);
        binder.forField(emailReplyToField)
                .withValidator(CommonValidators.email(I18n.t("settings.error.invalidEmail")))
                .bind(SettingsDto::getEmailReplyTo, SettingsDto::setEmailReplyTo);
        binder.forField(smsProviderField).bind(SettingsDto::getSmsProvider, SettingsDto::setSmsProvider);
        binder.forField(smsApiKeyField).bind(SettingsDto::getSmsApiKey, SettingsDto::setSmsApiKey);
    }
}