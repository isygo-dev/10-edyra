package eu.isygoit.ui.edyra.pilot.views.resource.enrollment.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.enums.EnrollmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.EnrollmentService;
import eu.isygoit.service.edyra.SchoolClassService;
import eu.isygoit.service.edyra.StudentService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.resource.enrollment.EnrollmentView;

import java.time.LocalDate;

public class UpdateEnrollmentDialog extends BaseActionDialog {

    private final EnrollmentView parentView;
    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final EnrollmentDto original;

    private ComboBox<StudentDto> studentCombo;
    private ComboBox<String> schoolYearCombo;
    private DatePicker registrationDatePicker;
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
                                  EnrollmentService enrollmentService,
                                  StudentService studentService,
                                  SchoolClassService schoolClassService,
                                  EnrollmentDto original,
                                  Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.update.title", original.getStudentName()), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.original = original;

        setOkButtonText(I18n.t("enrollment.dialog.update.button"));
        setWidth("700px");

        buildForm();
        prefillData();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2));

        studentCombo = new ComboBox<>(I18n.t("enrollment.field.student"));
        studentCombo.setItems(studentService.findAll());
        studentCombo.setItemLabelGenerator(StudentDto::getFullName);
        studentCombo.setRequired(true);

        schoolYearCombo = new ComboBox<>(I18n.t("enrollment.field.school.year"));
        schoolYearCombo.setItems("2024-2025", "2025-2026", "2026-2027");
        schoolYearCombo.setRequired(true);

        registrationDatePicker = new DatePicker(I18n.t("enrollment.field.registration.date"));
        registrationDatePicker.setRequired(true);

        contactPhone = new TextField(I18n.t("enrollment.field.contact.phone"));
        contactEmail = new TextField(I18n.t("enrollment.field.contact.email"));
        address = new TextField(I18n.t("enrollment.field.address"));
        emergencyContact = new TextField(I18n.t("enrollment.field.emergency.contact"));
        medicalInfo = new TextField(I18n.t("enrollment.field.medical.info"));
        previousSchool = new TextField(I18n.t("enrollment.field.previous.school"));
        previousClass = new TextField(I18n.t("enrollment.field.previous.class"));
        isRepeatingCombo = new ComboBox<>(I18n.t("enrollment.field.is.repeating"));
        isRepeatingCombo.setItems(true, false);
        notesField = new TextArea(I18n.t("enrollment.field.notes"));
        notesField.setMaxLength(500);
        notesField.setWidthFull();

        form.add(studentCombo, schoolYearCombo, registrationDatePicker,
                contactPhone, contactEmail, address,
                emergencyContact, medicalInfo,
                previousSchool, previousClass, isRepeatingCombo,
                notesField);
        form.setColspan(notesField, 2);
        add(form);
    }

    private void prefillData() {
        studentCombo.setValue(studentService.findById(original.getStudentId()).orElse(null));
        schoolYearCombo.setValue(original.getSchoolYear());
        registrationDatePicker.setValue(original.getRegistrationDate());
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
            original.setStudentId(studentCombo.getValue().getId());
            original.setStudentName(studentCombo.getValue().getFullName());
            original.setSchoolYear(schoolYearCombo.getValue());
            original.setRegistrationDate(registrationDatePicker.getValue());
            original.setContactPhone(contactPhone.getValue());
            original.setContactEmail(contactEmail.getValue());
            original.setAddress(address.getValue());
            original.setEmergencyContact(emergencyContact.getValue());
            original.setMedicalInfo(medicalInfo.getValue());
            original.setPreviousSchool(previousSchool.getValue());
            original.setPreviousClass(previousClass.getValue());
            original.setIsRepeating(isRepeatingCombo.getValue());
            original.setNotes(notesField.getValue());

            enrollmentService.save(original);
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