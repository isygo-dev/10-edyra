package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.validator.StringLengthValidator;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

public class GeneralSettingsPanel extends BaseSettingsPanel {

    private TextField siteNameField;
    private TextField siteShortNameField;
    private ComboBox<String> languageCombo;
    private ComboBox<String> timezoneCombo;
    private ComboBox<String> dateFormatCombo;
    private ComboBox<String> timeFormatCombo;
    private Checkbox maintenanceCheckbox;
    private TextArea maintenanceMessageField;

    public GeneralSettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected void buildForm() {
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

        form.add(siteNameField, siteShortNameField);
        form.add(languageCombo, timezoneCombo);
        form.add(dateFormatCombo, timeFormatCombo);
        form.add(maintenanceCheckbox);
        form.setColspan(maintenanceCheckbox, 2);
        form.add(maintenanceMessageField);
        form.setColspan(maintenanceMessageField, 2);

        add(form);
    }

    @Override
    protected void bindFields() {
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
    }
}