package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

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
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.enums.IEnumContractType;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.enums.IEnumWorkload;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import eu.isygoit.ui.common.dialog.ProfilePhotoSection;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Shared form of the staff create/update dialogs: every editable {@link StaffDto}
 * field is declared here once, in six tabs (identity, contact, professional,
 * contract, teaching, files). {@code id} is never shown, {@code code} is always
 * read-only (assigned by the server) and {@code imagePath}, {@code mainSubjectRef}
 * and the file-entity fields are managed by upload / computed by the server.
 * Subclasses only decide how the DTO is persisted.
 *
 * <p>The profile photo is <b>downloaded</b> through the
 * {@link #downloadProfileImage(Long)} hook (implemented by the update dialog
 * using the matching image service) rather than read from the DTO's static
 * {@code imagePath}; the path is only used as a fallback.
 *
 * <p>Subclasses must call {@link #buildForm()} at the end of their constructor,
 * once their own fields are assigned.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
abstract class AbstractStaffFormDialog extends PilotActionDialog {

    final StaffFacadeServiceApi service;
    private final Consumer<Boolean> loadingHandler;
    private final String messagePrefix;
    private final SchoolLevelServiceApi levelService;
    private final SubjectServiceApi subjectService;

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
    TextField serviceField;
    TextField siteField;
    TextField departmentField;
    NumberField managerIdField;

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
    TextField mainSubjectField;
    MultiSelectComboBox<SubjectMinDto> secondarySubjectsPicker;
    MultiSelectComboBox<SchoolLevelMinDto> teachingLevelsPicker;
    MultiSelectComboBox<IEnumLanguage.Types> languagesCombo;
    TextField certificationsField;
    TextField skillsField;
    TextArea qualificationsField;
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
                            SubjectServiceApi subjectService) {
        super(title, onSuccess);
        this.messagePrefix = messagePrefix;
        this.loadingHandler = loadingHandler;
        this.service = service;
        this.levelService = levelService;
        this.subjectService = subjectService;
    }

    /* ══════════════════════════════════════════════════════════════
     * Hooks
     * ══════════════════════════════════════════════════════════════ */

    /** I18n key of the "upload / change photo" button. */
    abstract String photoButtonKey();

    /** I18n key of the drop label of the primary document upload. */
    abstract String singleFileDropKey();

    /** The DTO that receives the form values on save. */
    abstract StaffDto target();

    /** Persists the DTO; returns the stored staff id, or null after appending an error. */
    abstract Long persist(StaffDto dto);

    /** Remaining leave days stored when the field is left empty. */
    abstract int emptyLeaveDays();

    /** Lets the subclass add download support to the primary document upload. */
    OneFilesManager customizeSingleFile(OneFilesManager manager) {
        return manager;
    }

    /** Lets the subclass add download, delete and change handlers to the attachments upload. */
    AdditionalFilesManager<StaffLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<StaffLinkedFileDto> manager) {
        return manager;
    }

    /** Called once the staff has been stored and its attachments uploaded. */
    void afterSaved(StaffDto saved) {
    }

    /**
     * Hook for subclasses that want to <em>download</em> the profile image
     * rather than rely on the DTO's static {@code imagePath}. Default returns
     * {@code null}.
     *
     * <p>Called from {@link #fillFrom(StaffDto)} on the UI thread, so
     * implementations may perform blocking I/O (e.g. a Feign call). Returning
     * {@code null} (or an empty array) makes {@link #fillFrom} fall back to
     * {@link StaffDto#getImagePath()}.
     *
     * @param id the staff id (never {@code null} when this method is invoked)
     * @return raw image bytes, or {@code null}/empty to fall back to the
     *         static path
     */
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

        mainSubjectField = new TextField(I18n.t("staff.field.mainSubject"));
        mainSubjectField.setPlaceholder(I18n.t("staff.field.mainSubject.placeholder"));

        secondarySubjectsPicker = StaffTeachingPickers.subjectPicker(subjectService);
        teachingLevelsPicker = StaffTeachingPickers.levelPicker(levelService);

        languagesCombo = new MultiSelectComboBox<>(I18n.t("staff.field.languages"));
        languagesCombo.setItems(IEnumLanguage.Types.values());
        languagesCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));

        certificationsField = new TextField(I18n.t("staff.field.certifications"));
        certificationsField.setPlaceholder(I18n.t("staff.field.certifications.placeholder"));
        skillsField = new TextField(I18n.t("staff.field.skills"));
        skillsField.setPlaceholder(I18n.t("staff.field.skills.placeholder"));
        qualificationsField = PilotDialogLayout.tall(new TextArea(I18n.t("staff.field.qualifications")));
        trainingsField = new TextField(I18n.t("staff.field.trainings"));
        trainingsField.setPlaceholder(I18n.t("staff.field.trainings.placeholder"));
        notesField = PilotDialogLayout.tall(new TextArea(I18n.t("staff.field.notes")));

        form.add(mainSubjectField, secondarySubjectsPicker);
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

    /** Fills every field from the DTO (update flow). */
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
        serviceField.setValue(nvl(dto.getService()));
        siteField.setValue(nvl(dto.getSite()));
        departmentField.setValue(nvl(dto.getDepartment()));
        managerIdField.setValue(dto.getManagerId() == null ? null : dto.getManagerId().doubleValue());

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

        mainSubjectField.setValue(nvl(dto.getMainSubject()));
        StaffTeachingPickers.selectSubjects(secondarySubjectsPicker, dto.getSecondarySubjects());
        StaffTeachingPickers.selectLevels(teachingLevelsPicker, dto.getTeachingLevels());
        languagesCombo.setValue(dto.getLanguages() == null
                ? new HashSet<>() : new HashSet<>(dto.getLanguages()));
        certificationsField.setValue(join(dto.getCertifications()));
        skillsField.setValue(join(dto.getSkills()));
        qualificationsField.setValue(nvl(dto.getQualifications()));
        trainingsField.setValue(join(dto.getTrainings()));
        notesField.setValue(nvl(dto.getNotes()));

        applyExistingPhoto(dto);
    }

    /** Copies every field into the DTO. {@code id} and {@code code} are left untouched. */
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
        dto.setService(serviceField.getValue());
        dto.setSite(siteField.getValue());
        dto.setDepartment(departmentField.getValue());
        dto.setManagerId(managerIdField.getValue() != null ? managerIdField.getValue().longValue() : null);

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

        dto.setMainSubject(mainSubjectField.getValue());
        dto.setSecondarySubjects(StaffTeachingPickers.toSubjectDtos(secondarySubjectsPicker.getSelectedItems()));
        dto.setTeachingLevels(StaffTeachingPickers.toLevelDtos(teachingLevelsPicker.getSelectedItems()));
        dto.setLanguages(languagesCombo.getValue() == null
                ? List.of() : List.copyOf(languagesCombo.getValue()));
        dto.setCertifications(csv(certificationsField.getValue()));
        dto.setSkills(csv(skillsField.getValue()));
        dto.setQualifications(qualificationsField.getValue());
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
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected final boolean onOk() {
        if (!isValid()) {
            return false;
        }

        if (loadingHandler != null) loadingHandler.accept(true);
        try {
            StaffDto dto = target();
            applyTo(dto);

            Long staffId = persist(dto);
            if (staffId == null) {
                return false;
            }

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

    /** Uploads photo, primary document and attachments; returns the number of failures. */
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

    /* ══════════════════════════════════════════════════════════════
     * Photo resolution
     * ══════════════════════════════════════════════════════════════ */

    /**
     * Shows the existing profile photo by preferring freshly-downloaded bytes
     * (via {@link #downloadProfileImage(Long)}) and falling back to the DTO's
     * static {@link StaffDto#getImagePath()} when the download yields nothing.
     */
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

    private static String toImageDataUri(byte[] bytes) {
        return "data:" + detectImageMime(bytes) + ";base64,"
                + Base64.getEncoder().encodeToString(bytes);
    }

    /** Best-effort sniff of the image MIME type; defaults to JPEG. */
    private static String detectImageMime(byte[] b) {
        if (b.length >= 4) {
            if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') return "image/png";
            if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) return "image/jpeg";
            if (b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') return "image/gif";
        }
        return "image/jpeg";
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static String join(List<String> values) {
        return values == null ? "" : String.join(", ", values);
    }

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .collect(Collectors.toList());
    }
}