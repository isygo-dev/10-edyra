package eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.IEnumSubjectCategory;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.SubjectCategoryLabels;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.SubjectView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;

/**
 * Shared form of the subject create/update dialogs: every editable
 * {@link SubjectDto} field is declared here once, in a single plain form.
 * {@code id} is never shown and {@code code} is always read-only (assigned by
 * the server). Subclasses only decide how the DTO is persisted.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor.
 */
abstract class AbstractSubjectFormDialog extends PilotActionDialog {

    final SubjectView parentView;
    final SubjectServiceApi service;
    private final String messagePrefix;

    TextField codeField;
    TextField nameField;
    IntegerField weeklyHoursField;
    IntegerField coefficientField;
    ComboBox<IEnumSubjectCategory.Types> categoryCombo;
    ComboBox<IEnumSubjectStatus.Types> statusCombo;
    TextArea descriptionField;

    AbstractSubjectFormDialog(String title,
                              Runnable onSuccess,
                              String messagePrefix,
                              SubjectView parentView,
                              SubjectServiceApi service) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.service = service;
    }

    /**
     * The DTO that receives the form values on save.
     */
    abstract SubjectDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(SubjectDto dto);

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_M);
        FormLayout form = PilotDialogLayout.responsiveForm();

        codeField = new TextField(I18n.t("subject.field.code"));
        codeField.setReadOnly(true);
        codeField.setWidthFull();

        nameField = new TextField(I18n.t("subject.field.name"));
        nameField.setRequired(true);
        nameField.setRequiredIndicatorVisible(true);
        nameField.setPlaceholder(I18n.t("subject.field.name.placeholder"));
        nameField.setWidthFull();

        weeklyHoursField = new IntegerField(I18n.t("subject.field.weekly.hours"));
        weeklyHoursField.setMin(0);
        weeklyHoursField.setStepButtonsVisible(true);
        weeklyHoursField.setWidthFull();

        coefficientField = new IntegerField(I18n.t("subject.field.coefficient"));
        coefficientField.setMin(1);
        coefficientField.setMax(10);
        coefficientField.setStepButtonsVisible(true);
        coefficientField.setRequired(true);
        coefficientField.setRequiredIndicatorVisible(true);
        coefficientField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("subject.field.category"));
        categoryCombo.setItems(IEnumSubjectCategory.Types.values());
        categoryCombo.setItemLabelGenerator(SubjectCategoryLabels::label);
        categoryCombo.setRequired(true);
        categoryCombo.setRequiredIndicatorVisible(true);
        categoryCombo.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("subject.field.status"));
        statusCombo.setItems(IEnumSubjectStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("subject.status." + status.name()));
        statusCombo.setRequired(true);
        statusCombo.setRequiredIndicatorVisible(true);
        statusCombo.setWidthFull();

        descriptionField = PilotDialogLayout.tall(new TextArea(I18n.t("subject.field.description")));
        descriptionField.setMaxLength(500);

        form.add(codeField, nameField, weeklyHoursField, coefficientField,
                categoryCombo, statusCombo, descriptionField);
        form.setColspan(descriptionField, 2);
        add(form);
    }

    /**
     * Fills the form from an existing subject.
     */
    final void fillFrom(SubjectDto dto) {
        codeField.setValue(dto.getCode() != null ? dto.getCode() : "");
        nameField.setValue(dto.getName() != null ? dto.getName() : "");
        weeklyHoursField.setValue(dto.getWeeklyHours());
        coefficientField.setValue(dto.getCoefficient());
        categoryCombo.setValue(dto.getCategory());
        statusCombo.setValue(dto.getStatus());
        descriptionField.setValue(dto.getDescription() != null ? dto.getDescription() : "");
    }

    /**
     * Copies the form values into the DTO ({@code id} and {@code code} are left untouched).
     */
    private void applyTo(SubjectDto dto) {
        dto.setName(nameField.getValue().trim());
        dto.setWeeklyHours(weeklyHoursField.getValue());
        dto.setCoefficient(coefficientField.getValue());
        dto.setCategory(categoryCombo.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setDescription(descriptionField.getValue());
    }

    private boolean isValid() {
        if (nameField.getValue() == null || nameField.getValue().isBlank()) {
            append(I18n.t("subject.error.name.required"));
            return false;
        }
        if (coefficientField.getValue() == null || coefficientField.getValue() < 1) {
            append(I18n.t("subject.error.coefficient.required"));
            return false;
        }
        if (categoryCombo.getValue() == null) {
            append(I18n.t("subject.error.category.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("subject.error.status.required"));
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
            SubjectDto dto = target();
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
