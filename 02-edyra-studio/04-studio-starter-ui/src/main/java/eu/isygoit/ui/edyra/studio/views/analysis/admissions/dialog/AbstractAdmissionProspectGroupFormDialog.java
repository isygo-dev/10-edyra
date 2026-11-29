package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.dto.data.AdmissionProspectGroupDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionLookups;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectGroupView;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

/**
 * Shared form of the prospect group create/update dialogs: every editable {@link AdmissionProspectGroupDto} field
 * is declared here once, in a single plain form; {@code id} is never shown. Subclasses only decide how the DTO is
 * persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractAdmissionProspectGroupFormDialog extends AbstractEditionDialog {

    final AdmissionProspectGroupView parentView;
    final AdmissionProspectGroupServiceApi service;
    private final AdmissionLookups lookups;
    private final String messagePrefix;

    TextField groupNameField;
    TextField organizationField;
    TextField cohortField;
    TextField sourceField;
    TextField campaignField;
    DatePicker inquiryDateField;
    DatePicker visitDateField;
    IntegerField expectedSizeField;
    TextField coordinatorNameField;
    EmailField coordinatorEmailField;
    TextField coordinatorPhoneField;
    ComboBox<StaffMinDto> ownerCombo;
    ComboBox<IEnumGroupStatus.Types> statusCombo;
    TextArea notesField;

    AbstractAdmissionProspectGroupFormDialog(String title, Runnable onSuccess, String messagePrefix,
                                             AdmissionProspectGroupView parentView,
                                             AdmissionProspectGroupServiceApi service, AdmissionLookups lookups) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
        this.lookups = lookups;
    }

    private static String nz(String value) {
        return value == null ? "" : value;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract AdmissionProspectGroupDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(AdmissionProspectGroupDto dto);

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);
        FormLayout form = StudioDialogLayout.responsiveForm();

        groupNameField = required(new TextField(I18n.t("admission.group.field.name")), 150);
        organizationField = new TextField(I18n.t("admission.group.field.organization"));
        organizationField.setMaxLength(150);
        cohortField = required(new TextField(I18n.t("admission.group.field.cohort")), 50);
        sourceField = required(new TextField(I18n.t("admission.group.field.source")), 100);
        campaignField = required(new TextField(I18n.t("admission.group.field.campaign")), 100);
        inquiryDateField = new DatePicker(I18n.t("admission.group.field.inquiry.date"));
        MaskedDatePicker.applyMask(inquiryDateField);
        inquiryDateField.setRequiredIndicatorVisible(true);
        visitDateField = new DatePicker(I18n.t("admission.group.field.visit.date"));
        MaskedDatePicker.applyMask(visitDateField);
        expectedSizeField = new IntegerField(I18n.t("admission.group.field.expected.size"));
        expectedSizeField.setMin(0);
        expectedSizeField.setStepButtonsVisible(true);

        coordinatorNameField = new TextField(I18n.t("admission.group.field.coordinator.name"));
        coordinatorNameField.setMaxLength(120);
        coordinatorEmailField = new EmailField(I18n.t("admission.group.field.coordinator.email"));
        coordinatorEmailField.setMaxLength(160);
        coordinatorEmailField.setClearButtonVisible(true);
        coordinatorPhoneField = new TextField(I18n.t("admission.group.field.coordinator.phone"));
        coordinatorPhoneField.setMaxLength(30);

        ownerCombo = new ComboBox<>(I18n.t("admission.group.field.owner"));
        ownerCombo.setItems(lookups.staff());
        ownerCombo.setItemLabelGenerator(AdmissionLookups::staffName);
        ownerCombo.setClearButtonVisible(true);
        statusCombo = new ComboBox<>(I18n.t("admission.group.field.status"));
        statusCombo.setItems(IEnumGroupStatus.MANUAL);
        statusCombo.setItemLabelGenerator(status -> I18n.t("admission.group.status." + status.name()));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        notesField = StudioDialogLayout.tall(new TextArea(I18n.t("admission.group.field.notes")));
        notesField.setMaxLength(2000);

        form.add(AdmissionFieldHelp.of(groupNameField, "admission.group.help.name"),
                AdmissionFieldHelp.of(organizationField, "admission.group.help.organization"),
                AdmissionFieldHelp.of(cohortField, "admission.group.help.cohort"),
                AdmissionFieldHelp.of(sourceField, "admission.group.help.source"),
                AdmissionFieldHelp.of(campaignField, "admission.group.help.campaign"),
                AdmissionFieldHelp.of(inquiryDateField, "admission.group.help.inquiry.date"),
                AdmissionFieldHelp.of(visitDateField, "admission.group.help.visit.date"),
                AdmissionFieldHelp.of(expectedSizeField, "admission.group.help.expected.size"),
                AdmissionFieldHelp.of(coordinatorNameField, "admission.group.help.coordinator.name"),
                AdmissionFieldHelp.of(coordinatorEmailField, "admission.group.help.coordinator.email"),
                AdmissionFieldHelp.of(coordinatorPhoneField, "admission.group.help.coordinator.phone"),
                AdmissionFieldHelp.of(ownerCombo, "admission.group.help.owner"),
                AdmissionFieldHelp.of(statusCombo, "admission.group.help.status"));
        form.add(AdmissionFieldHelp.of(notesField, "admission.group.help.notes"), 2);
        add(form);
    }

    private TextField required(TextField field, int maxLength) {
        field.setRequired(true);
        field.setRequiredIndicatorVisible(true);
        field.setMaxLength(maxLength);
        return field;
    }

    /**
     * Fills the form from an existing group.
     */
    final void fillFrom(AdmissionProspectGroupDto dto) {
        groupNameField.setValue(nz(dto.getGroupName()));
        organizationField.setValue(nz(dto.getOrganizationName()));
        cohortField.setValue(nz(dto.getCohort()));
        sourceField.setValue(nz(dto.getSource()));
        campaignField.setValue(nz(dto.getCampaign()));
        inquiryDateField.setValue(dto.getInquiryDate());
        visitDateField.setValue(dto.getVisitDate());
        expectedSizeField.setValue(dto.getExpectedSize());
        coordinatorNameField.setValue(nz(dto.getCoordinatorName()));
        coordinatorEmailField.setValue(nz(dto.getCoordinatorEmail()));
        coordinatorPhoneField.setValue(nz(dto.getCoordinatorPhone()));
        if (dto.getOwner() != null) {
            lookups.staff().stream().filter(member -> dto.getOwner().equals(member.getCode())).findFirst()
                    .ifPresent(ownerCombo::setValue);
        }
        statusCombo.setValue(dto.getStatus());
        notesField.setValue(nz(dto.getNotes()));
    }

    private void applyTo(AdmissionProspectGroupDto dto) {
        dto.setGroupName(groupNameField.getValue().trim());
        dto.setOrganizationName(blankToNull(organizationField.getValue()));
        dto.setCohort(cohortField.getValue().trim());
        dto.setSource(sourceField.getValue().trim());
        dto.setCampaign(campaignField.getValue().trim());
        dto.setInquiryDate(inquiryDateField.getValue());
        dto.setVisitDate(visitDateField.getValue());
        dto.setExpectedSize(expectedSizeField.getValue());
        dto.setCoordinatorName(blankToNull(coordinatorNameField.getValue()));
        dto.setCoordinatorEmail(blankToNull(coordinatorEmailField.getValue()));
        dto.setCoordinatorPhone(blankToNull(coordinatorPhoneField.getValue()));
        dto.setOwner(ownerCombo.getValue() == null ? null : ownerCombo.getValue().getCode());
        dto.setStatus(statusCombo.getValue());
        dto.setNotes(blankToNull(notesField.getValue()));
    }

    private boolean isValid() {
        if (groupNameField.getValue() == null || groupNameField.getValue().isBlank()) {
            append(I18n.t("admission.group.error.name.required"));
            return false;
        }
        if (cohortField.getValue() == null || cohortField.getValue().isBlank()
                || sourceField.getValue() == null || sourceField.getValue().isBlank()
                || campaignField.getValue() == null || campaignField.getValue().isBlank()) {
            append(I18n.t("admission.group.error.origin.required"));
            return false;
        }
        if (inquiryDateField.getValue() == null) {
            append(I18n.t("admission.group.error.inquiry.date.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("admission.group.error.status.required"));
            return false;
        }
        if (expectedSizeField.getValue() != null && expectedSizeField.getValue() < 0) {
            append(I18n.t("admission.group.error.expected.size.invalid"));
            return false;
        }
        if (coordinatorEmailField.isInvalid()) {
            append(I18n.t("admission.group.error.email.invalid"));
            return false;
        }
        return true;
    }

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }
        parentView.showLoading(true);
        try {
            AdmissionProspectGroupDto dto = target();
            applyTo(dto);
            if (!persist(dto)) {
                return false;
            }
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}
