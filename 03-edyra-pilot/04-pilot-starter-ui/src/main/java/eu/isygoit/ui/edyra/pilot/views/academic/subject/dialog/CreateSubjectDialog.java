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

public class CreateSubjectDialog extends PilotActionDialog {

    private final SubjectView parentView;
    private final SubjectServiceApi service;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private IntegerField coefficientField;
    private ComboBox<IEnumSubjectCategory.Types> categoryCombo;
    private TextArea descriptionField;

    public CreateSubjectDialog(SubjectView parentView,
                               SubjectServiceApi service,
                               Runnable onSuccess) {
        super(I18n.t("subject.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("subject.dialog.create.button"));
        setWidth("650px");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        codeField = new TextField(I18n.t("subject.field.code"));
        codeField.setRequired(true);
        codeField.setPlaceholder(I18n.t("subject.field.code.placeholder"));

        nameField = new TextField(I18n.t("subject.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("subject.field.name.placeholder"));

        coefficientField = new IntegerField(I18n.t("subject.field.coefficient"));
        coefficientField.setMin(1);
        coefficientField.setMax(10);
        coefficientField.setValue(3);
        coefficientField.setStepButtonsVisible(true);
        coefficientField.setRequired(true);

        categoryCombo = new ComboBox<>(I18n.t("subject.field.category"));
        categoryCombo.setItems(SubjectView.AVAILABLE_CATEGORIES);
        categoryCombo.setItemLabelGenerator(SubjectCategoryLabels::label);
        categoryCombo.setRequired(true);
        categoryCombo.setValue(SubjectView.AVAILABLE_CATEGORIES.get(0));

        descriptionField = new TextArea(I18n.t("subject.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        form.add(codeField, nameField, coefficientField, categoryCombo, descriptionField);
        add(form);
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

        parentView.showLoading(true);
        try {
            SubjectDto newSubject = SubjectDto.builder()
                    .code(codeField.getValue().trim().toUpperCase())
                    .name(nameField.getValue().trim())
                    .coefficient(coefficientField.getValue())
                    .category(categoryCombo.getValue())
                    .description(descriptionField.getValue())
                    .status(IEnumSubjectStatus.Types.ACTIVE)
                    .build();

            // IMappedCrudApi.create(SubjectDto) → ResponseEntity<SubjectDto>
            var response = service.create(newSubject);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("subject.dialog.create.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("subject.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("subject.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}