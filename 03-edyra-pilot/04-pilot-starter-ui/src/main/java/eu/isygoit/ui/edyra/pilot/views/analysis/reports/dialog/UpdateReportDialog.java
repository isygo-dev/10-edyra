package eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumReportType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.analysis.reports.ReportView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UpdateReportDialog extends PilotActionDialog {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> PARAMETERS_TYPE = new TypeReference<>() { };

    private final ReportView parentView;
    private final ReportServiceApi service;
    private final ReportDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private TextField codeField;
    private ComboBox<IEnumReportType.Types> typeCombo;
    private TextArea descriptionArea;
    private TextArea parametersField;
    private ComboBox<String> scheduleCombo;
    private TextField recipientsField;
    private ComboBox<String> formatCombo;
    private Checkbox activeCheckbox;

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

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);

        typeCombo = new ComboBox<>(I18n.t("report.field.type"));
        typeCombo.setItems(IEnumReportType.Types.values());
        typeCombo.setItemLabelGenerator(type ->
                I18n.t("report.type." + type.name()));
        typeCombo.setRequired(true);

        descriptionArea = new TextArea(I18n.t("report.field.description"));

        parametersField = new TextArea(I18n.t("report.field.parameters"));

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

        activeCheckbox = new Checkbox(I18n.t("report.field.active"));

        form.add(nameField, codeField, typeCombo, descriptionArea, parametersField, scheduleCombo,
                recipientsField, formatCombo, activeCheckbox);
        add(form);
    }

    private Map<String, Object> parseParameters() throws Exception {
        String value = parametersField.getValue();
        if (value == null || value.isBlank()) {
            return new HashMap<>();
        }
        return OBJECT_MAPPER.readValue(value, PARAMETERS_TYPE);
    }

    private void prefillData() {
        nameField.setValue(original.getName());
        codeField.setValue(original.getCode() != null ? original.getCode() : "");
        typeCombo.setValue(original.getType());
        descriptionArea.setValue(original.getDescription());
        try {
            parametersField.setValue(original.getParameters() != null
                    ? OBJECT_MAPPER.writeValueAsString(original.getParameters()) : "{}");
        } catch (Exception e) {
            parametersField.setValue("{}");
        }
        scheduleCombo.setValue(original.getSchedule() != null ? original.getSchedule() : "NONE");
        recipientsField.setValue(original.getRecipients() != null ? String.join(", ", original.getRecipients()) : "");
        formatCombo.setValue(original.getFormat());
        activeCheckbox.setValue(original.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED);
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

        try {
            original.setName(nameField.getValue().trim());
            original.setType(typeCombo.getValue());
            original.setDescription(descriptionArea.getValue());
            original.setParameters(parseParameters());
            original.setSchedule(scheduleCombo.getValue());
            original.setRecipients(recipientsField.getValue().isBlank() ? List.of() : Arrays.asList(recipientsField.getValue().split(",")));
            original.setFormat(formatCombo.getValue());
            original.setStatus(activeCheckbox.getValue()
                    ? IEnumEnabledBinaryStatus.Types.ENABLED
                    : IEnumEnabledBinaryStatus.Types.DISABLED);
            service.create(original);
            append(I18n.t("report.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("report.dialog.update.error", e.getMessage()));
            return false;
        }
    }
}