package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.StudentMockService;
import eu.isygoit.service.edyra.StudentMockService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.StudentView;

public class UpdateStudentDialog extends BaseActionDialog {

    private final StudentView parentView;
    private final StudentMockService service;
    private final StudentDto original;
    private final Runnable onSuccess;

    private TextField firstNameField;
    private TextField lastNameField;
    private DatePicker birthDatePicker;
    private EmailField emailField;
    private TextField phoneField;
    private ComboBox<IEnumStudentStatus.Types> statusCombo;
    private DatePicker enrollmentDatePicker;

    public UpdateStudentDialog(StudentView parentView, StudentMockService service,
                               StudentDto original, Runnable onSuccess) {
        super(I18n.t("student.dialog.update.title", original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("student.dialog.update.button"));
        setWidth("650px");

        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        firstNameField = new TextField(I18n.t("student.field.first.name"));
        firstNameField.setRequired(true);

        lastNameField = new TextField(I18n.t("student.field.last.name"));
        lastNameField.setRequired(true);

        birthDatePicker = new DatePicker(I18n.t("student.field.birth.date"));

        emailField = new EmailField(I18n.t("student.field.email"));
        emailField.setRequired(true);

        phoneField = new TextField(I18n.t("student.field.phone"));

        statusCombo = new ComboBox<>(I18n.t("student.field.status"));
        statusCombo.setItems(IEnumStudentStatus.Types.ACTIVE, IEnumStudentStatus.Types.GRADUATED, IEnumStudentStatus.Types.TRANSFERRED);
        statusCombo.setRequired(true);

        enrollmentDatePicker = new DatePicker(I18n.t("student.field.enrollment.date"));
        enrollmentDatePicker.setRequired(true);

        form.add(firstNameField, lastNameField, birthDatePicker,
                emailField, phoneField, statusCombo, enrollmentDatePicker);

        add(form);
    }

    private void prefillData() {
        firstNameField.setValue(original.getFirstName());
        lastNameField.setValue(original.getLastName());
        birthDatePicker.setValue(original.getBirthDate());
        emailField.setValue(original.getEmail());
        phoneField.setValue(original.getPhone());
        statusCombo.setValue(original.getStatus());
        enrollmentDatePicker.setValue(original.getEnrollmentDate());
    }

    @Override
    protected boolean onOk() {
        if (firstNameField.getValue().isBlank()) {
            append(I18n.t("student.error.first.name.required"));
            return false;
        }
        if (lastNameField.getValue().isBlank()) {
            append(I18n.t("student.error.last.name.required"));
            return false;
        }
        if (emailField.getValue().isBlank()) {
            append(I18n.t("student.error.email.required"));
            return false;
        }
        if (enrollmentDatePicker.getValue() == null) {
            append(I18n.t("student.error.enrollment.date.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setFirstName(firstNameField.getValue().trim());
            original.setLastName(lastNameField.getValue().trim());
            original.setBirthDate(birthDatePicker.getValue());
            original.setEmail(emailField.getValue().trim());
            original.setPhone(phoneField.getValue());
            original.setStatus(statusCombo.getValue());
            original.setEnrollmentDate(enrollmentDatePicker.getValue());

            service.create(original);
            append(I18n.t("student.dialog.update.success"));
            return true;

        } catch (Exception e) {
            append(I18n.t("student.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}