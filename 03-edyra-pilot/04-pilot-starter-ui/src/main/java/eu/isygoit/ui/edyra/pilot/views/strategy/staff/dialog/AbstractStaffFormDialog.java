package eu.isygoit.ui.edyra.pilot.views.strategy.staff.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.ComboBoxVariant;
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
import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.DepartmentServiceApi;
import eu.isygoit.api.ServiceServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.AbstractEditionDialog;
import eu.isygoit.ui.common.dialog.ProfilePhotoSection;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.common.validation.CommonValidators;
import eu.isygoit.ui.edyra.pilot.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.*;
import java.util.function.BiFunction;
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
 * <p>
 * The professional tab's <b>staff category</b>, <b>job title</b> and
 * <b>grade</b> are annex-backed pickers (see {@link AnnexPickers}) fed
 * respectively from {@code STAFFCAT}, {@code STAFFJOB} and
 * {@code STAFFGRADE}. A brand-new value typed by the user is persisted to the
 * annex with the current UI language.
 * <p>
 * Linked-file categories (primary document and additional files) are
 * annex-backed the same way, fed from {@value #STAFF_FILE_CATEGORY_TABLE}:
 * the user picks an existing value or types a new one, which is inserted into
 * the annex with the current UI language (see {@link #fileCategoryEditor()}).
 * The picker degrades to a plain text field if the {@link AnnexServiceApi}
 * injected into the dialog is {@code null}.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractStaffFormDialog extends AbstractEditionDialog {

    /**
     * Annex table that stores the staff file categories (primary document and
     * additional files).
     */
    private static final String STAFF_FILE_CATEGORY_TABLE = "STFFILECAT";

    final StaffFacadeServiceApi service;
    private final Consumer<Boolean> loadingHandler;
    private final String messagePrefix;
    private final ServiceServiceApi serviceLookupApi;
    private final DepartmentServiceApi departmentLookupApi;
    private final AnnexServiceApi annexService;
    /* identity */
    TextField titleField;
    TextField firstNameField;
    TextField lastNameField;
    ComboBox<IEnumGender.Types> genderCombo;
    DatePicker birthDatePicker;
    TextField nationalIdField;
    /* contact */
    EmailField emailField;
    TextField accountCodeField;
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
    ComboBox<String> staffCategoryField;
    ComboBox<String> jobTitleField;
    ComboBox<String> gradeField;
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
    /* teaching-related staff details */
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
    AdditionalFilesManager<StaffLinkedFileDto> additionalFilesManager;
    /**
     * Full catalogue of services, loaded once. {@link #serviceField} shows a
     * filtered view of this list (see {@link #filterServicesByDepartment}).
     */
    private List<ServiceMinDto> allServices = List.of();

    AbstractStaffFormDialog(String title,
                            Runnable onSuccess,
                            String messagePrefix,
                            Consumer<Boolean> loadingHandler,
                            StaffFacadeServiceApi service,
                            ServiceServiceApi serviceLookupApi,
                            DepartmentServiceApi departmentLookupApi,
                            AnnexServiceApi annexService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.loadingHandler = loadingHandler;
        this.service = service;
        this.serviceLookupApi = serviceLookupApi;
        this.departmentLookupApi = departmentLookupApi;
        this.annexService = annexService;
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

    private static void configureChips(MultiSelectComboBox<String> field) {
        field.setAllowCustomValue(true);
        field.setItemLabelGenerator(value -> value);
        field.setClearButtonVisible(true);
        field.addCustomValueSetListener(event -> {
            String newValue = event.getDetail();
            if (newValue == null || newValue.isBlank()) return;
            String trimmed = newValue.trim();

            Set<String> selected = new LinkedHashSet<>(
                    field.getValue() == null ? Set.of() : field.getValue());
            selected.add(trimmed);

            Set<String> items = new LinkedHashSet<>(field.getListDataView().getItems().toList());
            items.add(trimmed);
            field.setItems(items);
            field.setValue(selected);
        });
    }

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

    private static List<String> chipsToList(MultiSelectComboBox<String> field) {
        Set<String> value = field.getValue();
        return value == null || value.isEmpty() ? List.of() : new ArrayList<>(value);
    }

    private static String label(String code, String name) {
        if (name != null && !name.isBlank()) return name;
        return code == null ? "" : code;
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

    /* ══════════════════════════════════════════════════════════════
     * Layout
     * ══════════════════════════════════════════════════════════════ */

    protected byte[] downloadProfileImage(Long id) {
        return null;
    }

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

        form.add(titleField);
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

        accountCodeField = new TextField(I18n.t("staff.field.account.code"));
        accountCodeField.setPlaceholder(I18n.t("staff.field.account.code.placeholder"));
        accountCodeField.setHelperText(I18n.t("staff.field.account.code.help"));

        phoneField = new PhoneField(I18n.t("staff.field.phone"));
        phoneField.setPlaceholder(I18n.t("staff.field.phone.placeholder"));

        addressField = new TextField(I18n.t("staff.field.address"));
        cityField = new TextField(I18n.t("staff.field.city"));
        postalCodeField = new TextField(I18n.t("staff.field.postalCode"));
        countryField = new TextField(I18n.t("staff.field.country"));
        emergencyContactNameField = new TextField(I18n.t("staff.field.emergencyContactName"));
        emergencyContactPhoneField = new PhoneField(I18n.t("staff.field.emergencyContactPhone"));

        form.add(emailField, phoneField);
        form.add(accountCodeField, 2);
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

        // Annex-backed pickers — brand-new values are persisted to the annex
        // with the current UI language (see AnnexPickers).
        staffCategoryField = AnnexPickers.picker(
                "staff.field.staffCategory", "STAFFCAT",
                annexService, AnnexPickers.currentLanguage());
        staffCategoryField.setPlaceholder(I18n.t("staff.field.staffCategory.placeholder"));

        jobTitleField = AnnexPickers.picker(
                "staff.field.jobTitle", "STAFFJOB",
                annexService, AnnexPickers.currentLanguage());

        gradeField = AnnexPickers.picker(
                "staff.field.grade", "STAFFGRADE",
                annexService, AnnexPickers.currentLanguage());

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

        languagesCombo = new MultiSelectComboBox<>(I18n.t("staff.field.languages"));
        languagesCombo.setItems(IEnumLanguage.Types.values());
        languagesCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));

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

        form.add(languagesCombo, certificationsField);
        form.add(skillsField, qualificationsField);
        form.add(trainingsField, 2);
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
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor()))
                .build();

        section.add(PilotDialogLayout.help(I18n.t("staff.field.primary.document.help")), singleFileManager);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO <-> form
     * ══════════════════════════════════════════════════════════════ */

    private Component buildMultiFileSection() {
        VerticalLayout section = PilotDialogLayout.section(
                I18n.t("staff.field.additional.files"), VaadinIcon.FILE);

        additionalFilesManager = customizeMultiFile(AdditionalFilesManager.<StaffLinkedFileDto>empty()
                .dropLabel(I18n.t("staff.upload.drop.multi"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES)
                .categoryEditor(fileCategoryEditor()))
                .build();

        section.add(PilotDialogLayout.help(I18n.t("staff.field.additional.files.help")), additionalFilesManager);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * File category editor (annex-backed)
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Factory that turns the category cell of every linked-file row (primary
     * document and additional files) into an annex-backed picker fed from
     * {@value #STAFF_FILE_CATEGORY_TABLE}. Free text is allowed: a value not
     * already in the annex is inserted with the current UI language (see
     * {@link AnnexPickers}).
     *
     * <p>Returns {@code null} when the {@link AnnexServiceApi} injected into
     * the dialog is {@code null}, so callers keep the default text-field
     * behaviour.
     */
    private BiFunction<String, Consumer<String>, Component> fileCategoryEditor() {
        if (annexService == null) {
            log.warn("AnnexServiceApi is null; staff file categories will stay free-text");
            return null;
        }
        return (currentValue, onChange) -> {
            ComboBox<String> picker = AnnexPickers.pickerWithoutLabel(
                    "files.category.placeholder",
                    STAFF_FILE_CATEGORY_TABLE,
                    annexService,
                    AnnexPickers.currentLanguage());
            picker.addThemeVariants(ComboBoxVariant.LUMO_SMALL);
            picker.setAriaLabel(I18n.t("files.category.placeholder"));
            picker.setWidthFull();
            // Seed the value before the listener so the initial set does not fire
            // onChange (which, for a committed file, would hit the backend).
            AnnexPickers.select(picker, currentValue);
            picker.addValueChangeListener(e -> onChange.accept(e.getValue()));
            return picker;
        };
    }

    final void fillFrom(StaffDto dto) {
        titleField.setValue(nvl(dto.getTitle()));
        firstNameField.setValue(nvl(dto.getFirstName()));
        lastNameField.setValue(nvl(dto.getLastName()));
        genderCombo.setValue(dto.getGender());
        birthDatePicker.setValue(dto.getBirthDate());
        nationalIdField.setValue(nvl(dto.getNationalId()));

        emailField.setValue(nvl(dto.getEmail()));
        accountCodeField.setValue(nvl(dto.getAccountCode()));
        phoneField.setValue(nvl(dto.getPhone()));
        addressField.setValue(nvl(dto.getAddress()));
        cityField.setValue(nvl(dto.getCity()));
        postalCodeField.setValue(nvl(dto.getPostalCode()));
        countryField.setValue(nvl(dto.getCountry()));
        emergencyContactNameField.setValue(nvl(dto.getEmergencyContactName()));
        emergencyContactPhoneField.setValue(nvl(dto.getEmergencyContactPhone()));

        roleCombo.setValue(dto.getRole());
        statusCombo.setValue(dto.getStatus());

        // Annex-backed pickers — a stored value not in the current list is
        // appended so it stays visible and round-trips on save.
        AnnexPickers.select(staffCategoryField, dto.getStaffCategory());
        AnnexPickers.select(jobTitleField, dto.getJobTitle());
        AnnexPickers.select(gradeField, dto.getGrade());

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

        languagesCombo.setValue(dto.getLanguages() == null
                ? new HashSet<>() : new HashSet<>(dto.getLanguages()));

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
        dto.setAccountCode(accountCodeField.getValue() == null || accountCodeField.getValue().isBlank()
                ? null : accountCodeField.getValue().trim());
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

        dto.setLanguages(languagesCombo.getValue() == null
                ? List.of() : List.copyOf(languagesCombo.getValue()));

        dto.setCertifications(chipsToList(certificationsField));
        dto.setSkills(chipsToList(skillsField));
        dto.setQualifications(chipsToList(qualificationsField));
        dto.setTrainings(chipsToList(trainingsField));

        dto.setNotes(notesField.getValue());

        dto.setFileCategory(singleFileManager.getFileCategory());
    }

    /* ══════════════════════════════════════════════════════════════
     * Lookup pickers — Department → Service cascade
     * ══════════════════════════════════════════════════════════════ */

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

    /**
     * Label for the manager picker: {@code name (code)} when both exist,
     * falling back through {@code name} → {@code code} → {@code #id}. The
     * code is the tenant-unique business identifier, so it disambiguates
     * staff with the same name far better than the email.
     */
    private String managerLabel(StaffMinDto s) {
        if (s == null) return "";
        String name = joinNames(s.getFirstName(), s.getLastName());
        String code = s.getCode() == null || s.getCode().isBlank() ? null : s.getCode();
        if (!name.isEmpty()) {
            return code == null ? name : name + " (" + code + ")";
        }
        if (code != null) return code;
        return s.getId() == null ? "" : "#" + s.getId();
    }

    /**
     * Selects the manager on the picker. When the stored manager is not part of
     * the loaded staff list (archived, tenant-scoped out, or simply not in the
     * default page of the picker), the full record is fetched by ID so the
     * picker displays their real name instead of a {@code #id} stub. If the
     * fetch fails, a {@code #id} stub is still inserted so the assignment is
     * not silently dropped on save.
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
            match = fetchStaffById(managerId);
            List<StaffMinDto> items = new ArrayList<>(
                    managerField.getListDataView().getItems().toList());
            items.add(match);
            managerField.setItems(items);
        }
        managerField.setValue(match);
    }

    /**
     * Fetches a staff record by ID and returns a minimal projection suitable
     * for display in the manager picker. Falls back to a {@code #id} stub when
     * the record no longer exists or the call fails.
     */
    private StaffMinDto fetchStaffById(Long id) {
        if (id == null) return StaffMinDto.builder().build();
        try {
            ResponseEntity<StaffDto> response = service.findById(id);
            if (response != null
                    && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                StaffDto full = response.getBody();
                return StaffMinDto.builder()
                        .id(full.getId())
                        .code(full.getCode())
                        .firstName(full.getFirstName())
                        .lastName(full.getLastName())
                        .email(full.getEmail())
                        .phone(full.getPhone())
                        .role(full.getRole())
                        .status(full.getStatus())
                        .build();
            }
        } catch (Exception e) {
            log.warn("Failed to fetch manager {} by id", id, e);
        }
        return StaffMinDto.builder().id(id).build();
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
                singleFileManager.getPendingFile().storeSingleCategory(cat -> service.updateFileCategory(staffId, cat));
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

        for (PendingFile pending : additionalFilesManager.getPendingFiles()) {
            try {
                ResponseEntity<List<StaffLinkedFileDto>> response =
                        service.uploadAdditionalFile(staffId, pending.toMultipartFile());
                pending.storeCategory(response, (fid, cat) -> service.updateAdditionalFileCategory(staffId, fid, cat));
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
        additionalFilesManager.clearPendingFiles();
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