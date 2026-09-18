package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.edyra.mock.mock.StudentMockService;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.StudentView;

import java.time.LocalDate;

public class CreateStudentDialog extends BaseActionDialog {

    private final StudentView parentView;
    private final StudentMockService service;
    private final Runnable onSuccess;

    private TextField firstNameField;
    private TextField lastNameField;
    private DatePicker birthDatePicker;
    private EmailField emailField;
    private TextField phoneField;
    private ComboBox<IEnumStudentStatus.Types> statusCombo;
    private DatePicker enrollmentDatePicker;

    public CreateStudentDialog(StudentView parentView, StudentMockService service, Runnable onSuccess) {
        super(I18n.t("student.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("student.dialog.create.button"));
        setWidth("650px");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        firstNameField = new TextField(I18n.t("student.field.first.name"));
        firstNameField.setRequired(true);
        firstNameField.setPlaceholder(I18n.t("student.field.first.name.placeholder"));

        lastNameField = new TextField(I18n.t("student.field.last.name"));
        lastNameField.setRequired(true);
        lastNameField.setPlaceholder(I18n.t("student.field.last.name.placeholder"));

        birthDatePicker = new DatePicker(I18n.t("student.field.birth.date"));
        birthDatePicker.setPlaceholder(I18n.t("student.field.birth.date.placeholder"));

        emailField = new EmailField(I18n.t("student.field.email"));
        emailField.setRequired(true);
        emailField.setPlaceholder(I18n.t("student.field.email.placeholder"));

        phoneField = new TextField(I18n.t("student.field.phone"));
        phoneField.setPlaceholder(I18n.t("student.field.phone.placeholder"));

        statusCombo = new ComboBox<>(I18n.t("student.field.status"));
        statusCombo.setItems(IEnumStudentStatus.Types.ACTIVE, IEnumStudentStatus.Types.GRADUATED, IEnumStudentStatus.Types.TRANSFERRED);
        statusCombo.setValue(IEnumStudentStatus.Types.ACTIVE);
        statusCombo.setRequired(true);

        enrollmentDatePicker = new DatePicker(I18n.t("student.field.enrollment.date"));
        enrollmentDatePicker.setValue(LocalDate.now());
        enrollmentDatePicker.setRequired(true);

        form.add(firstNameField, lastNameField, birthDatePicker,
                emailField, phoneField, statusCombo, enrollmentDatePicker);

        add(form);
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
            StudentDto newStudent = StudentDto.builder()
                    .firstName(firstNameField.getValue().trim())
                    .lastName(lastNameField.getValue().trim())
                    .birthDate(birthDatePicker.getValue())
                    .email(emailField.getValue().trim())
                    .phone(phoneField.getValue())
                    .status(statusCombo.getValue())
                    .enrollmentDate(enrollmentDatePicker.getValue())
                    .build();

            service.create(newStudent);
            append(I18n.t("student.dialog.create.success"));
            return true;

        } catch (Exception e) {
            append(I18n.t("student.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}