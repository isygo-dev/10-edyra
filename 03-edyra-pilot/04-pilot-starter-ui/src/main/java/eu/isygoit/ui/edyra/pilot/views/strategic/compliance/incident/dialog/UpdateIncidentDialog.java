package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.incident.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

public class UpdateIncidentDialog extends PilotActionDialog {

    private final IncidentServiceApi service;
    private final IncidentDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField titleField;
    private TextArea descriptionField;
    private ComboBox<IEnumIncidentSeverity.Types> severityCombo;
    private ComboBox<IEnumIncidentStatus.Types> statusCombo;
    private DateTimePicker reportedDatePicker;
    private DateTimePicker resolvedDatePicker;
    private TextField reportedByField;
    private TextField assignedToField;
    private TextArea resolutionNotesField;

    public UpdateIncidentDialog(
            IncidentServiceApi service, IncidentDto original, Runnable onSuccess) {
        super(I18n.t("incident.dialog.update.title", original.getCode() + " - " + original.getTitle()), onSuccess);
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("incident.dialog.update.button"));
        setWidth("600px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
        prefill();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        codeField = new TextField(I18n.t("incident.field.code"));
        codeField.setReadOnly(true);
        titleField = new TextField(I18n.t("incident.field.title"));
        titleField.setRequired(true);
        descriptionField = new TextArea(I18n.t("incident.field.description"));
        descriptionField.setWidthFull();
        severityCombo = new ComboBox<>(I18n.t("incident.field.severity"));
        severityCombo.setItems(IEnumIncidentSeverity.Types.values());
        severityCombo.setRequired(true);
        severityCombo.setItemLabelGenerator(sev -> I18n.t("incident.severity." + sev.name()));
        statusCombo = new ComboBox<>(I18n.t("incident.field.status"));
        statusCombo.setItems(IEnumIncidentStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(status -> I18n.t("incident.status." + status.name()));
        reportedDatePicker = new DateTimePicker(I18n.t("incident.field.reportedDate"));
        reportedDatePicker.setRequiredIndicatorVisible(true);
        resolvedDatePicker = new DateTimePicker(I18n.t("incident.field.resolvedDate"));
        reportedByField = new TextField(I18n.t("incident.field.reportedBy"));
        reportedByField.setRequired(true);
        assignedToField = new TextField(I18n.t("incident.field.assignedTo"));
        resolutionNotesField = new TextArea(I18n.t("incident.field.resolutionNotes"));
        resolutionNotesField.setWidthFull();

        form.add(codeField, titleField);
        form.add(descriptionField, 2);
        form.add(severityCombo, statusCombo);
        form.add(reportedDatePicker, resolvedDatePicker);
        form.add(reportedByField, assignedToField);
        form.add(resolutionNotesField, 2);
        add(form);
    }

    private void prefill() {
        codeField.setValue(original.getCode());
        titleField.setValue(original.getTitle());
        descriptionField.setValue(original.getDescription());
        severityCombo.setValue(original.getSeverity());
        statusCombo.setValue(original.getStatus());
        reportedDatePicker.setValue(original.getReportedDate());
        resolvedDatePicker.setValue(original.getResolvedDate());
        reportedByField.setValue(original.getReportedBy());
        assignedToField.setValue(original.getAssignedTo());
        resolutionNotesField.setValue(original.getResolutionNotes());
    }

    @Override
    protected boolean onOk() {
        if (titleField.getValue().isBlank()) {
            append(I18n.t("incident.error.title.required"));
            return false;
        }
        if (severityCombo.getValue() == null) {
            append(I18n.t("incident.error.severity.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("incident.error.status.required"));
            return false;
        }
        if (reportedDatePicker.getValue() == null) {
            append(I18n.t("incident.error.reportedDate.required"));
            return false;
        }
        if (reportedByField.getValue().isBlank()) {
            append(I18n.t("incident.error.reportedBy.required"));
            return false;
        }

        try {
            original.setCode(codeField.getValue());
            original.setTitle(titleField.getValue().trim());
            original.setDescription(descriptionField.getValue());
            original.setSeverity(severityCombo.getValue());
            original.setStatus(statusCombo.getValue());
            original.setReportedDate(reportedDatePicker.getValue());
            original.setResolvedDate(resolvedDatePicker.getValue());
            original.setReportedBy(reportedByField.getValue().trim());
            original.setAssignedTo(assignedToField.getValue());
            original.setResolutionNotes(resolutionNotesField.getValue());
            service.create(original);
            append(I18n.t("incident.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("incident.dialog.update.error", e.getMessage()));
            return false;
        }
    }
}