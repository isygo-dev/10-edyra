package eu.isygoit.ui.edyra.pilot.views.strategy.compliance.compliance.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.enums.IEnumComplianceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

/**
 * Shared form of the compliance create/update dialogs: every editable
 * {@link ComplianceDto} field is declared here once. {@code id} is never shown
 * and {@code code} is always read-only (assigned by the server). Eight fields
 * in one logical group, so a plain form without tabs. Subclasses only decide
 * how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractComplianceFormDialog extends PilotActionDialog {

    final ComplianceServiceApi service;
    private final String messagePrefix;

    TextField codeField;
    TextField nameField;
    TextArea descriptionField;
    ComboBox<IEnumComplianceStatus.Types> statusCombo;
    DatePicker assessmentDatePicker;
    DatePicker nextAssessmentDatePicker;
    TextField responsibleField;
    TextArea notesField;

    AbstractComplianceFormDialog(String title,
                                 Runnable onSuccess,
                                 String messagePrefix,
                                 ComplianceServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.service = service;
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract ComplianceDto target();

    /**
     * Persists the DTO; exceptions are reported by {@link #onOk()}.
     */
    abstract void persist(ComplianceDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);

        FormLayout form = PilotDialogLayout.responsiveForm();

        codeField = new TextField(I18n.t("compliance.field.code"));
        codeField.setReadOnly(true);

        nameField = new TextField(I18n.t("compliance.field.name"));
        nameField.setRequired(true);

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("compliance.field.description")));

        statusCombo = new ComboBox<>(I18n.t("compliance.field.status"));
        statusCombo.setItems(IEnumComplianceStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("compliance.status." + status.name()));
        statusCombo.setRequired(true);

        assessmentDatePicker = new DatePicker(I18n.t("compliance.field.assessmentDate"));
        MaskedDatePicker.applyMask(assessmentDatePicker);
        assessmentDatePicker.setRequired(true);

        nextAssessmentDatePicker = new DatePicker(I18n.t("compliance.field.nextAssessment"));
        MaskedDatePicker.applyMask(nextAssessmentDatePicker);
        DatePeriodBinder.bind(assessmentDatePicker, nextAssessmentDatePicker);

        responsibleField = new TextField(I18n.t("compliance.field.responsible"));

        notesField = PilotDialogLayout.tall(new TextArea(I18n.t("compliance.field.notes")));

        form.add(codeField, nameField);
        form.add(descriptionField, 2);
        form.add(statusCombo, assessmentDatePicker);
        form.add(nextAssessmentDatePicker, responsibleField);
        form.add(notesField, 2);

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(form);
        add(root);
    }

    /**
     * Fills the form from an existing compliance item (update flow).
     */
    final void fillFrom(ComplianceDto dto) {
        codeField.setValue(nvl(dto.getCode()));
        nameField.setValue(nvl(dto.getName()));
        descriptionField.setValue(nvl(dto.getDescription()));
        statusCombo.setValue(dto.getStatus());
        assessmentDatePicker.setValue(dto.getAssessmentDate());
        nextAssessmentDatePicker.setValue(dto.getNextAssessmentDate());
        responsibleField.setValue(nvl(dto.getResponsible()));
        notesField.setValue(nvl(dto.getNotes()));
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(ComplianceDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setDescription(descriptionField.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setAssessmentDate(assessmentDatePicker.getValue());
        dto.setNextAssessmentDate(nextAssessmentDatePicker.getValue());
        dto.setResponsible(responsibleField.getValue());
        dto.setNotes(notesField.getValue());
    }

    private boolean isValid() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("compliance.error.name.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("compliance.error.status.required"));
            return false;
        }
        if (assessmentDatePicker.getValue() == null) {
            append(I18n.t("compliance.error.assessmentDate.required"));
            return false;
        }
        if (nextAssessmentDatePicker.getValue() != null
                && nextAssessmentDatePicker.getValue().isBefore(assessmentDatePicker.getValue())) {
            append("Next assessment date must not be before the assessment date");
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
            ComplianceDto dto = target();
            applyTo(dto);
            persist(dto);
            append(I18n.t(messagePrefix + ".success"));
            return true;
        } catch (Exception e) {
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        }
    }
}
