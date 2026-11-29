package eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumSchoolYearStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.validation.CommonValidators;
import eu.isygoit.ui.edyra.studio.views.academic.enrollment.EnrollmentView;
import eu.isygoit.ui.edyra.studio.views.common.StudioDialogLayout;
import eu.isygoit.ui.edyra.studio.views.common.StudentPicker;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shared form of the enrollment create/update dialogs, in three short tabs
 * (identification, contact, previous schooling).
 *
 * <p>Edited {@link EnrollmentDto} fields: {@code student} (business code, with
 * {@code studentName} derived from the picked student), {@code schoolYear} (school year
 * code), {@code registrationDate}, {@code status}, {@code notes}, {@code contactPhone},
 * {@code contactEmail}, {@code address}, {@code emergencyContact}, {@code medicalInfo},
 * {@code previousSchool}, {@code previousClass} and {@code isRepeating}.
 *
 * <p>Not edited on purpose: {@code id} (never displayed), {@code payments} and
 * {@code assignments} (managed by the add-payment / assign-class dialogs), audit
 * fields (details dialog only). The enrollment has no {@code code} field.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor,
 * once their own fields are assigned.
 */
abstract class AbstractEnrollmentFormDialog extends AbstractEditionDialog {

    final EnrollmentView parentView;
    final EnrollmentServiceApi enrollmentService;
    private final StudentServiceApi studentService;
    private final SchoolYearServiceApi schoolYearService;
    private final String messagePrefix;

    /* identification */
    ComboBox<StudentMinDto> studentCombo;
    /**
     * Create flow only: opens the minimal student creation.
     */
    com.vaadin.flow.component.button.Button newStudentButton;
    ComboBox<SchoolYearMinDto> schoolYearCombo;
    /* assigned by the backend when the enrollment is created, read-only */
    TextField registrationNumberField;
    DatePicker registrationDatePicker;
    ComboBox<IEnumEnrollmentStatus.Types> statusCombo;
    TextArea notesField;

    /* contact */
    PhoneField contactPhone;
    EmailField contactEmail;
    TextField address;
    TextField emergencyContact;
    TextField medicalInfo;

    /* previous schooling */
    TextField previousSchool;
    TextField previousClass;
    Checkbox isRepeatingCheck;

    /* payments, saved with the enrollment */
    PaymentList paymentList;

    AbstractEnrollmentFormDialog(String title,
                                 Runnable onSuccess,
                                 String messagePrefix,
                                 EnrollmentView parentView,
                                 EnrollmentServiceApi enrollmentService,
                                 StudentServiceApi studentService,
                                 SchoolYearServiceApi schoolYearService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.schoolYearService = schoolYearService;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    private static String yearLabel(SchoolYearMinDto year) {
        String name = year.getName() != null ? year.getName() : "";
        String code = year.getCode() != null ? year.getCode() : "";
        return name.isBlank() ? code : name + " (" + code + ")";
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    /**
     * The DTO that receives the form values on save.
     */
    abstract EnrollmentDto target();

    /**
     * Persists the DTO; returns false after appending an error message.
     */
    abstract boolean persist(EnrollmentDto dto);

    final void buildForm() {
        StudioDialogLayout.size(this, StudioDialogLayout.WIDTH_L);

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("enrollment.dialog.details.section.identification")), buildIdentificationTab());
        tabs.add(new Tab(I18n.t("enrollment.dialog.details.section.contact")), buildContactTab());
        tabs.add(new Tab(I18n.t("enrollment.dialog.details.section.previous")), buildPreviousTab());
        tabs.add(new Tab(I18n.t("enrollment.dialog.details.section.payments")), buildPaymentsTab());
        add(tabs);
    }

    private Component buildIdentificationTab() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("enrollment.dialog.details.section.identification"), VaadinIcon.ACADEMY_CAP);
        FormLayout form = StudioDialogLayout.responsiveForm();

        studentCombo = StudentPicker.create(studentService, "enrollment.field.student");
        studentCombo.setRequired(true);

        // The stored value is the school year code (FK on the school year code)
        List<SchoolYearMinDto> years = schoolYearService.findAllList().getBody();
        if (years == null) years = Collections.emptyList();

        schoolYearCombo = new ComboBox<>(I18n.t("enrollment.field.school.year"));
        schoolYearCombo.setItems(new ArrayList<>(years)); // mutable: a legacy code may be added later
        schoolYearCombo.setItemLabelGenerator(AbstractEnrollmentFormDialog::yearLabel);
        schoolYearCombo.setRequired(true);

        registrationNumberField = new TextField(I18n.t("enrollment.field.registration.number"));
        registrationNumberField.setReadOnly(true);
        registrationNumberField.setHelperText(I18n.t("enrollment.field.registration.number.help"));

        registrationDatePicker = new DatePicker(I18n.t("enrollment.field.registration.date"));
        MaskedDatePicker.applyMask(registrationDatePicker);
        registrationDatePicker.setRequired(true);

        statusCombo = new ComboBox<>(I18n.t("enrollment.field.status"));
        statusCombo.setItems(IEnumEnrollmentStatus.Types.values());
        statusCombo.setItemLabelGenerator(status -> I18n.t("enrollment.status." + status.name()));

        notesField = StudioDialogLayout.tall(new TextArea(I18n.t("enrollment.field.notes")));
        notesField.setMaxLength(500);

        form.add(registrationNumberField, 2);
        form.add(studentCombo, 2);
        // creating an enrollment may need a student that does not exist yet: create one with the minimum data
        newStudentButton = new com.vaadin.flow.component.button.Button(I18n.t("enrollment.student.create"),
                VaadinIcon.PLUS.create(), event -> new QuickStudentDialog(studentService, this::studentCreated).open());
        newStudentButton.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_TERTIARY,
                com.vaadin.flow.component.button.ButtonVariant.LUMO_SMALL);
        newStudentButton.setVisible(false);
        form.add(newStudentButton, 2);
        form.add(schoolYearCombo, registrationDatePicker);
        form.add(statusCombo, 2);
        form.add(notesField, 2);

        section.add(form);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    private Component buildContactTab() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("enrollment.dialog.details.section.contact"), VaadinIcon.PHONE);
        FormLayout form = StudioDialogLayout.responsiveForm();

        contactPhone = new PhoneField(I18n.t("enrollment.field.contact.phone"));
        contactPhone.setPlaceholder(I18n.t("enrollment.field.contact.phone.placeholder"));

        contactEmail = new EmailField(I18n.t("enrollment.field.contact.email"));
        contactEmail.setPlaceholder(I18n.t("enrollment.field.contact.email.placeholder"));

        address = new TextField(I18n.t("enrollment.field.address"));
        emergencyContact = new TextField(I18n.t("enrollment.field.emergency.contact"));
        medicalInfo = new TextField(I18n.t("enrollment.field.medical.info"));

        form.add(contactPhone, contactEmail);
        form.add(address, 2);
        form.add(emergencyContact, medicalInfo);

        section.add(form);
        return section;
    }

    /**
     * Payments as an editable list; they are saved with the enrollment.
     */
    private Component buildPaymentsTab() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("enrollment.dialog.details.section.payments"), VaadinIcon.CREDIT_CARD);
        paymentList = new PaymentList(true);
        section.add(paymentList);
        return section;
    }

    private Component buildPreviousTab() {
        VerticalLayout section = StudioDialogLayout.section(
                I18n.t("enrollment.dialog.details.section.previous"), VaadinIcon.INSTITUTION);
        FormLayout form = StudioDialogLayout.responsiveForm();

        previousSchool = new TextField(I18n.t("enrollment.field.previous.school"));
        previousClass = new TextField(I18n.t("enrollment.field.previous.class"));
        isRepeatingCheck = new Checkbox(I18n.t("enrollment.field.is.repeating"));

        form.add(previousSchool, previousClass);
        form.add(isRepeatingCheck, 2);

        section.add(form);
        return section;
    }

    /**
     * Create flow defaults: current school year, today, PROMISE status.
     */
    final void applyCreateDefaults() {
        newStudentButton.setVisible(true);
        selectDefaultSchoolYear();
        registrationDatePicker.setValue(LocalDate.now());
        // An enrollment starts in the admission; the workflow moves it afterwards.
        statusCombo.setItems(IEnumEnrollmentStatus.INITIAL);
        statusCombo.setValue(IEnumEnrollmentStatus.Types.PROMISE);
    }

    /**
     * A student was just created from this form: select it for the enrollment.
     */
    private void studentCreated(eu.isygoit.dto.data.StudentDto student) {
        studentCombo.setValue(student);
        eu.isygoit.ui.common.notification.AppNotifications.success(
                I18n.t("enrollment.student.quick.created", student.getFirstName() + " " + student.getLastName(), student.getCode()));
    }

    /**
     * Opens the form with this student already chosen (e.g. coming from the student creation).
     */
    public final void preselectStudent(String studentCode) {
        if (studentCode != null && !studentCode.isBlank()) {
            StudentPicker.selectByCode(studentCombo, studentService, studentCode);
        }
    }

    /**
     * Fills every field from the DTO (update flow).
     */
    final void fillFrom(EnrollmentDto dto) {
        if (dto.getStudent() != null) {
            StudentPicker.selectByCode(studentCombo, studentService, dto.getStudent());
        }
        registrationNumberField.setValue(nvl(dto.getRegistrationNumber()));
        selectSchoolYear(dto.getSchoolYear());
        registrationDatePicker.setValue(dto.getRegistrationDate());
        statusCombo.setValue(dto.getStatus());
        // Moved by the workflow (Change status action), never edited here.
        statusCombo.setReadOnly(true);
        statusCombo.setHelperText(I18n.t("enrollment.field.status.workflow.hint"));
        notesField.setValue(nvl(dto.getNotes()));

        contactPhone.setValue(nvl(dto.getContactPhone()));
        contactEmail.setValue(nvl(dto.getContactEmail()));
        address.setValue(nvl(dto.getAddress()));
        emergencyContact.setValue(nvl(dto.getEmergencyContact()));
        medicalInfo.setValue(nvl(dto.getMedicalInfo()));

        previousSchool.setValue(nvl(dto.getPreviousSchool()));
        previousClass.setValue(nvl(dto.getPreviousClass()));
        isRepeatingCheck.setValue(Boolean.TRUE.equals(dto.getIsRepeating()));

        paymentList.setPayments(dto.getPayments());
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Copies every field and the payment list into the DTO; {@code id}, assignments and audit fields are untouched.
     */
    private void applyTo(EnrollmentDto dto) {
        StudentMinDto selected = studentCombo.getValue();
        dto.setStudent(selected.getCode());
        dto.setStudentName(selected.getFullName());
        dto.setSchoolYear(schoolYearCombo.getValue().getCode());
        dto.setRegistrationDate(registrationDatePicker.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setNotes(notesField.getValue());

        dto.setContactPhone(contactPhone.getValue());
        dto.setContactEmail(contactEmail.getValue());
        dto.setAddress(address.getValue());
        dto.setEmergencyContact(emergencyContact.getValue());
        dto.setMedicalInfo(medicalInfo.getValue());

        dto.setPreviousSchool(previousSchool.getValue());
        dto.setPreviousClass(previousClass.getValue());
        dto.setIsRepeating(isRepeatingCheck.getValue());

        // the server creates, updates and removes the payments to match this list
        dto.setPayments(paymentList.getPayments());
    }

    /* ══════════════════════════════════════════════════════════════
     * School year helpers
     * ══════════════════════════════════════════════════════════════ */

    private boolean isValid() {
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
        if (!contactEmail.getValue().isBlank()
                && CommonValidators.email("Invalid email address")
                .apply(contactEmail.getValue(), null).isError()) {
            append("Invalid email address");
            return false;
        }
        if (!contactPhone.getValue().isBlank()
                && CommonValidators.phone("Invalid phone number")
                .apply(contactPhone.getValue(), null).isError()) {
            append("Invalid phone number");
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
            EnrollmentDto dto = target();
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

    /**
     * Pre-selects the open school year covering today, else the first open one.
     */
    private void selectDefaultSchoolYear() {
        LocalDate today = LocalDate.now();
        List<SchoolYearMinDto> years = schoolYearCombo.getListDataView().getItems().toList();
        years.stream()
                .filter(y -> y.getStatus() == IEnumSchoolYearStatus.Type.OPEN
                        && y.getStartDate() != null && y.getEndDate() != null
                        && !today.isBefore(y.getStartDate()) && !today.isAfter(y.getEndDate()))
                .findFirst()
                .or(() -> years.stream()
                        .filter(y -> y.getStatus() == IEnumSchoolYearStatus.Type.OPEN)
                        .findFirst())
                .ifPresent(schoolYearCombo::setValue);
    }

    /**
     * Selects the school year with the given code. A stored code that is no longer in the
     * list (legacy value) is added as an item so that saving does not lose it.
     */
    private void selectSchoolYear(String code) {
        if (code == null || code.isBlank()) return;
        SchoolYearMinDto match = schoolYearCombo.getListDataView().getItems()
                .filter(y -> code.equals(y.getCode()))
                .findFirst()
                .orElse(null);
        if (match == null) {
            match = SchoolYearMinDto.builder().code(code).build();
            schoolYearCombo.getListDataView().addItem(match);
        }
        schoolYearCombo.setValue(match);
    }
}
