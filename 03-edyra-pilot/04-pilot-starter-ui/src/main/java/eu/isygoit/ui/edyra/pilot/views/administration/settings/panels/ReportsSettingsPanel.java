package eu.isygoit.ui.edyra.pilot.views.administration.settings.panels;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.i18n.I18n;

public class ReportsSettingsPanel extends BaseSettingsPanel {

    private ComboBox<String> reportFormatCombo;
    private TextField defaultTemplateField;
    private Checkbox autoGenerateCheck;
    private Checkbox includeLogoCheck;
    private TextField reportFooterField;
    private TextField reportWatermarkField;

    public ReportsSettingsPanel(SettingsDto settings) {
        super(settings);
    }

    @Override
    protected String getTitleKey() {
        return "settings.reports.title";
    }

    @Override
    protected void buildForm() {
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

        add(form);
    }

    @Override
    protected void bindFields() {
        binder.forField(reportFormatCombo).bind(SettingsDto::getDefaultReportFormat, SettingsDto::setDefaultReportFormat);
        binder.forField(defaultTemplateField).bind(SettingsDto::getDefaultTemplate, SettingsDto::setDefaultTemplate);
        binder.forField(autoGenerateCheck).bind(SettingsDto::isAutoGenerateReports, SettingsDto::setAutoGenerateReports);
        binder.forField(reportFooterField).bind(SettingsDto::getReportFooter, SettingsDto::setReportFooter);
        binder.forField(includeLogoCheck).bind(SettingsDto::isIncludeSchoolLogoInReport, SettingsDto::setIncludeSchoolLogoInReport);
        binder.forField(reportWatermarkField).bind(SettingsDto::getReportWatermark, SettingsDto::setReportWatermark);
    }
}