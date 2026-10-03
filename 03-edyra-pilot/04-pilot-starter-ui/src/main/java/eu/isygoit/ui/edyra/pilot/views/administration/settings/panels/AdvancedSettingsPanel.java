package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

public class AdvancedSettingsPanel extends BaseSettingsPanel {

    private Checkbox debugModeCheck;
    private ComboBox<String> logLevelCombo;
    private Checkbox auditTrailCheck;
    private IntegerField dataRetentionField;
    private ComboBox<String> backupScheduleCombo;
    private TextField systemEmailField;
    private Checkbox cachingCheck;

    public AdvancedSettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected VaadinIcon getSectionIcon() {
        return VaadinIcon.TOOLS;
    }

    @Override
    protected String getSectionTitleKey() {
        return "settings.advanced.title";
    }

    @Override
    protected void buildForm() {
        debugModeCheck = new Checkbox(I18n.t("settings.advanced.debugMode"));

        logLevelCombo = new ComboBox<>(I18n.t("settings.advanced.logLevel"));
        logLevelCombo.setItems("TRACE", "DEBUG", "INFO", "WARN", "ERROR");
        logLevelCombo.setItemLabelGenerator(
                level -> I18n.t("settings.advanced.logLevel." + level));

        auditTrailCheck = new Checkbox(I18n.t("settings.advanced.auditTrail"));

        dataRetentionField = new IntegerField(I18n.t("settings.advanced.dataRetentionDays"));
        dataRetentionField.setMin(1);
        dataRetentionField.setMax(3650);
        dataRetentionField.setSuffixComponent(new Span(I18n.t("settings.unit.days")));

        backupScheduleCombo = new ComboBox<>(I18n.t("settings.advanced.backupSchedule"));
        backupScheduleCombo.setItems("DAILY", "WEEKLY", "MONTHLY", "NONE");
        backupScheduleCombo.setItemLabelGenerator(
                schedule -> I18n.t("settings.advanced.backupSchedule." + schedule));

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
    }

    @Override
    protected void bindFields() {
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
    }
}