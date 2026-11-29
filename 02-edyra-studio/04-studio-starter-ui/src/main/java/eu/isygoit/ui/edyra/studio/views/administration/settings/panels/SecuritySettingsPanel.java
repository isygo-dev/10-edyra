package eu.isygoit.ui.edyra.studio.views.administration.settings.panels;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

public class SecuritySettingsPanel extends BaseSettingsPanel {

    private IntegerField sessionTimeoutField;
    private IntegerField maxLoginAttemptsField;
    private Checkbox twoFactorCheck;
    private ComboBox<String> passwordPolicyCombo;
    private IntegerField passwordMinLengthField;
    private Checkbox requireSpecialCharCheck;
    private Checkbox requireNumberCheck;
    private Checkbox requireUppercaseCheck;
    private IntegerField lockoutDurationField;

    public SecuritySettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected VaadinIcon getSectionIcon() {
        return VaadinIcon.LOCK;
    }

    @Override
    protected String getSectionTitleKey() {
        return "settings.security.title";
    }

    @Override
    protected void buildForm() {
        sessionTimeoutField = new IntegerField(I18n.t("settings.security.sessionTimeout"));
        sessionTimeoutField.setPlaceholder(I18n.t("settings.security.sessionTimeout.placeholder"));
        sessionTimeoutField.setSuffixComponent(new Span(I18n.t("settings.unit.minutes")));
        sessionTimeoutField.setMin(5);
        sessionTimeoutField.setMax(240);

        maxLoginAttemptsField = new IntegerField(I18n.t("settings.security.maxLoginAttempts"));
        maxLoginAttemptsField.setMin(1);
        maxLoginAttemptsField.setMax(20);

        twoFactorCheck = new Checkbox(I18n.t("settings.security.twoFactor"));
        passwordPolicyCombo = new ComboBox<>(I18n.t("settings.security.passwordPolicy"));
        passwordPolicyCombo.setItems("LOW", "MEDIUM", "STRONG");
        passwordPolicyCombo.setItemLabelGenerator(
                policy -> I18n.t("settings.security.passwordPolicy." + policy));

        passwordMinLengthField = new IntegerField(I18n.t("settings.security.passwordMinLength"));
        passwordMinLengthField.setMin(6);
        passwordMinLengthField.setMax(20);

        lockoutDurationField = new IntegerField(I18n.t("settings.security.lockoutDuration"));
        lockoutDurationField.setSuffixComponent(new Span(I18n.t("settings.unit.minutes")));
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
    }

    @Override
    protected void bindFields() {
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
    }
}