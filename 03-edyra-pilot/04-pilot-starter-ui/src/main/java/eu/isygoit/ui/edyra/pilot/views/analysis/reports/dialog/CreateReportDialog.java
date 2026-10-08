package eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog;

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

public class CreateReportDialog extends PilotActionDialog {

    private final ReportView parentView;
    private final ReportServiceApi service;
    private final Runnable onSuccess;

    private TextField nameField;
    private ComboBox<IEnumReportType.Types> typeCombo;
    private TextArea descriptionArea;
    private TextField parametersField;
    private ComboBox<String> scheduleCombo;
    private TextField recipientsField;
    private ComboBox<String> formatCombo;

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

        typeCombo = new ComboBox<>(I18n.t("report.field.type"));
        typeCombo.setItems(IEnumReportType.Types.values());
        typeCombo.setItemLabelGenerator(type ->
                I18n.t("report.type." + type.name()));
        typeCombo.setRequired(true);
        typeCombo.setValue(IEnumReportType.Types.ACADEMIC);

        descriptionArea = new TextArea(I18n.t("report.field.description"));
        descriptionArea.setPlaceholder(I18n.t("report.field.description.placeholder"));

        parametersField = new TextField(I18n.t("report.field.parameters"));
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

        form.add(nameField, typeCombo, descriptionArea, parametersField, scheduleCombo, recipientsField, formatCombo);
        add(form);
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

        ReportDto dto = ReportDto.builder()
                .name(nameField.getValue().trim())
                .type(typeCombo.getValue())
                .description(descriptionArea.getValue())
                .parameters(Map.of("raw", parametersField.getValue()))
                .schedule(scheduleCombo.getValue())
                .recipients(recipientsField.getValue().isBlank() ? List.of() : Arrays.asList(recipientsField.getValue().split(",")))
                .format(formatCombo.getValue())
                .status(IEnumEnabledBinaryStatus.Types.ENABLED)
                .build();

        try {
            service.create(dto);
            append(I18n.t("report.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("report.dialog.create.error", e.getMessage()));
            return false;
        }
    }
}