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
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class CreateReportDialog extends PilotActionDialog {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> PARAMETERS_TYPE = new TypeReference<>() { };

    private final ReportView parentView;
    private final ReportServiceApi service;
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

    public CreateReportDialog(ReportView parentView, ReportServiceApi service, Runnable onSuccess) {
        super(I18n.t("report.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("report.dialog.create.button"));
        setWidth("650px");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("report.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("report.field.name.placeholder"));

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);

        typeCombo = new ComboBox<>(I18n.t("report.field.type"));
        typeCombo.setItems(IEnumReportType.Types.values());
        typeCombo.setItemLabelGenerator(type ->
                I18n.t("report.type." + type.name()));
        typeCombo.setRequired(true);
        typeCombo.setValue(IEnumReportType.Types.ACADEMIC);

        descriptionArea = new TextArea(I18n.t("report.field.description"));
        descriptionArea.setPlaceholder(I18n.t("report.field.description.placeholder"));

        parametersField = new TextArea(I18n.t("report.field.parameters"));
        parametersField.setPlaceholder(I18n.t("report.field.parameters.placeholder"));

        scheduleCombo = new ComboBox<>(I18n.t("report.field.schedule"));
        scheduleCombo.setItems("NONE", "DAILY", "WEEKLY", "MONTHLY", "QUARTERLY", "YEARLY");
        scheduleCombo.setItemLabelGenerator(schedule ->
                I18n.t("report.schedule." + schedule));
        scheduleCombo.setValue("NONE");
        scheduleCombo.setRequired(true);

        recipientsField = new TextField(I18n.t("report.field.recipients"));
        recipientsField.setPlaceholder(I18n.t("report.field.recipients.placeholder"));

        formatCombo = new ComboBox<>(I18n.t("report.field.format"));
        formatCombo.setItems("PDF", "CSV", "EXCEL");
        formatCombo.setItemLabelGenerator(format ->
                I18n.t("report.format." + format));
        formatCombo.setValue("PDF");
        formatCombo.setRequired(true);

        activeCheckbox = new Checkbox(I18n.t("report.field.active"), true);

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
            ReportDto dto = ReportDto.builder()
                    .name(nameField.getValue().trim())
                    .type(typeCombo.getValue())
                    .description(descriptionArea.getValue())
                    .parameters(parseParameters())
                    .schedule(scheduleCombo.getValue())
                    .recipients(recipientsField.getValue().isBlank() ? List.of() : Arrays.asList(recipientsField.getValue().split(",")))
                    .format(formatCombo.getValue())
                    .status(activeCheckbox.getValue()
                            ? IEnumEnabledBinaryStatus.Types.ENABLED
                            : IEnumEnabledBinaryStatus.Types.DISABLED)
                    .build();
            service.create(dto);
            append(I18n.t("report.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("report.dialog.create.error", e.getMessage()));
            return false;
        }
    }
}