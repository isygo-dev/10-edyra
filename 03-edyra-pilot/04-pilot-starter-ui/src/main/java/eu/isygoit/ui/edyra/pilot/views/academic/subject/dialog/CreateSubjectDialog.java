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
    private IntegerField weeklyHoursField;
    private IntegerField coefficientField;
    private ComboBox<IEnumSubjectCategory.Types> categoryCombo;
    private TextArea descriptionField;
    private ComboBox<IEnumSubjectStatus.Types> statusCombo;

    public CreateSubjectDialog(SubjectView parentView,
                               SubjectServiceApi service,
                               Runnable onSuccess) {
        super(I18n.t("subject.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("subject.dialog.create.button"));
        setWidth("var(--dialog-width-standard, 700px)");
        setMaxWidth("95%");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));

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
        coefficientField.setValue(3);
        coefficientField.setStepButtonsVisible(true);
        coefficientField.setRequired(true);
        coefficientField.setRequiredIndicatorVisible(true);
        coefficientField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("subject.field.category"));
        categoryCombo.setItems(SubjectView.AVAILABLE_CATEGORIES);
        categoryCombo.setItemLabelGenerator(SubjectCategoryLabels::label);
        categoryCombo.setRequired(true);
        categoryCombo.setRequiredIndicatorVisible(true);
        categoryCombo.setValue(SubjectView.AVAILABLE_CATEGORIES.get(0));
        categoryCombo.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("subject.field.status"));
        statusCombo.setItems(IEnumSubjectStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("subject.status." + status.name()));
        statusCombo.setValue(IEnumSubjectStatus.Types.ACTIVE);
        statusCombo.setWidthFull();

        descriptionField = new TextArea(I18n.t("subject.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();
        descriptionField.setMinHeight("80px");

        form.add(codeField, nameField, weeklyHoursField, coefficientField,
                categoryCombo, statusCombo, descriptionField);
        form.setColspan(descriptionField, 2);
        add(form);
    }

    @Override
    protected boolean onOk() {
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
                    .name(nameField.getValue().trim())
                    .weeklyHours(weeklyHoursField.getValue())
                    .coefficient(coefficientField.getValue())
                    .category(categoryCombo.getValue())
                    .description(descriptionField.getValue())
                    .status(statusCombo.getValue())
                    .build();
            if (codeField.getValue() != null && !codeField.getValue().isBlank()) {
                newSubject.setCode(codeField.getValue().trim().toUpperCase());
            }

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