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
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;

import java.util.Collections;
import java.util.List;

public class UpdateEnrollmentDialog extends PilotActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentServiceApi enrollmentService;
    private final StudentServiceApi studentService;
    private final EnrollmentDto original;

    private ComboBox<StudentMinDto> studentCombo;
    private ComboBox<String> schoolYearCombo;
    private DatePicker registrationDatePicker;
    private ComboBox<eu.isygoit.enums.IEnumEnrollmentStatus.Types> statusCombo;
    private TextField contactPhone;
    private TextField contactEmail;
    private TextField address;
    private TextField emergencyContact;
    private TextField medicalInfo;
    private TextField previousSchool;
    private TextField previousClass;
    private ComboBox<Boolean> isRepeatingCombo;
    private TextArea notesField;

    public UpdateEnrollmentDialog(EnrollmentView parentView,
                                  EnrollmentServiceApi enrollmentService,
                                  StudentServiceApi studentService,
                                  EnrollmentDto original,
                                  Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.update.title",
                original.getStudentName() != null ? original.getStudentName() : ""), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.original = original;

        setOkButtonText(I18n.t("enrollment.dialog.update.button"));
        setWidth("var(--dialog-width-standard, 700px)");
        setMaxWidth("95%");

        buildForm();
        prefillData();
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
        schoolYearCombo.setRequired(true);
        schoolYearCombo.setRequiredIndicatorVisible(true);
        schoolYearCombo.setWidthFull();

        registrationDatePicker = new DatePicker(I18n.t("enrollment.field.registration.date"));
        registrationDatePicker.setRequired(true);
        registrationDatePicker.setRequiredIndicatorVisible(true);
        registrationDatePicker.setWidthFull();

        statusCombo = new ComboBox<>(I18n.t("enrollment.field.status"));
        statusCombo.setItems(eu.isygoit.enums.IEnumEnrollmentStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("enrollment.status." + status.name()));
        statusCombo.setWidthFull();

        contactPhone = new TextField(I18n.t("enrollment.field.contact.phone"));
        contactPhone.setWidthFull();

        contactEmail = new TextField(I18n.t("enrollment.field.contact.email"));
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

    private void prefillData() {
        if (original.getStudent() != null) {
            studentCombo.getListDataView().getItems()
                    .filter(s -> original.getStudent().equals(s.getCode()))
                    .findFirst()
                    .ifPresent(studentCombo::setValue);
        }
        schoolYearCombo.setValue(original.getSchoolYear());
        registrationDatePicker.setValue(original.getRegistrationDate());
        statusCombo.setValue(original.getStatus());
        contactPhone.setValue(original.getContactPhone());
        contactEmail.setValue(original.getContactEmail());
        address.setValue(original.getAddress());
        emergencyContact.setValue(original.getEmergencyContact());
        medicalInfo.setValue(original.getMedicalInfo());
        previousSchool.setValue(original.getPreviousSchool());
        previousClass.setValue(original.getPreviousClass());
        isRepeatingCombo.setValue(original.getIsRepeating());
        notesField.setValue(original.getNotes());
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
            original.setStudent(selected.getCode());
            original.setStudentName(selected.getFullName());
            original.setSchoolYear(schoolYearCombo.getValue());
            original.setRegistrationDate(registrationDatePicker.getValue());
            original.setStatus(statusCombo.getValue());
            original.setContactPhone(contactPhone.getValue());
            original.setContactEmail(contactEmail.getValue());
            original.setAddress(address.getValue());
            original.setEmergencyContact(emergencyContact.getValue());
            original.setMedicalInfo(medicalInfo.getValue());
            original.setPreviousSchool(previousSchool.getValue());
            original.setPreviousClass(previousClass.getValue());
            original.setIsRepeating(isRepeatingCombo.getValue());
            original.setNotes(notesField.getValue());

            // IMappedCrudApi.update(Long, EnrollmentDto) → ResponseEntity<EnrollmentDto>
            var response = enrollmentService.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("enrollment.dialog.update.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("enrollment.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("enrollment.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}