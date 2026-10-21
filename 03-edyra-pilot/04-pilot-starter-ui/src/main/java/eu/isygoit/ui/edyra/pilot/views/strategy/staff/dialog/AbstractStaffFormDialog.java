package eu.isygoit.ui.edyra.pilot.views.strategy.staff.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.DepartmentServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.ServiceServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.ProfilePhotoSection;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the staff create/update dialogs.
 * <p>
 * The teaching tab uses two subject pickers built on
 * {@link MultiSelectComboBox} so selected values render as chips:
 * <ul>
 *   <li>{@code mainSubjectPicker} — single-select, enforced by
 *       {@link StaffTeachingPickers#singleSubjectPicker}; writes both
 *       {@code mainSubject} (code) and {@code mainSubjectRef} (full DTO).</li>
 *   <li>{@code secondarySubjectsPicker} — multi-select, writes
 *       {@code secondarySubjects}.</li>
 * </ul>
 * <p>
 * The professional tab's {@code departmentField} and {@code serviceField}
 * are a single-select cascade driven by
 * {@link DepartmentServiceApi} and {@link ServiceServiceApi}:
 * <ul>
 *   <li><b>Department</b> is displayed first; the full {@link DepartmentServiceApi}
 *       catalogue populates it once at build time.</li>
 *   <li><b>Service</b> is filtered on the currently selected department's
 *       {@code code} — only services whose {@code departmentCode} matches are
 *       shown. When no department is selected, the whole catalogue is shown.</li>
 *   <li>Changing the department clears the service if it no longer belongs.</li>
 *   <li>Both pickers <b>store the code</b> on the DTO and <b>display the name</b>;
 *       a minimal stub is added when the persisted code is not in the list.</li>
 * </ul>
 * <p>
 * The <b>manager</b> is chosen from the existing staff through
 * {@link StaffFacadeServiceApi}: the current staff is automatically excluded
 * (no self-management) via {@link #excludedStaffId()}, labels display
 * {@code firstName lastName (email)}, and a stub {@code #id} label is used
 * when a persisted manager has since been deleted.
 * <p>
 * {@code qualificationsField} is a chips input ({@link MultiSelectComboBox} with
 * custom values allowed) matching the shape of
 * {@link StaffDto#getQualifications()} — a {@code List<String>}.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractStaffFormDialog extends PilotActionDialog {

    final StaffFacadeServiceApi service;
    private final Consumer<Boolean> loadingHandler;
    private final String messagePrefix;
    private final SchoolLevelServiceApi levelService;
    private final SubjectServiceApi subjectService;
    private final ServiceServiceApi serviceLookupApi;
    private final DepartmentServiceApi departmentLookupApi;

    /**
     * Full catalogue of services, loaded once. {@link #serviceField} shows a
     * filtered view of this list (see {@link #filterServicesByDepartment}).
     */
    private List<ServiceMinDto> allServices = List.of();

    /* identity */
    TextField codeField;
    TextField titleField;
    TextField firstNameField;
    TextField lastNameField;
    ComboBox<IEnumGender.Types> genderCombo;
    DatePicker birthDatePicker;
    TextField nationalIdField;

    /* contact */
    EmailField emailField;
    TextField phoneField;
    TextField addressField;
    TextField cityField;
    TextField postalCodeField;
    TextField countryField;
    TextField emergencyContactNameField;
    TextField emergencyContactPhoneField;

    /* professional */
    ComboBox<IEnumStaffRole.Types> roleCombo;
    ComboBox<IEnumStaffStatus.Types> statusCombo;
    TextField staffCategoryField;
    TextField jobTitleField;
    TextField gradeField;
    ComboBox<DepartmentMinDto> departmentField;
    ComboBox<ServiceMinDto> serviceField;
    TextField siteField;
    /** Manager of this staff member — picked from the existing staff. */
    ComboBox<StaffMinDto> managerField;

    /* contract */
    DatePicker hireDatePicker;
    DatePicker contractStartDatePicker;
    DatePicker contractEndDatePicker;
    DatePicker probationEndDatePicker;
    ComboBox<IEnumContractType.Types> contractCombo;
    ComboBox<IEnumWorkload.Types> workloadCombo;
    NumberField weeklyHoursField;
    NumberField fteField;
    TextField workScheduleField;
    NumberField remainingLeaveField;

    /* teaching */
    MultiSelectComboBox<SubjectMinDto> mainSubjectPicker;
    MultiSelectComboBox<SubjectMinDto> secondarySubjectsPicker;
    MultiSelectComboBox<SchoolLevelMinDto> teachingLevelsPicker;
    MultiSelectComboBox<IEnumLanguage.Types> languagesCombo;
    TextField certificationsField;
    TextField skillsField;
    /** Chips — one entry per qualification; maps to {@code List<String>} on the DTO. */
    MultiSelectComboBox<String> qualificationsField;
    TextField trainingsField;
    TextArea notesField;

    /* files */
    ProfilePhotoSection photoSection;
    OneFilesManager singleFileManager;
    AdditionalFilesManager<StaffLinkedFileDto> filesManager;

    AbstractStaffFormDialog(String title,
                            Runnable onSuccess,
                            String messagePrefix,
                            Consumer<Boolean> loadingHandler,
                            StaffFacadeServiceApi service,
                            SchoolLevelServiceApi levelService,
                            SubjectServiceApi subjectService,
                            ServiceServiceApi serviceLookupApi,
                            DepartmentServiceApi departmentLookupApi) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.loadingHandler = loadingHandler;
        this.service = service;
        this.levelService = levelService;
        this.subjectService = subjectService;
        this.serviceLookupApi = serviceLookupApi;
        this.departmentLookupApi = departmentLookupApi;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    private static String toImageDataUri(byte[] bytes) {
        return "data:" + detectImageMime(bytes) + ";base64,"
                + Base64.getEncoder().encodeToString(bytes);
    }

    private static String detectImageMime(byte[] b) {
        if (b.length >= 4) {
            if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return "image/png";
            if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return "image/jpeg";
            if (b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') return "image/gif";
        }
        return "image/jpeg";
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static String join(List<String> values) {
        return values == null ? "" : String.join(", ", values);
    }

    private static String joinNames(String first, String last) {
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .collect(Collectors.toList());
    }

    abstract String photoButtonKey();

    abstract String singleFileDropKey();

    abstract StaffDto target();

    abstract Long persist(StaffDto dto);

    abstract int emptyLeaveDays();

    /**
     * Staff id that must <b>not</b> appear in the manager picker — normally the
     * id of the staff currently being edited. Returns {@code null} for the
     * create dialog (nothing to exclude).
     */
    Long excludedStaffId() {
        return null;
    }

    OneFilesManager customizeSingleFile(OneFilesManager manager) {
        return manager;
    }

    AdditionalFilesManager<StaffLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<StaffLinkedFileDto> manager) {
        return manager;
    }

    void afterSaved(StaffDto saved) {
    }

    protected byte[] downloadProfileImage(Long id) {
        return null;
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    final void buildForm() {
        PilotDialogLayout.size(this, PilotDialogLayout.WIDTH_L);

        photoSection = new ProfilePhotoSection(
                I18n.t("staff.field.profile.image"),
                I18n.t("staff.field.profile.image.help"),
                I18n.t(photoButtonKey()),
                I18n.t("staff.field.image.remove"));

        VerticalLayout root = PilotDialogLayout.stack();
        root.add(photoSection, buildTabs());
        add(root);
    }

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("staff.tab.identity")), buildIdentityTab());
        tabs.add(new Tab(I18n.t("staff.tab.contact")), buildContactTab());
        tabs.add(new Tab(I18n.t("staff.tab.professional")), buildProfessionalTab());
        tabs.add(new Tab(I18n.t("staff.tab.contract")), buildContractTab());
        tabs.add(new Tab(I18n.t("staff.tab.teaching")), buildTeachingTab());
        tabs.add(new Tab(I18n.t("staff.tab.files")), buildFilesTab());
        return tabs;
    }

    private Component buildIdentityTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("staff.tab.identity"), VaadinIcon.USER_CARD);
        FormLayout form = PilotDialogLayout.responsiveForm();

        codeField = new TextField(I18n.t("staff.field.code"));
        codeField.setReadOnly(true);

        titleField = new TextField(I18n.t("staff.field.title"));
        titleField.setPlaceholder(I18n.t("staff.field.title.placeholder"));

        firstNameField = new TextField(I18n.t("staff.field.firstName"));
        firstNameField.setRequired(true);

        lastNameField = new TextField(I18n.t("staff.field.lastName"));
        lastNameField.setRequired(true);

        genderCombo = new ComboBox<>(I18n.t("staff.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(g -> I18n.t("staff.gender." + g.name()));

        birthDatePicker = new DatePicker(I18n.t("staff.field.birthDate"));
        birthDatePicker.setMax(LocalDate.now());

        nationalIdField = new TextField(I18n.t("staff.field.nationalId"));

        form.add(codeField, titleField);
        form.add(firstNameField, lastNameField);
        form.add(genderCombo, birthDatePicker);
        form.add(nationalIdField, 2);
        section.add(form);
        return section;
    }

    private Component buildContactTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("staff.tab.contact"), VaadinIcon.PHONE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        emailField = new EmailField(I18n.t("staff.field.email"));
        emailField.setRequired(true);

        phoneField = new TextField(I18n.t("staff.field.phone"));
        phoneField.setPlaceholder(I18n.t("staff.field.phone.placeholder"));

        addressField = new TextField(I18n.t("staff.field.address"));
        cityField = new TextField(I18n.t("staff.field.city"));
        postalCodeField = new TextField(I18n.t("staff.field.postalCode"));
        countryField = new TextField(I18n.t("staff.field.country"));
        emergencyContactNameField = new TextField(I18n.t("staff.field.emergencyContactName"));
        emergencyContactPhoneField = new TextField(I18n.t("staff.field.emergencyContactPhone"));

        form.add(emailField, phoneField);
        form.add(addressField, 2);
        form.add(cityField, postalCodeField);
        form.add(countryField, 2);
        form.add(emergencyContactNameField, emergencyContactPhoneField);
        section.add(form);
        return section;
    }

    private Component buildProfessionalTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("staff.tab.professional"), VaadinIcon.BRIEFCASE);
        FormLayout form = PilotDialogLayout.responsiveForm();

        roleCombo = new ComboBox<>(I18n.t("staff.field.role"));
        roleCombo.setItems(IEnumStaffRole.Types.values());
        roleCombo.setRequired(true);
        roleCombo.setItemLabelGenerator(r -> I18n.t("staff.role." + r.name()));

        statusCombo = new ComboBox<>(I18n.t("staff.field.status"));
        statusCombo.setItems(IEnumStaffStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(s -> I18n.t("staff.status." + s.name()));

        staffCategoryField = new TextField(I18n.t("staff.field.staffCategory"));
        staffCategoryField.setPlaceholder(I18n.t("staff.field.staffCategory.placeholder"));
        jobTitleField = new TextField(I18n.t("staff.field.jobTitle"));
        gradeField = new TextField(I18n.t("staff.field.grade"));
        siteField = new TextField(I18n.t("staff.field.site"));

        // ── Department (parent) ─────────────────────────────────────
        departmentField = new ComboBox<>(I18n.t("staff.field.department"));
        departmentField.setItems(loadDepartments());
        departmentField.setItemLabelGenerator(d -> label(d.getCode(), d.getName()));
        departmentField.setClearButtonVisible(true);
        departmentField.addValueChangeListener(e -> filterServicesByDepartment(e.getValue()));

        // ── Service (child of Department) ───────────────────────────
        serviceField = new ComboBox<>(I18n.t("staff.field.service"));
        serviceField.setItems(loadServices());           // populates allServices, then seeds the view
        serviceField.setItemLabelGenerator(s -> label(s.getCode(), s.getName()));
        serviceField.setClearButtonVisible(true);

        // ── Manager (picked from the existing staff) ────────────────
        managerField = new ComboBox<>(I18n.t("staff.field.manager"));
        managerField.setItems(loadStaffForManager());
        managerField.setItemLabelGenerator(this::managerLabel);
        managerField.setClearButtonVisible(true);

        form.add(roleCombo, statusCombo);
        form.add(staffCategoryField, jobTitleField);
        form.add(gradeField, siteField);
        form.add(departmentField, serviceField);          // same row, department first
        form.add(managerField, 2);
        section.add(form);
        return section;
    }

    private Component buildContractTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("staff.tab.contract"), VaadinIcon.FILE_TEXT);
        FormLayout form = PilotDialogLayout.responsiveForm();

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
        workScheduleField.setPlaceholder(I18n.t("staff.field.workSchedule.placeholder"));

        remainingLeaveField = new NumberField(I18n.t("staff.field.remainingLeave"));
        remainingLeaveField.setMin(0);
        remainingLeaveField.setStep(1);

        form.add(hireDatePicker, probationEndDatePicker);
        form.add(contractStartDatePicker, contractEndDatePicker);
        form.add(contractCombo, workloadCombo);
        form.add(weeklyHoursField, fteField);
        form.add(workScheduleField, remainingLeaveField);
        section.add(form);
        return section;
    }

    private Component buildTeachingTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("staff.tab.teaching"), VaadinIcon.ACADEMY_CAP);
        FormLayout form = PilotDialogLayout.responsiveForm();

        mainSubjectPicker = StaffTeachingPickers.singleSubjectPicker(subjectService);
        secondarySubjectsPicker = StaffTeachingPickers.subjectPicker(subjectService);
        teachingLevelsPicker = StaffTeachingPickers.levelPicker(levelService);

        languagesCombo = new MultiSelectComboBox<>(I18n.t("staff.field.languages"));
        languagesCombo.setItems(IEnumLanguage.Types.values());
        languagesCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));

        certificationsField = new TextField(I18n.t("staff.field.certifications"));
        certificationsField.setPlaceholder(I18n.t("staff.field.certifications.placeholder"));
        skillsField = new TextField(I18n.t("staff.field.skills"));
        skillsField.setPlaceholder(I18n.t("staff.field.skills.placeholder"));

        // ── Qualifications — chips, custom values allowed ───────────
        // Mirrors TeacherStaffEditor and the List<String> shape on StaffDto.
        qualificationsField = new MultiSelectComboBox<>(I18n.t("staff.field.qualifications"));
        qualificationsField.setAllowCustomValue(true);
        qualificationsField.setItemLabelGenerator(value -> value);
        qualificationsField.setClearButtonVisible(true);
        qualificationsField.addCustomValueSetListener(event -> {
            String newValue = event.getDetail();
            if (newValue == null || newValue.isBlank()) return;
            Set<String> items = new LinkedHashSet<>(
                    qualificationsField.getListDataView().getItems().toList());
            items.add(newValue);
            qualificationsField.setItems(items);
            Set<String> selected = new LinkedHashSet<>(
                    qualificationsField.getValue() == null ? Set.of() : qualificationsField.getValue());
            selected.add(newValue);
            qualificationsField.setValue(selected);
        });

        trainingsField = new TextField(I18n.t("staff.field.trainings"));
        trainingsField.setPlaceholder(I18n.t("staff.field.trainings.placeholder"));
        notesField = PilotDialogLayout.tall(new TextArea(I18n.t("staff.field.notes")));

        form.add(mainSubjectPicker, secondarySubjectsPicker);
        form.add(teachingLevelsPicker, languagesCombo);
        form.add(certificationsField, skillsField);
        form.add(trainingsField, 2);
        form.add(qualificationsField, 2);
        form.add(notesField, 2);
        section.add(form);
        return section;
    }

    private Component buildFilesTab() {
        VerticalLayout tab = PilotDialogLayout.stack();
        tab.add(buildSingleFileSection(), buildMultiFileSection());
        return tab;
    }

    private Component buildSingleFileSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("staff.field.primary.document"), VaadinIcon.FILE_TEXT_O);

        singleFileManager = customizeSingleFile(OneFilesManager.create()
                .dropLabel(I18n.t(singleFileDropKey()))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES))
                .build();

        section.add(PilotDialogLayout.help(I18n.t("staff.field.primary.document.help")), singleFileManager);
        return section;
    }

    private Component buildMultiFileSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("staff.field.additional.files"), VaadinIcon.FILE);

        filesManager = customizeMultiFile(AdditionalFilesManager.<StaffLinkedFileDto>empty()
                .dropLabel(I18n.t("staff.upload.drop.multi"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES))
                .build();

        section.add(PilotDialogLayout.help(I18n.t("staff.field.additional.files.help")), filesManager);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    final void fillFrom(StaffDto dto) {
        codeField.setValue(nvl(dto.getCode()));
        titleField.setValue(nvl(dto.getTitle()));
        firstNameField.setValue(nvl(dto.getFirstName()));
        lastNameField.setValue(nvl(dto.getLastName()));
        genderCombo.setValue(dto.getGender());
        birthDatePicker.setValue(dto.getBirthDate());
        nationalIdField.setValue(nvl(dto.getNationalId()));

        emailField.setValue(nvl(dto.getEmail()));
        phoneField.setValue(nvl(dto.getPhone()));
        addressField.setValue(nvl(dto.getAddress()));
        cityField.setValue(nvl(dto.getCity()));
        postalCodeField.setValue(nvl(dto.getPostalCode()));
        countryField.setValue(nvl(dto.getCountry()));
        emergencyContactNameField.setValue(nvl(dto.getEmergencyContactName()));
        emergencyContactPhoneField.setValue(nvl(dto.getEmergencyContactPhone()));

        roleCombo.setValue(dto.getRole());
        statusCombo.setValue(dto.getStatus());
        staffCategoryField.setValue(nvl(dto.getStaffCategory()));
        jobTitleField.setValue(nvl(dto.getJobTitle()));
        gradeField.setValue(nvl(dto.getGrade()));
        siteField.setValue(nvl(dto.getSite()));

        // Order matters: Department must be set BEFORE Service so the child
        // picker is already filtered when the persisted service is resolved.
        selectDepartment(dto.getDepartment());
        selectService(dto.getService());

        // Manager is independent of the department/service cascade.
        selectManager(dto.getManagerId());

        hireDatePicker.setValue(dto.getHireDate());
        contractStartDatePicker.setValue(dto.getContractStartDate());
        contractEndDatePicker.setValue(dto.getContractEndDate());
        probationEndDatePicker.setValue(dto.getProbationEndDate());
        contractCombo.setValue(dto.getContractType());
        workloadCombo.setValue(dto.getWorkload());
        weeklyHoursField.setValue(dto.getWeeklyHours());
        fteField.setValue(dto.getFte());
        workScheduleField.setValue(nvl(dto.getWorkSchedule()));
        remainingLeaveField.setValue(dto.getRemainingLeaveDays() == null
                ? null : dto.getRemainingLeaveDays().doubleValue());

        StaffTeachingPickers.selectSingleSubject(mainSubjectPicker,
                dto.getMainSubjectRef(), dto.getMainSubject());
        StaffTeachingPickers.selectSubjects(secondarySubjectsPicker, dto.getSecondarySubjects());
        StaffTeachingPickers.selectLevels(teachingLevelsPicker, dto.getTeachingLevels());

        languagesCombo.setValue(dto.getLanguages() == null
                ? new HashSet<>() : new HashSet<>(dto.getLanguages()));
        certificationsField.setValue(join(dto.getCertifications()));
        skillsField.setValue(join(dto.getSkills()));

        // Qualifications — populate the chips from the List<String>
        Set<String> quals = dto.getQualifications() == null
                ? new LinkedHashSet<>() : new LinkedHashSet<>(dto.getQualifications());
        qualificationsField.setItems(quals);
        qualificationsField.setValue(quals);

        trainingsField.setValue(join(dto.getTrainings()));
        notesField.setValue(nvl(dto.getNotes()));

        applyExistingPhoto(dto);
    }

    private void applyTo(StaffDto dto) {
        dto.setTitle(titleField.getValue());
        dto.setFirstName(firstNameField.getValue().trim());
        dto.setLastName(lastNameField.getValue().trim());
        dto.setGender(genderCombo.getValue());
        dto.setBirthDate(birthDatePicker.getValue());
        dto.setNationalId(nationalIdField.getValue());

        dto.setEmail(emailField.getValue().trim());
        dto.setPhone(phoneField.getValue());
        dto.setAddress(addressField.getValue());
        dto.setCity(cityField.getValue());
        dto.setPostalCode(postalCodeField.getValue());
        dto.setCountry(countryField.getValue());
        dto.setEmergencyContactName(emergencyContactNameField.getValue());
        dto.setEmergencyContactPhone(emergencyContactPhoneField.getValue());

        dto.setRole(roleCombo.getValue());
        dto.setStatus(statusCombo.getValue());
        dto.setStaffCategory(staffCategoryField.getValue());
        dto.setJobTitle(jobTitleField.getValue());
        dto.setGrade(gradeField.getValue());

        // Department must be written before Service — Service is derived from
        // the selected Department, and the UI keeps the pair consistent.
        DepartmentMinDto selectedDepartment = departmentField.getValue();
        dto.setDepartment(selectedDepartment == null ? null : selectedDepartment.getCode());

        ServiceMinDto selectedService = serviceField.getValue();
        dto.setService(selectedService == null ? null : selectedService.getCode());

        dto.setSite(siteField.getValue());

        StaffMinDto selectedManager = managerField.getValue();
        dto.setManagerId(selectedManager == null ? null : selectedManager.getId());

        dto.setHireDate(hireDatePicker.getValue());
        dto.setContractStartDate(contractStartDatePicker.getValue());
        dto.setContractEndDate(contractEndDatePicker.getValue());
        dto.setProbationEndDate(probationEndDatePicker.getValue());
        dto.setContractType(contractCombo.getValue());
        dto.setWorkload(workloadCombo.getValue());
        dto.setWeeklyHours(weeklyHoursField.getValue());
        dto.setFte(fteField.getValue());
        dto.setWorkSchedule(workScheduleField.getValue());
        dto.setRemainingLeaveDays(remainingLeaveField.getValue() != null
                ? remainingLeaveField.getValue().intValue() : emptyLeaveDays());

        SubjectDto mainSubject = StaffTeachingPickers.toMainSubject(mainSubjectPicker.getSelectedItems());
        if (mainSubject != null) {
            dto.setMainSubject(mainSubject.getCode());
            dto.setMainSubjectRef(mainSubject);
        } else {
            dto.setMainSubject(null);
            dto.setMainSubjectRef(null);
        }
        dto.setSecondarySubjects(StaffTeachingPickers.toSubjectDtos(
                secondarySubjectsPicker.getSelectedItems()));
        dto.setTeachingLevels(StaffTeachingPickers.toLevelDtos(
                teachingLevelsPicker.getSelectedItems()));
        dto.setLanguages(languagesCombo.getValue() == null
                ? List.of() : List.copyOf(languagesCombo.getValue()));
        dto.setCertifications(csv(certificationsField.getValue()));
        dto.setSkills(csv(skillsField.getValue()));

        // Qualifications — Set<String> from chips → List<String> on the DTO
        Set<String> quals = qualificationsField.getValue();
        dto.setQualifications(quals == null || quals.isEmpty()
                ? List.of() : new ArrayList<>(quals));

        dto.setTrainings(csv(trainingsField.getValue()));
        dto.setNotes(notesField.getValue());
    }

    private boolean isValid() {
        if (firstNameField.getValue().isBlank()
                || lastNameField.getValue().isBlank()
                || emailField.getValue().isBlank()
                || roleCombo.getValue() == null
                || statusCombo.getValue() == null
                || contractCombo.getValue() == null) {
            append(I18n.t("staff.error.required.fields"));
            return false;
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * Lookup pickers — Department → Service cascade
     * ══════════════════════════════════════════════════════════════ */

    private List<ServiceMinDto> loadServices() {
        if (serviceLookupApi == null) {
            allServices = List.of();
            return allServices;
        }
        try {
            List<ServiceMinDto> items = serviceLookupApi.findAllList().getBody();
            allServices = items == null ? List.of() : items;
            return allServices;
        } catch (Exception e) {
            log.warn("Failed to load services for staff form", e);
            allServices = List.of();
            return allServices;
        }
    }

    private List<DepartmentMinDto> loadDepartments() {
        if (departmentLookupApi == null) return List.of();
        try {
            List<DepartmentMinDto> items = departmentLookupApi.findAllList().getBody();
            return items == null ? List.of() : items;
        } catch (Exception e) {
            log.warn("Failed to load departments for staff form", e);
            return List.of();
        }
    }

    private void filterServicesByDepartment(DepartmentMinDto department) {
        String deptCode = department == null ? null : department.getCode();

        List<ServiceMinDto> filtered = (deptCode == null || deptCode.isBlank())
                ? allServices
                : allServices.stream()
                .filter(s -> deptCode.equals(s.getDepartmentCode()))
                .toList();

        serviceField.setItems(filtered);

        ServiceMinDto currentService = serviceField.getValue();
        if (currentService != null
                && deptCode != null && !deptCode.isBlank()
                && !deptCode.equals(currentService.getDepartmentCode())) {
            serviceField.clear();
        }
    }

    private static String label(String code, String name) {
        if (name != null && !name.isBlank()) return name;
        return code == null ? "" : code;
    }

    private void selectDepartment(String code) {
        if (code == null || code.isBlank()) {
            departmentField.clear();
            return;
        }
        DepartmentMinDto match = departmentField.getListDataView().getItems()
                .filter(d -> code.equals(d.getCode()))
                .findFirst()
                .orElse(null);
        if (match == null) {
            try {
                match = DepartmentDto.builder().code(code).name(code).build();
                List<DepartmentMinDto> items = new ArrayList<>(
                        departmentField.getListDataView().getItems().toList());
                items.add(match);
                departmentField.setItems(items);
            } catch (Exception e) {
                log.warn("Could not build placeholder department for code {}", code, e);
                departmentField.clear();
                return;
            }
        }
        departmentField.setValue(match);   // fires filterServicesByDepartment
    }

    private void selectService(String code) {
        if (code == null || code.isBlank()) {
            serviceField.clear();
            return;
        }

        ServiceMinDto match = serviceField.getListDataView().getItems()
                .filter(s -> code.equals(s.getCode()))
                .findFirst()
                .orElse(null);

        if (match == null) {
            match = allServices.stream()
                    .filter(s -> code.equals(s.getCode()))
                    .findFirst()
                    .orElse(null);
        }

        if (match == null) {
            try {
                match = ServiceDto.builder().code(code).name(code).build();
            } catch (Exception e) {
                log.warn("Could not build placeholder service for code {}", code, e);
                serviceField.clear();
                return;
            }
        }

        List<ServiceMinDto> items = new ArrayList<>(serviceField.getListDataView().getItems().toList());
        boolean present = items.stream().anyMatch(s -> code.equals(s.getCode()));
        if (!present) {
            items.add(match);
            serviceField.setItems(items);
        }
        serviceField.setValue(match);
    }

    /* ══════════════════════════════════════════════════════════════
     * Manager picker — choose from the existing staff
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Loads the staff catalogue once for the manager picker, excluding the
     * staff currently being edited ({@link #excludedStaffId()}) so a user can
     * never set themselves as their own manager.
     */
    private List<StaffMinDto> loadStaffForManager() {
        if (service == null) return List.of();
        List<StaffMinDto> all = new ArrayList<>();
        try {
            List<StaffMinDto> items = service.findAllList().getBody();
            if (items != null) all.addAll(items);
        } catch (Exception e) {
            log.warn("Failed to load staff for manager picker", e);
        }
        Long self = excludedStaffId();
        if (self != null) {
            all.removeIf(s -> self.equals(s.getId()));
        }
        return all;
    }

    /**
     * Label for the manager combo: {@code firstName lastName (email)} — the
     * email disambiguates staff members with identical names. Falls back to the
     * code, then to {@code #id}, so a chip is never empty.
     */
    private String managerLabel(StaffMinDto s) {
        if (s == null) return "";
        String name = joinNames(s.getFirstName(), s.getLastName());
        if (name.isEmpty()) {
            if (s.getCode() != null && !s.getCode().isBlank()) return s.getCode();
            return s.getId() == null ? "" : "#" + s.getId();
        }
        if (s.getEmail() != null && !s.getEmail().isBlank()) {
            return name + " (" + s.getEmail() + ")";
        }
        return name;
    }

    /**
     * Selects the manager matching {@code managerId}. When the id is not in
     * the picker (manager since deleted), a minimal stub is added so the value
     * survives a round-trip and is displayed as {@code #id}.
     */
    private void selectManager(Long managerId) {
        if (managerId == null) {
            managerField.clear();
            return;
        }
        StaffMinDto match = managerField.getListDataView().getItems()
                .filter(s -> managerId.equals(s.getId()))
                .findFirst()
                .orElse(null);
        if (match == null) {
            try {
                match = StaffMinDto.builder().id(managerId).build();
                List<StaffMinDto> items = new ArrayList<>(
                        managerField.getListDataView().getItems().toList());
                items.add(match);
                managerField.setItems(items);
            } catch (Exception e) {
                log.warn("Could not build placeholder manager for id {}", managerId, e);
                managerField.clear();
                return;
            }
        }
        managerField.setValue(match);
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected final boolean onOk() {
        if (!isValid()) return false;

        if (loadingHandler != null) loadingHandler.accept(true);
        try {
            StaffDto dto = target();
            applyTo(dto);

            Long staffId = persist(dto);
            if (staffId == null) return false;

            int failures = uploadAttachments(staffId);
            afterSaved(dto);
            if (failures == 0) {
                append(I18n.t(messagePrefix + ".success"));
            } else {
                append(I18n.t(messagePrefix + ".success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error saving staff", e);
            append(I18n.t(messagePrefix + ".error", e.getMessage()));
            return false;
        } finally {
            if (loadingHandler != null) loadingHandler.accept(false);
        }
    }

    private int uploadAttachments(Long staffId) {
        int failures = 0;

        if (photoSection.getSelectedFile() != null) {
            try {
                ResponseEntity<StaffDto> response =
                        service.uploadImage(staffId, photoSection.getSelectedFile());
                if (!response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("staff.image.upload.error", "HTTP " + response.getStatusCode()));
                }
            } catch (Exception ex) {
                failures++;
                log.error("Image upload failed for staff {}", staffId, ex);
                append(I18n.t("staff.image.upload.error", ex.getMessage()));
            }
        }

        if (singleFileManager.isMarkedForDeletion() && singleFileManager.getPendingFile() == null) {
            try {
                service.deleteFile(staffId);
            } catch (Exception ex) {
                failures++;
                log.error("Single file delete failed for staff {}", staffId, ex);
                append(I18n.t("staff.file.delete.error", ex.getMessage()));
            }
        }
        if (singleFileManager.getPendingFile() != null) {
            try {
                ResponseEntity<StaffDto> response = service.uploadFile(
                        staffId, singleFileManager.getPendingFile().toMultipartFile());
                if (!response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("staff.file.upload.error", "HTTP " + response.getStatusCode()));
                }
            } catch (Exception ex) {
                failures++;
                log.error("Single file upload failed for staff {}", staffId, ex);
                append(I18n.t("staff.file.upload.error", ex.getMessage()));
            }
        }

        for (PendingFile pending : filesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<StaffLinkedFileDto>> response =
                        service.uploadAdditionalFile(staffId, pending.toMultipartFile());
                if (!response.getStatusCode().is2xxSuccessful()) {
                    failures++;
                    append(I18n.t("staff.upload.error", response.getStatusCode()));
                }
            } catch (Exception ex) {
                failures++;
                log.error("Multi-file upload failed for staff {}", staffId, ex);
                append(I18n.t("staff.upload.error", ex.getMessage()));
            }
        }
        filesManager.clearPendingFiles();
        return failures;
    }

    private void applyExistingPhoto(StaffDto dto) {
        String avatar = resolveAvatar(dto);
        if (avatar != null && !avatar.isBlank()) {
            photoSection.showExisting(avatar);
        }
    }

    private String resolveAvatar(StaffDto dto) {
        if (dto == null) return null;
        if (dto.getId() != null) {
            try {
                byte[] bytes = downloadProfileImage(dto.getId());
                if (bytes != null && bytes.length > 0) {
                    return toImageDataUri(bytes);
                }
            } catch (Exception e) {
                log.warn("Failed to download avatar for staff {}", dto.getId(), e);
            }
        }
        return dto.getImagePath();
    }
}