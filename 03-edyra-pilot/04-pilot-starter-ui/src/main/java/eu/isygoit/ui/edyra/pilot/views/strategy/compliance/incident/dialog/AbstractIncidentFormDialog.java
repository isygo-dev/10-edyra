package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.incident.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

/**
 * Shared form of the incident create/update dialogs: every editable
 * {@link IncidentDto} field is declared here once, in two sections
 * (identification, follow-up). {@code id} is never shown and {@code code} is
 * always read-only (assigned by the server). Ten fields, so sections but no
 * tabs. Subclasses only decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractIncidentFormDialog extends PilotActionDialog {

    final IncidentServiceApi service;
    private final AnnexServiceApi annexService;
    private final String messagePrefix;

    TextField codeField;
    TextField titleField;
    ComboBox<String> issuerCombo;
    TextArea descriptionField;
    ComboBox<IEnumIncidentSeverity.Types> severityCombo;
    ComboBox<IEnumIncidentStatus.Types> statusCombo;
    DateTimePicker reportedDatePicker;
    DateTimePicker resolvedDatePicker;
    TextField reportedByField;
    TextField assignedToField;
    TextArea resolutionNotesField;

    AbstractIncidentFormDialog(String title,
                               Runnable onSuccess,
                               String messagePrefix,
                               IncidentServiceApi service,
                               AnnexServiceApi annexService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.service = service;
        this.annexService = annexService;
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract IncidentDto target();

    /**
     * Persists the DTO; exceptions are reported by {@link #onOk()}.
     */
    abstract boolean persist(IncidentDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(buildIdentificationSection(), buildFollowUpSection());
        add(root);
    }

    private VerticalLayout buildIdentificationSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("incident.section.identification"), VaadinIcon.WARNING);
        FormLayout form = PilotDialogLayout.responsiveForm();

        codeField = new TextField(I18n.t("incident.field.code"));
        codeField.setReadOnly(true);

        titleField = new TextField(I18n.t("incident.field.title"));
        titleField.setRequired(true);

        issuerCombo = AnnexPickers.picker(
                "incident.field.issuer", "INCISSUER",
                annexService, AnnexPickers.currentLanguage());
        issuerCombo.setRequired(true);

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("incident.field.description")));

        severityCombo = new ComboBox<>(I18n.t("incident.field.severity"));
        severityCombo.setItems(IEnumIncidentSeverity.Types.values());
        severityCombo.setRequired(true);
        severityCombo.setItemLabelGenerator(sev -> I18n.t("incident.severity." + sev.name()));

        statusCombo = new ComboBox<>(I18n.t("incident.field.status"));
        statusCombo.setItems(IEnumIncidentStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(status -> I18n.t("incident.status." + status.name()));

        form.add(codeField, titleField);
        form.add(issuerCombo, severityCombo);
        form.add(descriptionField, 2);
        form.add(statusCombo);
        section.add(form);
        return section;
    }

    private VerticalLayout buildFollowUpSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("incident.section.followup"), VaadinIcon.CLIPBOARD_CHECK);
        FormLayout form = PilotDialogLayout.responsiveForm();

        reportedDatePicker = new DateTimePicker(I18n.t("incident.field.reportedDate"));
        reportedDatePicker.setRequiredIndicatorVisible(true);

        resolvedDatePicker = new DateTimePicker(I18n.t("incident.field.resolvedDate"));

        reportedByField = new TextField(I18n.t("incident.field.reportedBy"));
        reportedByField.setRequired(true);

        assignedToField = new TextField(I18n.t("incident.field.assignedTo"));

        resolutionNotesField = PilotDialogLayout.tall(new TextArea(I18n.t("incident.field.resolutionNotes")));

        form.add(reportedDatePicker, resolvedDatePicker);
        form.add(reportedByField, assignedToField);
        form.add(resolutionNotesField, 2);
        section.add(form);
        return section;
    }

    /**
     * Fills the form from an existing incident (update flow).
     */
    final void fillFrom(IncidentDto dto) {
        codeField.setValue(nvl(dto.getCode()));
        titleField.setValue(nvl(dto.getTitle()));
        AnnexPickers.select(issuerCombo, dto.getIssuer());
        descriptionField.setValue(nvl(dto.getDescription()));
        severityCombo.setValue(dto.getSeverity());
        statusCombo.setValue(dto.getStatus());
        reportedDatePicker.setValue(dto.getReportedDate());
        resolvedDatePicker.setValue(dto.getResolvedDate());
        reportedByField.setValue(nvl(dto.getReportedBy()));
        assignedToField.setValue(nvl(dto.getAssignedTo()));
        resolutionNotesField.setValue(nvl(dto.getResolutionNotes()));
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(IncidentDto dto) {
        dto.setTitle(titleField.getValue().trim());
        dto.setIssuer(issuerCombo.getValue());
        dto.setDescription(descriptionField.getValue());
        dto.setSeverity(severityCombo.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setReportedDate(reportedDatePicker.getValue());
        dto.setResolvedDate(resolvedDatePicker.getValue());
        dto.setReportedBy(reportedByField.getValue().trim());
        dto.setAssignedTo(assignedToField.getValue());
        dto.setResolutionNotes(resolutionNotesField.getValue());
    }

    private boolean isValid() {
        if (titleField.getValue().isBlank()) {
            append(I18n.t("incident.error.title.required"));
            return false;
        }
        if (issuerCombo.getValue() == null || issuerCombo.getValue().isBlank()) {
            append(I18n.t("incident.error.issuer.required"));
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
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        try {
            IncidentDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        }
    }
}
