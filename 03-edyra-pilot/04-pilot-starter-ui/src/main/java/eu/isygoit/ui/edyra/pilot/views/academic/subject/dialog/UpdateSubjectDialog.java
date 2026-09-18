package eu.isygoit.ui.edyra.pilot.views.academic.subject.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.edyra.mock.mock.SubjectMockService;
import eu.isygoit.enums.IEnumSubjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.subject.SubjectView;

public class UpdateSubjectDialog extends BaseActionDialog {

    private final SubjectView parentView;
    private final SubjectMockService service;
    private final SubjectDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private IntegerField coefficientField;
    private ComboBox<String> categoryCombo;
    private TextArea descriptionField;
    private ComboBox<String> statusCombo;

    public UpdateSubjectDialog(SubjectView parentView, SubjectMockService service, SubjectDto original, Runnable onSuccess) {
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
        categoryCombo.setItems("Scientifique", "Littéraire", "Sportive", "Technologique", "Artistique");
        categoryCombo.setRequired(true);

        descriptionField = new TextArea(I18n.t("subject.field.description"));
        descriptionField.setMaxLength(500);
        descriptionField.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("subject.field.status"));
        statusCombo.setItems("ACTIVE", "ARCHIVED");
        statusCombo.setRequired(true);

        form.add(codeField, nameField, coefficientField, categoryCombo, descriptionField, statusCombo);
        add(form);
    }

    private void prefillData() {
        codeField.setValue(original.getCode());
        nameField.setValue(original.getName());
        coefficientField.setValue(original.getCoefficient());
        categoryCombo.setValue(original.getCategory());
        descriptionField.setValue(original.getDescription());
        statusCombo.setValue(original.getStatus().name());
    }

    @Override
    protected boolean onOk() {
        if (codeField.getValue().isBlank()) {
            append(I18n.t("subject.error.code.required"));
            return false;
        }
        if (nameField.getValue().isBlank()) {
            append(I18n.t("subject.error.name.required"));
            return false;
        }
        if (coefficientField.getValue() == null || coefficientField.getValue() < 1) {
            append(I18n.t("subject.error.coefficient.required"));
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

            service.save(original);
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