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
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.StaffService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.StaffView;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Dialog for updating an existing staff member.
 * <p>
 * Fields are grouped in five tabs mirroring the entity sections. The passed
 * {@link StaffDto} instance is mutated in place so callers keep their
 * reference valid after a successful save.
 */
public class UpdateStaffDialog extends BaseActionDialog {

    private final StaffView parentView;
    private final StaffService service;
    private final StaffDto original;
    private final Runnable onSuccess;

    /* identity */
    private TextField codeField;
    private TextField titleField;
    private TextField firstNameField;
    private TextField lastNameField;
    private ComboBox<IEnumGender.Types> genderCombo;
    private DatePicker birthDatePicker;
    private TextField nationalIdField;
    private EmailField emailField;
    private TextField phoneField;

    /* contact */
    private TextField addressField;
    private TextField cityField;
    private TextField postalCodeField;
    private TextField countryField;
    private TextField emergencyContactNameField;
    private TextField emergencyContactPhoneField;

    /* professional */
    private ComboBox<IEnumStaffRole.Types> roleCombo;
    private ComboBox<IEnumStaffStatus.Types> statusCombo;
    private TextField staffCategoryField;
    private TextField jobTitleField;
    private TextField gradeField;
    private TextField serviceField;
    private TextField siteField;
    private TextField departmentField;
    private NumberField managerIdField;

    /* contract */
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

    /* teaching */
    private TextField mainSubjectField;
    private TextField secondarySubjectsField;
    private TextField teachingLevelsField;
    private MultiSelectComboBox<IEnumLanguage.Types> languagesCombo;
    private TextField certificationsField;
    private TextField skillsField;
    private TextArea qualificationsField;
    private TextField trainingsField;
    private TextArea notesField;

    public UpdateStaffDialog(StaffView parentView, StaffService service,
                             StaffDto original, Runnable onSuccess) {
        super(I18n.t("staff.dialog.update.title",
                original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("staff.dialog.update.button"));
        setWidth("900px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
        prefill();
    }

    /* ==================================================================
     * Form
     * ================================================================== */

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private static String joinStringList(List<String> list) {
        return list == null ? "" : String.join(", ", list);
    }

    private static String joinSubjectCodes(List<SubjectDto> list) {
        if (list == null) return "";
        return list.stream()
                .map(SubjectDto::getCode)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String joinLevelCodes(List<SchoolLevelDto> list) {
        if (list == null) return "";
        return list.stream()
                .map(SchoolLevelDto::getCode)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static SubjectDto buildSubject(String code) {
        if (code == null || code.isBlank()) return null;
        return SubjectDto.builder().code(code.trim()).build();
    }

    private static List<SubjectDto> buildSubjects(String csvCodes) {
        return csv(csvCodes).stream()
                .map(c -> SubjectDto.builder().code(c).build())
                .collect(Collectors.toList());
    }

    /* ==================================================================
     * Prefill
     * ================================================================== */

    private static List<SchoolLevelDto> buildLevels(String csvCodes) {
        return csv(csvCodes).stream()
                .map(c -> SchoolLevelDto.builder().code(c).build())
                .collect(Collectors.toList());
    }

    /* ==================================================================
     * OK handler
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

    /* ==================================================================
     * Helpers
     * ================================================================== */

    private FormLayout buildIdentityTab() {
        FormLayout form = twoCol();

        codeField = new TextField(I18n.t("staff.field.code"));
        titleField = new TextField(I18n.t("staff.field.title"));
        firstNameField = new TextField(I18n.t("staff.field.firstName"));
        firstNameField.setRequired(true);
        lastNameField = new TextField(I18n.t("staff.field.lastName"));
        lastNameField.setRequired(true);

        genderCombo = new ComboBox<>(I18n.t("staff.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(g -> I18n.t("gender." + g.name()));

        birthDatePicker = new DatePicker(I18n.t("staff.field.birthDate"));

        nationalIdField = new TextField(I18n.t("staff.field.nationalId"));

        emailField = new EmailField(I18n.t("staff.field.email"));
        emailField.setRequired(true);
        phoneField = new TextField(I18n.t("staff.field.phone"));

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
        statusCombo.setItemLabelGenerator(s -> I18n.t("staff.status." + s.name()));

        staffCategoryField = new TextField(I18n.t("staff.field.staffCategory"));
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
        contractStartDatePicker = new DatePicker(I18n.t("staff.field.contractStartDate"));
        contractEndDatePicker = new DatePicker(I18n.t("staff.field.contractEndDate"));
        probationEndDatePicker = new DatePicker(I18n.t("staff.field.probationEndDate"));

        contractCombo = new ComboBox<>(I18n.t("staff.field.contractType"));
        contractCombo.setItems(IEnumContractType.Types.values());
        contractCombo.setRequired(true);
        contractCombo.setItemLabelGenerator(c -> I18n.t("staff.contract." + c.name()));

        workloadCombo = new ComboBox<>(I18n.t("staff.field.workload"));
        workloadCombo.setItems(IEnumWorkload.Types.values());
        workloadCombo.setItemLabelGenerator(w -> I18n.t("staff.workload." + w.name()));

        weeklyHoursField = new NumberField(I18n.t("staff.field.weeklyHours"));
        weeklyHoursField.setMin(0);
        weeklyHoursField.setStep(0.5);

        fteField = new NumberField(I18n.t("staff.field.fte"));
        fteField.setMin(0);
        fteField.setMax(1);
        fteField.setStep(0.05);

        workScheduleField = new TextField(I18n.t("staff.field.workSchedule"));

        remainingLeaveField = new NumberField(I18n.t("staff.field.remainingLeave"));
        remainingLeaveField.setMin(0);
        remainingLeaveField.setStep(1);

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
        secondarySubjectsField = new TextField(I18n.t("staff.field.secondarySubjects"));
        teachingLevelsField = new TextField(I18n.t("staff.field.teachingLevels"));

        languagesCombo = new MultiSelectComboBox<>(I18n.t("staff.field.languages"));
        languagesCombo.setItems(IEnumLanguage.Types.values());
        languagesCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));

        certificationsField = new TextField(I18n.t("staff.field.certifications"));
        skillsField = new TextField(I18n.t("staff.field.skills"));

        qualificationsField = new TextArea(I18n.t("staff.field.qualifications"));
        qualificationsField.setWidthFull();

        trainingsField = new TextField(I18n.t("staff.field.trainings"));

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

    private void prefill() {
        /* identity */
        codeField.setValue(nvl(original.getCode()));
        titleField.setValue(nvl(original.getTitle()));
        firstNameField.setValue(nvl(original.getFirstName()));
        lastNameField.setValue(nvl(original.getLastName()));
        genderCombo.setValue(original.getGender());
        birthDatePicker.setValue(original.getBirthDate());
        nationalIdField.setValue(nvl(original.getNationalId()));
        emailField.setValue(nvl(original.getEmail()));
        phoneField.setValue(nvl(original.getPhone()));

        /* contact */
        addressField.setValue(nvl(original.getAddress()));
        cityField.setValue(nvl(original.getCity()));
        postalCodeField.setValue(nvl(original.getPostalCode()));
        countryField.setValue(nvl(original.getCountry()));
        emergencyContactNameField.setValue(nvl(original.getEmergencyContactName()));
        emergencyContactPhoneField.setValue(nvl(original.getEmergencyContactPhone()));

        /* professional */
        roleCombo.setValue(original.getRole());
        statusCombo.setValue(original.getStatus());
        staffCategoryField.setValue(nvl(original.getStaffCategory()));
        jobTitleField.setValue(nvl(original.getJobTitle()));
        gradeField.setValue(nvl(original.getGrade()));
        serviceField.setValue(nvl(original.getService()));
        siteField.setValue(nvl(original.getSite()));
        departmentField.setValue(nvl(original.getDepartment()));
        if (original.getManagerId() != null) {
            managerIdField.setValue(original.getManagerId().doubleValue());
        }

        /* contract */
        hireDatePicker.setValue(original.getHireDate());
        contractStartDatePicker.setValue(original.getContractStartDate());
        contractEndDatePicker.setValue(original.getContractEndDate());
        probationEndDatePicker.setValue(original.getProbationEndDate());
        contractCombo.setValue(original.getContractType());
        workloadCombo.setValue(original.getWorkload());
        if (original.getWeeklyHours() != null) weeklyHoursField.setValue(original.getWeeklyHours());
        if (original.getFte() != null) fteField.setValue(original.getFte());
        workScheduleField.setValue(nvl(original.getWorkSchedule()));
        if (original.getRemainingLeaveDays() != null) {
            remainingLeaveField.setValue(original.getRemainingLeaveDays().doubleValue());
        }

        /* teaching profile */
        if (original.getMainSubject() != null) {
            mainSubjectField.setValue(nvl(original.getMainSubject().getCode()));
        }
        secondarySubjectsField.setValue(joinSubjectCodes(original.getSecondarySubjects()));
        teachingLevelsField.setValue(joinLevelCodes(original.getTeachingLevels()));
        if (original.getLanguages() != null) {
            languagesCombo.setValue(new HashSet<>(original.getLanguages()));
        }
        certificationsField.setValue(joinStringList(original.getCertifications()));
        skillsField.setValue(joinStringList(original.getSkills()));
        qualificationsField.setValue(nvl(original.getQualifications()));
        trainingsField.setValue(joinStringList(original.getTrainings()));
        notesField.setValue(nvl(original.getNotes()));
    }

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
            /* identity */
            original.setCode(codeField.getValue());
            original.setTitle(titleField.getValue());
            original.setFirstName(firstNameField.getValue().trim());
            original.setLastName(lastNameField.getValue().trim());
            original.setGender(genderCombo.getValue());
            original.setBirthDate(birthDatePicker.getValue());
            original.setNationalId(nationalIdField.getValue());
            original.setEmail(emailField.getValue().trim());
            original.setPhone(phoneField.getValue());

            /* contact */
            original.setAddress(addressField.getValue());
            original.setCity(cityField.getValue());
            original.setPostalCode(postalCodeField.getValue());
            original.setCountry(countryField.getValue());
            original.setEmergencyContactName(emergencyContactNameField.getValue());
            original.setEmergencyContactPhone(emergencyContactPhoneField.getValue());

            /* professional */
            original.setRole(roleCombo.getValue());
            original.setStatus(statusCombo.getValue());
            original.setStaffCategory(staffCategoryField.getValue());
            original.setJobTitle(jobTitleField.getValue());
            original.setGrade(gradeField.getValue());
            original.setService(serviceField.getValue());
            original.setSite(siteField.getValue());
            original.setDepartment(departmentField.getValue());
            original.setManagerId(managerIdField.getValue() != null
                    ? managerIdField.getValue().longValue() : null);

            /* contract */
            original.setHireDate(hireDatePicker.getValue());
            original.setContractStartDate(contractStartDatePicker.getValue());
            original.setContractEndDate(contractEndDatePicker.getValue());
            original.setProbationEndDate(probationEndDatePicker.getValue());
            original.setContractType(contractCombo.getValue());
            original.setWorkload(workloadCombo.getValue());
            original.setWeeklyHours(weeklyHoursField.getValue());
            original.setFte(fteField.getValue());
            original.setWorkSchedule(workScheduleField.getValue());
            original.setRemainingLeaveDays(remainingLeaveField.getValue() != null
                    ? remainingLeaveField.getValue().intValue() : 0);

            /* teaching profile */
            original.setMainSubject(buildSubject(mainSubjectField.getValue()));
            original.setSecondarySubjects(buildSubjects(secondarySubjectsField.getValue()));
            original.setTeachingLevels(buildLevels(teachingLevelsField.getValue()));
            original.setLanguages(languagesCombo.getValue() == null
                    ? List.of()
                    : List.copyOf(languagesCombo.getValue()));
            original.setCertifications(csv(certificationsField.getValue()));
            original.setSkills(csv(skillsField.getValue()));
            original.setQualifications(qualificationsField.getValue());
            original.setTrainings(csv(trainingsField.getValue()));
            original.setNotes(notesField.getValue());

            service.save(original);
            append(I18n.t("staff.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("staff.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}