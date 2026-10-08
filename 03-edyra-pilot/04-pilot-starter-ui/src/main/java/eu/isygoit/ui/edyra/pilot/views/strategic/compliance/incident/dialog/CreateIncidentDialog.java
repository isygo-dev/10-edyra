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

import java.time.LocalDateTime;

/**
 * Dialog for creating a new security incident.
 */
public class CreateIncidentDialog extends PilotActionDialog {

    private final IncidentServiceApi service;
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

    public CreateIncidentDialog(
            IncidentServiceApi service, Runnable onSuccess) {
        super(I18n.t("incident.dialog.create.title"), onSuccess);
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("incident.dialog.create.button"));
        setWidth("600px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        codeField = new TextField(I18n.t("incident.field.code"));
        codeField.setPlaceholder(I18n.t("incident.field.code.placeholder"));
        codeField.setReadOnly(true);

        titleField = new TextField(I18n.t("incident.field.title"));
        titleField.setRequired(true);

        descriptionField = new TextArea(I18n.t("incident.field.description"));
        descriptionField.setWidthFull();

        severityCombo = new ComboBox<>(I18n.t("incident.field.severity"));
        severityCombo.setItems(IEnumIncidentSeverity.Types.values());
        severityCombo.setRequired(true);
        severityCombo.setValue(IEnumIncidentSeverity.Types.MEDIUM);
        severityCombo.setItemLabelGenerator(sev -> I18n.t("incident.severity." + sev.name()));

        statusCombo = new ComboBox<>(I18n.t("incident.field.status"));
        statusCombo.setItems(IEnumIncidentStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setValue(IEnumIncidentStatus.Types.REPORTED);
        statusCombo.setItemLabelGenerator(status -> I18n.t("incident.status." + status.name()));

        reportedDatePicker = new DateTimePicker(I18n.t("incident.field.reportedDate"));
        reportedDatePicker.setValue(LocalDateTime.now());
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
            IncidentDto dto = IncidentDto.builder()
                    .code(codeField.getValue())
                    .title(titleField.getValue().trim())
                    .description(descriptionField.getValue())
                    .severity(severityCombo.getValue())
                    .status(statusCombo.getValue())
                    .reportedDate(reportedDatePicker.getValue())
                    .resolvedDate(resolvedDatePicker.getValue())
                    .reportedBy(reportedByField.getValue().trim())
                    .assignedTo(assignedToField.getValue())
                    .resolutionNotes(resolutionNotesField.getValue())
                    .build();
            service.create(dto);
            append(I18n.t("incident.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("incident.dialog.create.error", e.getMessage()));
            return false;
        }
    }
}