package eu.isygoit.ui.edyra.studio.views.analysis.admissions.dialog;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionLookups;
import eu.isygoit.ui.edyra.studio.views.analysis.admissions.AdmissionProspectView;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;

import java.time.LocalDate;
import java.util.function.Function;

/**
 * Shared form of the prospect create/update dialogs: every editable {@link AdmissionProspectDto} field is
 * declared here once, in a single plain form. {@code id} is never shown; the stage, the status, the outcome
 * (lost / converted) and the consent snapshot are written by the workflow and are never part of the form (the
 * consent can only be given when the prospect is registered, then through the consent dialog). Subclasses only
 * decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractAdmissionProspectFormDialog extends AbstractEditionDialog {

    final AdmissionProspectView parentView;
    final AdmissionProspectServiceApi service;
    private final AdmissionLookups lookups;
    private final String messagePrefix;
    private final boolean consentAtRegistration;

    TextField firstNameField;
    TextField lastNameField;
    DatePicker dateOfBirthField;
    ComboBox<IEnumGender.Types> genderCombo;
    EmailField emailField;
    TextField phoneField;
    ComboBox<IEnumAdmissionContactPreference.Types> contactPreferenceCombo;
    TextField cohortField;
    TextField sourceField;
    TextField campaignField;
    TextField intakeField;
    DatePicker inquiryDateField;
    ComboBox<SchoolLevelMinDto> levelCombo;
    ComboBox<StaffMinDto> ownerCombo;
    ComboBox<AdmissionProspectGroupMinDto> groupCombo;
    DatePicker nextFollowUpField;
    TextArea notesField;
    Checkbox consentCheckbox;
    /**
     * From the application stage on the gender and the date of birth are mandatory (set by the update dialog).
     */
    boolean identityRequired;

    AbstractAdmissionProspectFormDialog(String title, Runnable onSuccess, String messagePrefix,
                                        AdmissionProspectView parentView, AdmissionProspectServiceApi service,
                                        AdmissionLookups lookups, boolean consentAtRegistration) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
        this.lookups = lookups;
        this.consentAtRegistration = consentAtRegistration;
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
    abstract AdmissionProspectDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(AdmissionProspectDto dto);

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_M);
        FormLayout form = StudioDialogLayout.responsiveForm();

        firstNameField = required(new TextField(I18n.t("admission.prospect.field.first.name")));
        lastNameField = required(new TextField(I18n.t("admission.prospect.field.last.name")));
        dateOfBirthField = new DatePicker(I18n.t("admission.prospect.field.date.of.birth"));
        MaskedDatePicker.applyMask(dateOfBirthField);
        dateOfBirthField.setMax(LocalDate.now());
        genderCombo = new ComboBox<>(I18n.t("admission.prospect.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(gender -> I18n.t("student.gender." + gender.name()));
        genderCombo.setClearButtonVisible(true);

        emailField = new EmailField(I18n.t("admission.prospect.field.email"));
        emailField.setClearButtonVisible(true);
        emailField.setMaxLength(160);
        phoneField = new TextField(I18n.t("admission.prospect.field.phone"));
        phoneField.setMaxLength(30);
        contactPreferenceCombo = new ComboBox<>(I18n.t("admission.prospect.field.contact.preference"));
        contactPreferenceCombo.setItems(IEnumAdmissionContactPreference.Types.values());
        contactPreferenceCombo.setItemLabelGenerator(
                preference -> I18n.t("admission.contact.preference." + preference.name()));

        cohortField = required(new TextField(I18n.t("admission.prospect.field.cohort")));
        cohortField.setMaxLength(50);
        sourceField = required(new TextField(I18n.t("admission.prospect.field.source")));
        sourceField.setMaxLength(100);
        campaignField = required(new TextField(I18n.t("admission.prospect.field.campaign")));
        campaignField.setMaxLength(100);
        intakeField = new TextField(I18n.t("admission.prospect.field.intake"));
        intakeField.setMaxLength(30);
        inquiryDateField = new DatePicker(I18n.t("admission.prospect.field.inquiry.date"));
        MaskedDatePicker.applyMask(inquiryDateField);
        inquiryDateField.setRequiredIndicatorVisible(true);

        levelCombo = new ComboBox<>(I18n.t("admission.prospect.field.intended.level"));
        levelCombo.setItems(lookups.levels());
        levelCombo.setItemLabelGenerator(level -> level.getName() == null ? level.getCode() : level.getName());
        levelCombo.setClearButtonVisible(true);
        ownerCombo = new ComboBox<>(I18n.t("admission.prospect.field.owner"));
        ownerCombo.setItems(lookups.staff());
        ownerCombo.setItemLabelGenerator(AdmissionLookups::staffName);
        ownerCombo.setClearButtonVisible(true);
        groupCombo = new ComboBox<>(I18n.t("admission.prospect.field.group"));
        groupCombo.setItems(lookups.groups());
        groupCombo.setItemLabelGenerator(group -> group.getGroupName() == null
                ? String.valueOf(group.getId()) : group.getGroupName());
        groupCombo.setClearButtonVisible(true);
        nextFollowUpField = new DatePicker(I18n.t("admission.prospect.field.next.follow.up"));
        MaskedDatePicker.applyMask(nextFollowUpField);

        notesField = StudioDialogLayout.tall(new TextArea(I18n.t("admission.prospect.field.notes")));
        notesField.setMaxLength(2000);

        form.add(AdmissionFieldHelp.of(firstNameField, "admission.prospect.help.first.name"),
                AdmissionFieldHelp.of(lastNameField, "admission.prospect.help.last.name"),
                AdmissionFieldHelp.of(dateOfBirthField, "admission.prospect.help.date.of.birth"),
                AdmissionFieldHelp.of(genderCombo, "admission.prospect.help.gender"),
                AdmissionFieldHelp.of(emailField, "admission.prospect.help.email"),
                AdmissionFieldHelp.of(phoneField, "admission.prospect.help.phone"),
                AdmissionFieldHelp.of(contactPreferenceCombo, "admission.prospect.help.contact.preference"),
                AdmissionFieldHelp.of(levelCombo, "admission.prospect.help.intended.level"),
                AdmissionFieldHelp.of(cohortField, "admission.prospect.help.cohort"),
                AdmissionFieldHelp.of(intakeField, "admission.prospect.help.intake"),
                AdmissionFieldHelp.of(sourceField, "admission.prospect.help.source"),
                AdmissionFieldHelp.of(campaignField, "admission.prospect.help.campaign"),
                AdmissionFieldHelp.of(inquiryDateField, "admission.prospect.help.inquiry.date"),
                AdmissionFieldHelp.of(nextFollowUpField, "admission.prospect.help.next.follow.up"),
                AdmissionFieldHelp.of(ownerCombo, "admission.prospect.help.owner"),
                AdmissionFieldHelp.of(groupCombo, "admission.prospect.help.group"));
        form.add(AdmissionFieldHelp.of(notesField, "admission.prospect.help.notes"), 2);
        if (consentAtRegistration) {
            consentCheckbox = new Checkbox(I18n.t("admission.prospect.field.consent"));
            form.add(AdmissionFieldHelp.of(consentCheckbox, "admission.prospect.help.consent"), 2);
        }
        add(form);
    }

    private TextField required(TextField field) {
        field.setRequired(true);
        field.setRequiredIndicatorVisible(true);
        return field;
    }

    /**
     * Marks the gender and the date of birth as mandatory.
     */
    final void requireIdentity() {
        identityRequired = true;
        genderCombo.setRequiredIndicatorVisible(true);
        dateOfBirthField.setRequiredIndicatorVisible(true);
    }

    /**
     * Fills the form from an existing prospect.
     */
    final void fillFrom(AdmissionProspectDto dto) {
        firstNameField.setValue(nz(dto.getFirstName()));
        lastNameField.setValue(nz(dto.getLastName()));
        dateOfBirthField.setValue(dto.getDateOfBirth());
        genderCombo.setValue(dto.getGender());
        emailField.setValue(nz(dto.getContactEmail()));
        phoneField.setValue(nz(dto.getContactPhone()));
        contactPreferenceCombo.setValue(dto.getContactPreference());
        cohortField.setValue(nz(dto.getCohort()));
        sourceField.setValue(nz(dto.getSource()));
        campaignField.setValue(nz(dto.getCampaign()));
        intakeField.setValue(nz(dto.getIntake()));
        inquiryDateField.setValue(dto.getInquiryDate());
        select(levelCombo, dto.getIntendedLevel(), SchoolLevelMinDto::getCode);
        select(ownerCombo, dto.getOwner(), StaffMinDto::getCode);
        select(groupCombo, dto.getGroupId() == null ? null : String.valueOf(dto.getGroupId()),
                group -> String.valueOf(group.getId()));
        nextFollowUpField.setValue(dto.getNextFollowUpDate());
        notesField.setValue(nz(dto.getNotes()));
    }

    private <T> void select(ComboBox<T> combo, String key, Function<T, String> keyOf) {
        if (key == null) {
            return;
        }
        combo.getListDataView().getItems().filter(item -> key.equals(keyOf.apply(item))).findFirst()
                .ifPresent(combo::setValue);
    }

    /**
     * Copies the form values into the DTO ({@code id}, the stage, the status and the workflow outcome are left
     * untouched).
     */
    private void applyTo(AdmissionProspectDto dto) {
        dto.setFirstName(firstNameField.getValue().trim());
        dto.setLastName(lastNameField.getValue().trim());
        dto.setDateOfBirth(dateOfBirthField.getValue());
        dto.setGender(genderCombo.getValue());
        dto.setContactEmail(blankToNull(emailField.getValue()));
        dto.setContactPhone(blankToNull(phoneField.getValue()));
        dto.setContactPreference(contactPreferenceCombo.getValue() == null
                ? IEnumAdmissionContactPreference.Types.NONE : contactPreferenceCombo.getValue());
        dto.setCohort(cohortField.getValue().trim());
        dto.setSource(sourceField.getValue().trim());
        dto.setCampaign(campaignField.getValue().trim());
        dto.setIntake(blankToNull(intakeField.getValue()));
        dto.setInquiryDate(inquiryDateField.getValue());
        dto.setIntendedLevel(levelCombo.getValue() == null ? null : levelCombo.getValue().getCode());
        dto.setOwner(ownerCombo.getValue() == null ? null : ownerCombo.getValue().getCode());
        dto.setGroupId(groupCombo.getValue() == null ? null : groupCombo.getValue().getId());
        dto.setNextFollowUpDate(nextFollowUpField.getValue());
        dto.setNotes(blankToNull(notesField.getValue()));
        if (consentCheckbox != null) {
            dto.setContactConsent(consentCheckbox.getValue());
        }
    }

    private boolean isValid() {
        if (firstNameField.getValue() == null || firstNameField.getValue().isBlank()) {
            append(I18n.t("admission.prospect.error.first.name.required"));
            return false;
        }
        if (lastNameField.getValue() == null || lastNameField.getValue().isBlank()) {
            append(I18n.t("admission.prospect.error.last.name.required"));
            return false;
        }
        if (cohortField.getValue() == null || cohortField.getValue().isBlank()) {
            append(I18n.t("admission.prospect.error.cohort.required"));
            return false;
        }
        if (sourceField.getValue() == null || sourceField.getValue().isBlank()) {
            append(I18n.t("admission.prospect.error.source.required"));
            return false;
        }
        if (campaignField.getValue() == null || campaignField.getValue().isBlank()) {
            append(I18n.t("admission.prospect.error.campaign.required"));
            return false;
        }
        if (inquiryDateField.getValue() == null) {
            append(I18n.t("admission.prospect.error.inquiry.date.required"));
            return false;
        }
        if (identityRequired && (genderCombo.getValue() == null || dateOfBirthField.getValue() == null)) {
            append(I18n.t("admission.prospect.error.identity.required"));
            return false;
        }
        if (emailField.isInvalid()) {
            append(I18n.t("admission.prospect.error.email.invalid"));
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
            AdmissionProspectDto dto = target();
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
