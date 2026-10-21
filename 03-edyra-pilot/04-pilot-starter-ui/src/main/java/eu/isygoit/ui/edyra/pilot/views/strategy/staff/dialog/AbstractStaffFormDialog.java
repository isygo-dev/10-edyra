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
import com.vaadin.flow.data.binder.ValueContext;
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
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.ProfilePhotoSection;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import eu.isygoit.ui.common.validation.CommonValidators;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the staff create/update dialogs.
 * <p>
 * The teaching tab's free-text list fields — {@code certifications},
 * {@code skills}, {@code qualifications} and {@code trainings} — are
 * {@link MultiSelectComboBox}es with {@code setAllowCustomValue(true)}: every
 * entered value becomes a chip, matching the {@code List<String>} shape they
 * have on {@link StaffDto}. {@code languages} stays a
 * {@link MultiSelectComboBox} over the {@link IEnumLanguage.Types} enum — enum
 * chips, not free text.
 * <p>
 * The professional tab's {@code departmentField} and {@code serviceField}
 * are a single-select cascade driven by {@link DepartmentServiceApi} and
 * {@link ServiceServiceApi}; the department is displayed first, the service is
 * filtered on the selected department's {@code code}. Both pickers <b>store
 * the code</b> on the DTO and <b>display the name</b>; a minimal stub is added
 * when the persisted code is not in the list.
 * <p>
 * The <b>manager</b> is chosen from the existing staff through
 * {@link StaffFacadeServiceApi}: the current staff is excluded via
 * {@link #excludedStaffId()}, labels display {@code firstName lastName (email)},
 * and a stub {@code #id} label is used when a persisted manager has since been
 * deleted.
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
    PhoneField phoneField;
    TextField addressField;
    TextField cityField;
    TextField postalCodeField;
    TextField countryField;
    TextField emergencyContactNameField;
    PhoneField emergencyContactPhoneField;

    /* professional */
    ComboBox<IEnumStaffRole.Types> roleCombo;
    ComboBox<IEnumStaffStatus.Types> statusCombo;
    TextField staffCategoryField;
    TextField jobTitleField;
    TextField gradeField;
    ComboBox<DepartmentMinDto> departmentField;
    ComboBox<ServiceMinDto> serviceField;
    TextField siteField;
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

    /* free-value chips — one entry per value, custom values allowed */
    MultiSelectComboBox<String> certificationsField;
    MultiSelectComboBox<String> skillsField;
    MultiSelectComboBox<String> qualificationsField;
    MultiSelectComboBox<String> trainingsField;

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

    private static String joinNames(String first, String last) {
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    /**
     * Configures a free-value chips field (custom values allowed).
     *
     * <p><b>Important:</b> the current selection is captured <b>before</b>
     * {@link MultiSelectComboBox#setItems} is called, because that method
     * resets the current value. Reading {@code getValue()} after
     * {@code setItems(...)} would return an empty set, causing every previously
     * entered chip to be dropped on each new custom value.
     */
    private static void configureChips(MultiSelectComboBox<String> field) {
        field.setAllowCustomValue(true);
        field.setItemLabelGenerator(value -> value);
        field.setClearButtonVisible(true);
        field.addCustomValueSetListener(event -> {
            String newValue = event.getDetail();
            if (newValue == null || newValue.isBlank()) return;
            String trimmed = newValue.trim();

            // 1. Capture the current selection FIRST — setItems(...) below resets it.
            Set<String> selected = new LinkedHashSet<>(
                    field.getValue() == null ? Set.of() : field.getValue());
            selected.add(trimmed);

            // 2. Extend the item list with the new value
            Set<String> items = new LinkedHashSet<>(field.getListDataView().getItems().toList());
            items.add(trimmed);
            field.setItems(items);

            // 3. Reapply the combined selection
            field.setValue(selected);
        });
    }

    /**
     * Populates a free-value chips field from a {@code List<String>}. Blank or
     * {@code null} entries are dropped, remaining values are trimmed. Each
     * value becomes both an available item and a selected chip.
     */
    private static void populateChips(MultiSelectComboBox<String> field, List<String> values) {
        Set<String> items = new LinkedHashSet<>();
        if (values != null) {
            for (String value : values) {
                if (value != null && !value.isBlank()) items.add(value.trim());
            }
        }
        field.setItems(items);
        field.setValue(items);
    }

    /** Extracts the current chips as a non-null {@link List}. */
    private static List<String> chipsToList(MultiSelectComboBox<String> field) {
        Set<String> value = field.getValue();
        return value == null || value.isEmpty() ? List.of() : new ArrayList<>(value);
    }

    abstract String photoButtonKey();

    abstract String singleFileDropKey();

    abstract StaffDto target();

    abstract Long persist(StaffDto dto);

    abstract int emptyLeaveDays();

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
        MaskedDatePicker.applyMask(birthDatePicker);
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

        phoneField = new PhoneField(I18n.t("staff.field.phone"));
        phoneField.setPlaceholder(I18n.t("staff.field.phone.placeholder"));

        addressField = new TextField(I18n.t("staff.field.address"));
        cityField = new TextField(I18n.t("staff.field.city"));
        postalCodeField = new TextField(I18n.t("staff.field.postalCode"));
        countryField = new TextField(I18n.t("staff.field.country"));
        emergencyContactNameField = new TextField(I18n.t("staff.field.emergencyContactName"));
        emergencyContactPhoneField = new PhoneField(I18n.t("staff.field.emergencyContactPhone"));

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

        departmentField = new ComboBox<>(I18n.t("staff.field.department"));
        departmentField.setItems(loadDepartments());
        departmentField.setItemLabelGenerator(d -> label(d.getCode(), d.getName()));
        departmentField.setClearButtonVisible(true);
        departmentField.addValueChangeListener(e -> filterServicesByDepartment(e.getValue()));

        serviceField = new ComboBox<>(I18n.t("staff.field.service"));
        serviceField.setItems(loadServices());
        serviceField.setItemLabelGenerator(s -> label(s.getCode(), s.getName()));
        serviceField.setClearButtonVisible(true);

        managerField = new ComboBox<>(I18n.t("staff.field.manager"));
        managerField.setItems(loadStaffForManager());
        managerField.setItemLabelGenerator(this::managerLabel);
        managerField.setClearButtonVisible(true);

        form.add(roleCombo, statusCombo);
        form.add(staffCategoryField, jobTitleField);
        form.add(gradeField, siteField);
        form.add(departmentField, serviceField);
        form.add(managerField, 2);
        section.add(form);
        return section;
    }

    private Component buildContractTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("staff.tab.contract"), VaadinIcon.FILE_TEXT);
        FormLayout form = PilotDialogLayout.responsiveForm();

        hireDatePicker = new DatePicker(I18n.t("staff.field.hireDate"));
        MaskedDatePicker.applyMask(hireDatePicker);
        contractStartDatePicker = new DatePicker(I18n.t("staff.field.contractStartDate"));
        MaskedDatePicker.applyMask(contractStartDatePicker);
        contractEndDatePicker = new DatePicker(I18n.t("staff.field.contractEndDate"));
        MaskedDatePicker.applyMask(contractEndDatePicker);
        probationEndDatePicker = new DatePicker(I18n.t("staff.field.probationEndDate"));
        MaskedDatePicker.applyMask(probationEndDatePicker);

        // Period coherence: contract start/end, and hire date vs. probation end (UI-level guard;
        // this dialog uses direct getValue()/setValue() wiring, not a Binder, so there is no
        // binder chain to attach a notBefore validator to).
        DatePeriodBinder.bind(contractStartDatePicker, contractEndDatePicker);
        DatePeriodBinder.bind(hireDatePicker, probationEndDatePicker);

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

        // Languages — enum chips (fixed option set, not free text)
        languagesCombo = new MultiSelectComboBox<>(I18n.t("staff.field.languages"));
        languagesCombo.setItems(IEnumLanguage.Types.values());
        languagesCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));

        // Free-value chips
        certificationsField = new MultiSelectComboBox<>(I18n.t("staff.field.certifications"));
        certificationsField.setPlaceholder(I18n.t("staff.field.certifications.placeholder"));
        configureChips(certificationsField);

        skillsField = new MultiSelectComboBox<>(I18n.t("staff.field.skills"));
        skillsField.setPlaceholder(I18n.t("staff.field.skills.placeholder"));
        configureChips(skillsField);

        qualificationsField = new MultiSelectComboBox<>(I18n.t("staff.field.qualifications"));
        configureChips(qualificationsField);

        trainingsField = new MultiSelectComboBox<>(I18n.t("staff.field.trainings"));
        trainingsField.setPlaceholder(I18n.t("staff.field.trainings.placeholder"));
        configureChips(trainingsField);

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

        selectDepartment(dto.getDepartment());
        selectService(dto.getService());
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

        // Free-value chips — populate from the List<String> fields
        populateChips(certificationsField, dto.getCertifications());
        populateChips(skillsField, dto.getSkills());
        populateChips(qualificationsField, dto.getQualifications());
        populateChips(trainingsField, dto.getTrainings());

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

        // Free-value chips → List<String> on the DTO
        dto.setCertifications(chipsToList(certificationsField));
        dto.setSkills(chipsToList(skillsField));
        dto.setQualifications(chipsToList(qualificationsField));
        dto.setTrainings(chipsToList(trainingsField));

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

        ValueContext ctx = new ValueContext();
        if (CommonValidators.email("Invalid email address")
                .apply(emailField.getValue(), ctx).isError()) {
            append("Invalid email address");
            return false;
        }
        if (CommonValidators.phone("Invalid phone number")
                .apply(phoneField.getValue(), ctx).isError()
                || CommonValidators.phone("Invalid phone number")
                .apply(emergencyContactPhoneField.getValue(), ctx).isError()) {
            append("Invalid phone number");
            return false;
        }
        if (CommonValidators.<LocalDate>notBefore(contractStartDatePicker::getValue,
                        "Contract end date must not be before contract start date")
                .apply(contractEndDatePicker.getValue(), ctx).isError()) {
            append("Contract end date must not be before contract start date");
            return false;
        }
        if (CommonValidators.<LocalDate>notBefore(hireDatePicker::getValue,
                        "Probation end date must not be before hire date")
                .apply(probationEndDatePicker.getValue(), ctx).isError()) {
            append("Probation end date must not be before hire date");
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
        departmentField.setValue(match);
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
     * Manager picker
     * ══════════════════════════════════════════════════════════════ */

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