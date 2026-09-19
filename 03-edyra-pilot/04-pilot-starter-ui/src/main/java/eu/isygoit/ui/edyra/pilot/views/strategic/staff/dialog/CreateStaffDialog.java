package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.StaffView;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Dialog for creating a new staff member.
 * <p>
 * Fields are grouped in five tabs mirroring the entity sections:
 * identity, contact, professional assignment, contract, teaching profile.
 * <p>
 * {@code mainSubject} is a business-code String after the DTO refactor; the
 * read-only nested {@code mainSubjectRef} is populated server-side and left
 * untouched here.
 */
public class CreateStaffDialog extends BaseActionDialog {

    private final StaffView parentView;
    private final StaffServiceApi service;
    private final Runnable onSuccess;

    /* ── Identity ─────────────────────────────────────────────── */
    private TextField codeField;
    private TextField titleField;
    private TextField firstNameField;
    private TextField lastNameField;
    private ComboBox<IEnumGender.Types> genderCombo;
    private DatePicker birthDatePicker;
    private TextField nationalIdField;
    private EmailField emailField;
    private TextField phoneField;

    /* ── Contact / address ────────────────────────────────────── */
    private TextField addressField;
    private TextField cityField;
    private TextField postalCodeField;
    private TextField countryField;
    private TextField emergencyContactNameField;
    private TextField emergencyContactPhoneField;

    /* ── Professional ─────────────────────────────────────────── */
    private ComboBox<IEnumStaffRole.Types> roleCombo;
    private ComboBox<IEnumStaffStatus.Types> statusCombo;
    private TextField staffCategoryField;
    private TextField jobTitleField;
    private TextField gradeField;
    private TextField serviceField;
    private TextField siteField;
    private TextField departmentField;
    private NumberField managerIdField;

    /* ── Contract ─────────────────────────────────────────────── */
    private DatePicker hireDatePicker;
    private DatePicker contractStartDatePicker;
    private DatePicker contractEndDatePicker;
    private DatePicker probationEndDatePicker;
    private ComboBox<IEnumContractType.Types> contractCombo;
    private ComboBox<IEnumWorkload.Types> workloadCombo;
    private NumberField weeklyHoursField;
    private NumberField fteField;
    private TextField workScheduleField;
    private NumberField remainingLeaveField;

    /* ── Teaching profile ─────────────────────────────────────── */
    private TextField mainSubjectField;
    private TextField secondarySubjectsField;
    private TextField teachingLevelsField;
    private MultiSelectComboBox<IEnumLanguage.Types> languagesCombo;
    private TextField certificationsField;
    private TextField skillsField;
    private TextArea qualificationsField;
    private TextField trainingsField;
    private TextArea notesField;

    public CreateStaffDialog(StaffView parentView, StaffServiceApi service, Runnable onSuccess) {
        super(I18n.t("staff.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("staff.dialog.create.button"));
        setWidth("900px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
    }

    /* ==================================================================
     * Helpers
     * ================================================================== */

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private static List<SubjectDto> buildSubjects(String csvCodes) {
        return csv(csvCodes).stream()
                .map(c -> SubjectDto.builder().code(c).build())
                .collect(Collectors.toList());
    }

    private static List<SchoolLevelDto> buildLevels(String csvCodes) {
        return csv(csvCodes).stream()
                .map(c -> SchoolLevelDto.builder().code(c).build())
                .collect(Collectors.toList());
    }

    /* ==================================================================
     * Form
     * ================================================================== */

    private void buildForm() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("staff.tab.identity")), buildIdentityTab());
        tabs.add(new Tab(I18n.t("staff.tab.contact")), buildContactTab());
        tabs.add(new Tab(I18n.t("staff.tab.professional")), buildProfessionalTab());
        tabs.add(new Tab(I18n.t("staff.tab.contract")), buildContractTab());
        tabs.add(new Tab(I18n.t("staff.tab.teaching")), buildTeachingTab());
        add(tabs);
    }

    private FormLayout buildIdentityTab() {
        FormLayout form = twoCol();

        codeField = new TextField(I18n.t("staff.field.code"));
        codeField.setPlaceholder("e.g., STF-2024-00187");

        titleField = new TextField(I18n.t("staff.field.title"));
        titleField.setPlaceholder("e.g., M., Mme, Dr, Pr");

        firstNameField = new TextField(I18n.t("staff.field.firstName"));
        firstNameField.setRequired(true);

        lastNameField = new TextField(I18n.t("staff.field.lastName"));
        lastNameField.setRequired(true);

        genderCombo = new ComboBox<>(I18n.t("staff.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(g -> I18n.t("gender." + g.name()));

        birthDatePicker = new DatePicker(I18n.t("staff.field.birthDate"));
        birthDatePicker.setMax(LocalDate.now());

        nationalIdField = new TextField(I18n.t("staff.field.nationalId"));

        emailField = new EmailField(I18n.t("staff.field.email"));
        emailField.setRequired(true);

        phoneField = new TextField(I18n.t("staff.field.phone"));
        phoneField.setPlaceholder("+216 XX XXX XXX");

        form.add(codeField, titleField);
        form.add(firstNameField, lastNameField);
        form.add(genderCombo, birthDatePicker);
        form.add(nationalIdField, emailField);
        form.add(phoneField, 2);

        return form;
    }

    private FormLayout buildContactTab() {
        FormLayout form = twoCol();

        addressField = new TextField(I18n.t("staff.field.address"));
        cityField = new TextField(I18n.t("staff.field.city"));
        postalCodeField = new TextField(I18n.t("staff.field.postalCode"));
        countryField = new TextField(I18n.t("staff.field.country"));
        emergencyContactNameField = new TextField(I18n.t("staff.field.emergencyContactName"));
        emergencyContactPhoneField = new TextField(I18n.t("staff.field.emergencyContactPhone"));

        form.add(addressField, 2);
        form.add(cityField, postalCodeField);
        form.add(countryField, 2);
        form.add(emergencyContactNameField, 2);
        form.add(emergencyContactPhoneField, 2);

        return form;
    }

    private FormLayout buildProfessionalTab() {
        FormLayout form = twoCol();

        roleCombo = new ComboBox<>(I18n.t("staff.field.role"));
        roleCombo.setItems(IEnumStaffRole.Types.values());
        roleCombo.setRequired(true);
        roleCombo.setItemLabelGenerator(r -> I18n.t("staff.role." + r.name()));

        statusCombo = new ComboBox<>(I18n.t("staff.field.status"));
        statusCombo.setItems(IEnumStaffStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setValue(IEnumStaffStatus.Types.ACTIVE);
        statusCombo.setItemLabelGenerator(s -> I18n.t("staff.status." + s.name()));

        staffCategoryField = new TextField(I18n.t("staff.field.staffCategory"));
        staffCategoryField.setPlaceholder("TEACHING / ADMINISTRATIVE / MANAGEMENT / …");

        jobTitleField = new TextField(I18n.t("staff.field.jobTitle"));
        gradeField = new TextField(I18n.t("staff.field.grade"));
        serviceField = new TextField(I18n.t("staff.field.service"));
        siteField = new TextField(I18n.t("staff.field.site"));
        departmentField = new TextField(I18n.t("staff.field.department"));

        managerIdField = new NumberField(I18n.t("staff.field.managerId"));
        managerIdField.setMin(0);
        managerIdField.setStep(1);

        form.add(roleCombo, statusCombo);
        form.add(staffCategoryField, jobTitleField);
        form.add(gradeField, serviceField);
        form.add(siteField, departmentField);
        form.add(managerIdField, 2);

        return form;
    }

    private FormLayout buildContractTab() {
        FormLayout form = twoCol();

        hireDatePicker = new DatePicker(I18n.t("staff.field.hireDate"));
        hireDatePicker.setValue(LocalDate.now());

        contractStartDatePicker = new DatePicker(I18n.t("staff.field.contractStartDate"));
        contractEndDatePicker = new DatePicker(I18n.t("staff.field.contractEndDate"));
        probationEndDatePicker = new DatePicker(I18n.t("staff.field.probationEndDate"));

        contractCombo = new ComboBox<>(I18n.t("staff.field.contractType"));
        contractCombo.setItems(IEnumContractType.Types.values());
        contractCombo.setRequired(true);
        contractCombo.setValue(IEnumContractType.Types.PERMANENT);
        contractCombo.setItemLabelGenerator(c -> I18n.t("staff.contract." + c.name()));

        workloadCombo = new ComboBox<>(I18n.t("staff.field.workload"));
        workloadCombo.setItems(IEnumWorkload.Types.values());
        workloadCombo.setValue(IEnumWorkload.Types.FULL_TIME);
        workloadCombo.setItemLabelGenerator(w -> I18n.t("staff.workload." + w.name()));

        weeklyHoursField = new NumberField(I18n.t("staff.field.weeklyHours"));
        weeklyHoursField.setMin(0);
        weeklyHoursField.setStep(0.5);
        weeklyHoursField.setValue(18.0);

        fteField = new NumberField(I18n.t("staff.field.fte"));
        fteField.setMin(0);
        fteField.setMax(1);
        fteField.setStep(0.05);
        fteField.setValue(1.0);

        workScheduleField = new TextField(I18n.t("staff.field.workSchedule"));
        workScheduleField.setPlaceholder("e.g., Mon-Fri 08:00-16:00");

        remainingLeaveField = new NumberField(I18n.t("staff.field.remainingLeave"));
        remainingLeaveField.setMin(0);
        remainingLeaveField.setStep(1);
        remainingLeaveField.setValue(15.0);

        form.add(hireDatePicker, probationEndDatePicker);
        form.add(contractStartDatePicker, contractEndDatePicker);
        form.add(contractCombo, workloadCombo);
        form.add(weeklyHoursField, fteField);
        form.add(workScheduleField, remainingLeaveField);

        return form;
    }

    private FormLayout buildTeachingTab() {
        FormLayout form = twoCol();

        mainSubjectField = new TextField(I18n.t("staff.field.mainSubject"));
        mainSubjectField.setPlaceholder("Subject code, e.g. MATH-G10");

        secondarySubjectsField = new TextField(I18n.t("staff.field.secondarySubjects"));
        secondarySubjectsField.setPlaceholder("CSV of subject codes: STAT-G10, CS-G11");

        teachingLevelsField = new TextField(I18n.t("staff.field.teachingLevels"));
        teachingLevelsField.setPlaceholder("CSV of level codes: GRADE-9, GRADE-10");

        languagesCombo = new MultiSelectComboBox<>(I18n.t("staff.field.languages"));
        languagesCombo.setItems(IEnumLanguage.Types.values());
        languagesCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));

        certificationsField = new TextField(I18n.t("staff.field.certifications"));
        certificationsField.setPlaceholder("CSV: Cambridge CELTA, First Aid");

        skillsField = new TextField(I18n.t("staff.field.skills"));
        skillsField.setPlaceholder("CSV: Curriculum design, Python");

        qualificationsField = new TextArea(I18n.t("staff.field.qualifications"));
        qualificationsField.setWidthFull();

        trainingsField = new TextField(I18n.t("staff.field.trainings"));
        trainingsField.setPlaceholder("CSV: Inclusive Education – 2024, Digital Pedagogy – 2023");

        notesField = new TextArea(I18n.t("staff.field.notes"));
        notesField.setWidthFull();

        form.add(mainSubjectField, secondarySubjectsField);
        form.add(teachingLevelsField, languagesCombo);
        form.add(certificationsField, skillsField);
        form.add(qualificationsField, 2);
        form.add(trainingsField, 2);
        form.add(notesField, 2);

        return form;
    }

    private FormLayout twoCol() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));
        return form;
    }

    /* ==================================================================
     * OK handler
     * ================================================================== */

    @Override
    protected boolean onOk() {
        if (firstNameField.getValue().isBlank()
                || lastNameField.getValue().isBlank()
                || emailField.getValue().isBlank()
                || roleCombo.getValue() == null
                || statusCombo.getValue() == null
                || contractCombo.getValue() == null) {
            append(I18n.t("staff.error.required.fields"));
            return false;
        }

        parentView.showLoading(true);
        try {
            StaffDto newStaff = StaffDto.builder()
                    /* identity */
                    .code(codeField.getValue())
                    .title(titleField.getValue())
                    .firstName(firstNameField.getValue().trim())
                    .lastName(lastNameField.getValue().trim())
                    .gender(genderCombo.getValue())
                    .birthDate(birthDatePicker.getValue())
                    .nationalId(nationalIdField.getValue())
                    .email(emailField.getValue().trim())
                    .phone(phoneField.getValue())
                    /* contact */
                    .address(addressField.getValue())
                    .city(cityField.getValue())
                    .postalCode(postalCodeField.getValue())
                    .country(countryField.getValue())
                    .emergencyContactName(emergencyContactNameField.getValue())
                    .emergencyContactPhone(emergencyContactPhoneField.getValue())
                    /* professional */
                    .role(roleCombo.getValue())
                    .status(statusCombo.getValue())
                    .staffCategory(staffCategoryField.getValue())
                    .jobTitle(jobTitleField.getValue())
                    .grade(gradeField.getValue())
                    .service(serviceField.getValue())
                    .site(siteField.getValue())
                    .department(departmentField.getValue())
                    .managerId(managerIdField.getValue() != null ? managerIdField.getValue().longValue() : null)
                    /* contract */
                    .hireDate(hireDatePicker.getValue())
                    .contractStartDate(contractStartDatePicker.getValue())
                    .contractEndDate(contractEndDatePicker.getValue())
                    .probationEndDate(probationEndDatePicker.getValue())
                    .contractType(contractCombo.getValue())
                    .workload(workloadCombo.getValue())
                    .weeklyHours(weeklyHoursField.getValue())
                    .fte(fteField.getValue())
                    .workSchedule(workScheduleField.getValue())
                    .remainingLeaveDays(remainingLeaveField.getValue() != null
                            ? remainingLeaveField.getValue().intValue() : 15)
                    /* teaching profile — mainSubject is a business-code String */
                    .mainSubject(mainSubjectField.getValue())
                    .secondarySubjects(buildSubjects(secondarySubjectsField.getValue()))
                    .teachingLevels(buildLevels(teachingLevelsField.getValue()))
                    .languages(languagesCombo.getValue() == null
                            ? List.of()
                            : List.copyOf(languagesCombo.getValue()))
                    .certifications(csv(certificationsField.getValue()))
                    .skills(csv(skillsField.getValue()))
                    .qualifications(qualificationsField.getValue())
                    .trainings(csv(trainingsField.getValue()))
                    .notes(notesField.getValue())
                    .build();

            service.create(newStaff);
            append(I18n.t("staff.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("staff.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}