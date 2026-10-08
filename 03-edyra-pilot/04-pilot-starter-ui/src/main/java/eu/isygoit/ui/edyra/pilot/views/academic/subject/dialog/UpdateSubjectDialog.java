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

public class UpdateSubjectDialog extends PilotActionDialog {

    private final SubjectView parentView;
    private final SubjectServiceApi service;
    private final SubjectDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private IntegerField coefficientField;
    private ComboBox<IEnumSubjectCategory.Types> categoryCombo;
    private TextArea descriptionField;
    private ComboBox<String> statusCombo;

    public UpdateSubjectDialog(SubjectView parentView,
                               SubjectServiceApi service,
                               SubjectDto original,
                               Runnable onSuccess) {
        super(I18n.t("subject.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("subject.dialog.update.button"));
        setWidth("650px");

        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        codeField = new TextField(I18n.t("subject.field.code"));
        codeField.setRequired(true);

        nameField = new TextField(I18n.t("subject.field.name"));
        nameField.setRequired(true);

        coefficientField = new IntegerField(I18n.t("subject.field.coefficient"));
        coefficientField.setMin(1);
        coefficientField.setMax(10);
        coefficientField.setStepButtonsVisible(true);
        coefficientField.setRequired(true);

        categoryCombo = new ComboBox<>(I18n.t("subject.field.category"));
        categoryCombo.setItems(SubjectView.AVAILABLE_CATEGORIES);
        categoryCombo.setItemLabelGenerator(SubjectCategoryLabels::label);
        categoryCombo.setRequired(true);

        descriptionField = new TextArea(I18n.t("subject.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("subject.field.status"));
        statusCombo.setItems(
                IEnumSubjectStatus.Types.ACTIVE.name(),
                IEnumSubjectStatus.Types.ARCHIVED.name());
        statusCombo.setItemLabelGenerator(status ->
                I18n.t("subject.status." + status));
        statusCombo.setRequired(true);

        form.add(codeField, nameField, coefficientField, categoryCombo, descriptionField, statusCombo);
        add(form);
    }

    private void prefillData() {
        codeField.setValue(original.getCode() != null ? original.getCode() : "");
        nameField.setValue(original.getName() != null ? original.getName() : "");
        if (original.getCoefficient() != null) {
            coefficientField.setValue(original.getCoefficient());
        }
        categoryCombo.setValue(original.getCategory());
        descriptionField.setValue(original.getDescription() != null ? original.getDescription() : "");
        if (original.getStatus() != null) {
            statusCombo.setValue(original.getStatus().name());
        }
    }

    @Override
    protected boolean onOk() {
        if (codeField.getValue() == null || codeField.getValue().isBlank()) {
            append(I18n.t("subject.error.code.required"));
            return false;
        }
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

        parentView.showLoading(true);
        try {
            original.setCode(codeField.getValue().trim().toUpperCase());
            original.setName(nameField.getValue().trim());
            original.setCoefficient(coefficientField.getValue());
            original.setCategory(categoryCombo.getValue());
            original.setDescription(descriptionField.getValue());
            original.setStatus(IEnumSubjectStatus.Types.valueOf(statusCombo.getValue()));

            // IMappedCrudApi.update(Long, SubjectDto) → ResponseEntity<SubjectDto>
            var response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("subject.dialog.update.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("subject.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("subject.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}