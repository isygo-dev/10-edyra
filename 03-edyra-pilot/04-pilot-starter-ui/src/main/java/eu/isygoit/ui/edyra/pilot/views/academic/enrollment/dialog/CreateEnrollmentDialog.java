package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class CreateEnrollmentDialog extends PilotActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentServiceApi enrollmentService;
    private final StudentServiceApi studentService;

    private ComboBox<StudentMinDto> studentCombo;
    private ComboBox<String> schoolYearCombo;
    private DatePicker registrationDatePicker;
    private ComboBox<IEnumEnrollmentStatus.Types> statusCombo;
    private TextField contactPhone;
    private TextField contactEmail;
    private TextField address;
    private TextField emergencyContact;
    private TextField medicalInfo;
    private TextField previousSchool;
    private TextField previousClass;
    private ComboBox<Boolean> isRepeatingCombo;
    private TextArea notesField;

    public CreateEnrollmentDialog(EnrollmentView parentView,
                                  EnrollmentServiceApi enrollmentService,
                                  StudentServiceApi studentService,
                                  Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;

        setOkButtonText(I18n.t("enrollment.dialog.create.button"));
        setWidth("var(--dialog-width-standard, 700px)");
        setMaxWidth("95%");

        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));

        List<StudentMinDto> students = studentService.findAllList().getBody();
        if (students == null) students = Collections.emptyList();

        studentCombo = new ComboBox<>(I18n.t("enrollment.field.student"));
        studentCombo.setItems(students);
        studentCombo.setItemLabelGenerator(student ->
                student.getFullName() + (student.getCode() == null ? "" : " (" + student.getCode() + ")"));
        studentCombo.setRequired(true);
        studentCombo.setRequiredIndicatorVisible(true);
        studentCombo.setWidthFull();

        schoolYearCombo = new ComboBox<>(I18n.t("enrollment.field.school.year"));
        schoolYearCombo.setItems("2024-2025", "2025-2026", "2026-2027");
        schoolYearCombo.setValue("2025-2026");
        schoolYearCombo.setRequired(true);
        schoolYearCombo.setRequiredIndicatorVisible(true);
        schoolYearCombo.setWidthFull();

        registrationDatePicker = new DatePicker(I18n.t("enrollment.field.registration.date"));
        registrationDatePicker.setValue(LocalDate.now());
        registrationDatePicker.setRequired(true);
        registrationDatePicker.setRequiredIndicatorVisible(true);
        registrationDatePicker.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("enrollment.field.status"));
        statusCombo.setItems(IEnumEnrollmentStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("enrollment.status." + status.name()));
        statusCombo.setValue(IEnumEnrollmentStatus.Types.PROMISE);
        statusCombo.setWidthFull();

        contactPhone = new TextField(I18n.t("enrollment.field.contact.phone"));
        contactPhone.setPlaceholder(I18n.t("enrollment.field.contact.phone.placeholder"));
        contactPhone.setWidthFull();

        contactEmail = new TextField(I18n.t("enrollment.field.contact.email"));
        contactEmail.setPlaceholder(I18n.t("enrollment.field.contact.email.placeholder"));
        contactEmail.setWidthFull();

        address = new TextField(I18n.t("enrollment.field.address"));
        address.setWidthFull();

        emergencyContact = new TextField(I18n.t("enrollment.field.emergency.contact"));
        emergencyContact.setWidthFull();

        medicalInfo = new TextField(I18n.t("enrollment.field.medical.info"));
        medicalInfo.setWidthFull();

        previousSchool = new TextField(I18n.t("enrollment.field.previous.school"));
        previousSchool.setWidthFull();

        previousClass = new TextField(I18n.t("enrollment.field.previous.class"));
        previousClass.setWidthFull();

        isRepeatingCombo = new ComboBox<>(I18n.t("enrollment.field.is.repeating"));
        isRepeatingCombo.setItems(true, false);
        isRepeatingCombo.setItemLabelGenerator(val -> I18n.t(val ? "common.yes" : "common.no"));
        isRepeatingCombo.setValue(false);
        isRepeatingCombo.setWidthFull();

        notesField = new TextArea(I18n.t("enrollment.field.notes"));
        notesField.setMaxLength(500);
        notesField.setWidthFull();
        notesField.setMinHeight("80px");

        form.add(studentCombo, schoolYearCombo, registrationDatePicker, statusCombo,
                contactPhone, contactEmail, address,
                emergencyContact, medicalInfo,
                previousSchool, previousClass, isRepeatingCombo,
                notesField);
        form.setColspan(notesField, 2);
        add(form);
    }

    @Override
    protected boolean onOk() {
        if (studentCombo.getValue() == null) {
            append(I18n.t("enrollment.error.student.required"));
            return false;
        }
        if (schoolYearCombo.getValue() == null) {
            append(I18n.t("enrollment.error.school.year.required"));
            return false;
        }
        if (registrationDatePicker.getValue() == null) {
            append(I18n.t("enrollment.error.registration.date.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            StudentMinDto selected = studentCombo.getValue();
            EnrollmentDto newEnrollment = EnrollmentDto.builder()
                    .student(selected.getCode())
                    .studentName(selected.getFullName())
                    .schoolYear(schoolYearCombo.getValue())
                    .registrationDate(registrationDatePicker.getValue())
                    .status(statusCombo.getValue())
                    .contactPhone(contactPhone.getValue())
                    .contactEmail(contactEmail.getValue())
                    .address(address.getValue())
                    .emergencyContact(emergencyContact.getValue())
                    .medicalInfo(medicalInfo.getValue())
                    .previousSchool(previousSchool.getValue())
                    .previousClass(previousClass.getValue())
                    .isRepeating(isRepeatingCombo.getValue())
                    .notes(notesField.getValue())
                    .build();

            // IMappedCrudApi.create(EnrollmentDto) → ResponseEntity<EnrollmentDto>
            var response = enrollmentService.create(newEnrollment);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("enrollment.dialog.create.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("enrollment.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("enrollment.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}