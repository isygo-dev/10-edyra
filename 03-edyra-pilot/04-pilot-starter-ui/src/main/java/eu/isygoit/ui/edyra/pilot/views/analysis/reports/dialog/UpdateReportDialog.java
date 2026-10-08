package eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.enums.IEnumReportType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.analysis.reports.ReportView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class UpdateReportDialog extends PilotActionDialog {

    private final ReportView parentView;
    private final ReportServiceApi service;
    private final ReportDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<IEnumReportType.Types> typeCombo;
    private TextArea descriptionArea;
    private TextField parametersField;
    private ComboBox<String> scheduleCombo;
    private TextField recipientsField;
    private ComboBox<String> formatCombo;

    public UpdateReportDialog(ReportView parentView, ReportServiceApi service,
                              ReportDto original, Runnable onSuccess) {
        super(I18n.t("report.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("report.dialog.update.button"));
        setWidth("650px");

        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("report.field.name"));
        nameField.setRequired(true);

        typeCombo = new ComboBox<>(I18n.t("report.field.type"));
        typeCombo.setItems(IEnumReportType.Types.values());
        typeCombo.setItemLabelGenerator(type ->
                I18n.t("report.type." + type.name()));
        typeCombo.setRequired(true);

        descriptionArea = new TextArea(I18n.t("report.field.description"));

        parametersField = new TextField(I18n.t("report.field.parameters"));

        scheduleCombo = new ComboBox<>(I18n.t("report.field.schedule"));
        scheduleCombo.setItems("NONE", "DAILY", "WEEKLY", "MONTHLY", "QUARTERLY", "YEARLY");
        scheduleCombo.setItemLabelGenerator(schedule ->
                I18n.t("report.schedule." + schedule));
        scheduleCombo.setRequired(true);

        recipientsField = new TextField(I18n.t("report.field.recipients"));

        formatCombo = new ComboBox<>(I18n.t("report.field.format"));
        formatCombo.setItems("PDF", "CSV", "EXCEL");
        formatCombo.setItemLabelGenerator(format ->
                I18n.t("report.format." + format));
        formatCombo.setRequired(true);

        form.add(nameField, typeCombo, descriptionArea, parametersField, scheduleCombo, recipientsField, formatCombo);
        add(form);
    }

    private void prefillData() {
        nameField.setValue(original.getName());
        typeCombo.setValue(original.getType());
        descriptionArea.setValue(original.getDescription());
        Object raw = original.getParameters() != null ? original.getParameters().get("raw") : null;
        parametersField.setValue(raw != null ? raw.toString() : "");
        scheduleCombo.setValue(original.getSchedule() != null ? original.getSchedule() : "NONE");
        recipientsField.setValue(original.getRecipients() != null ? String.join(", ", original.getRecipients()) : "");
        formatCombo.setValue(original.getFormat());
    }

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("report.error.name.required"));
            return false;
        }
        if (typeCombo.getValue() == null) {
            append(I18n.t("report.error.type.required"));
            return false;
        }
        if (scheduleCombo.getValue() == null) {
            append(I18n.t("report.error.schedule.required"));
            return false;
        }
        if (formatCombo.getValue() == null) {
            append(I18n.t("report.error.format.required"));
            return false;
        }

        original.setName(nameField.getValue().trim());
        original.setType(typeCombo.getValue());
        original.setDescription(descriptionArea.getValue());
        original.setParameters(Map.of("raw", parametersField.getValue()));
        original.setSchedule(scheduleCombo.getValue());
        original.setRecipients(recipientsField.getValue().isBlank() ? List.of() : Arrays.asList(recipientsField.getValue().split(",")));
        original.setFormat(formatCombo.getValue());

        try {
            service.create(original);
            append(I18n.t("report.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("report.dialog.update.error", e.getMessage()));
            return false;
        }
    }
}