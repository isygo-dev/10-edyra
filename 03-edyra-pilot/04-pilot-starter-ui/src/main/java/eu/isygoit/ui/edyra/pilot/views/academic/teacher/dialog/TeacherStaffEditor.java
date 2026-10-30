package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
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
import eu.isygoit.api.*;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.DatePeriodBinder;
import eu.isygoit.ui.common.component.MaskedDatePicker;
import eu.isygoit.ui.common.component.PhoneField;
import eu.isygoit.ui.common.dialog.ProfilePhotoSection;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.common.validation.CommonValidators;
import eu.isygoit.ui.edyra.pilot.views.common.AnnexPickers;
import eu.isygoit.ui.edyra.pilot.views.common.PilotDialogLayout;
import eu.isygoit.ui.edyra.pilot.views.common.PilotUploads;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Staff part of the teacher create/update dialogs.
 *
 * <p>Aligned with the staff form:
 * <ul>
 *   <li><b>Department</b> and <b>Service</b> are single-select combo boxes backed
 *       by {@link DepartmentServiceApi}/{@link ServiceServiceApi}; the service
 *       picker is filtered on the currently selected department (cascade).</li>
 *   <li><b>Manager</b> is picked from the existing staff list
 *       ({@link StaffFacadeServiceApi#findAllList()}); the current staff is
 *       excluded.</li>
 *   <li><b>Certifications</b>, <b>skills</b>, <b>qualifications</b> and
 *       <b>trainings</b> are free-value chips
 *       ({@link MultiSelectComboBox} with custom values allowed), matching the
 *       {@code List<String>} shape they have on {@link StaffDto}.
 *       <b>Languages</b> stays enum chips over {@link IEnumLanguage.Types}.</li>
 *   <li><b>Main subject</b> is a single-select picker; <b>secondary subjects</b>
 *       and <b>teaching levels</b> are multi-select pickers.</li>
 *   <li><b>Staff category</b>, <b>job title</b> and <b>grade</b> are annex-backed
 *       pickers ({@link AnnexPickers}) fed respectively from
 *       {@code STAFFCAT}, {@code STAFFJOB} and {@code STAFFGRADE}. A brand-new
 *       value entered by the user is persisted to the annex with the current
 *       UI language.</li>
 * </ul>
 *
 * <p><b>Per-level subject data.</b> Following the Subject redesign,
 * {@link SubjectMinDto} carries only catalogue fields — {@code weeklyHours}
 * and {@code coefficient} live on {@link SubjectForLevelDto} and are managed
 * in the Subject editor, never here. The {@code mainSubjectRef} /
 * {@code secondarySubjects} written by this form are display-only references
 * with those two fields null.
 *
 * <p>Lookup APIs are resolved through {@link SpringContextUtil} — the dialog
 * constructors keep their existing signatures.
 */
@Slf4j
final class TeacherStaffEditor {

    private final boolean enforceTeacherRole;
    private final StaffDto source;
    private final StaffFacadeServiceApi staffService;

    private final DepartmentServiceApi departmentLookupApi = SpringContextUtil.getBean(DepartmentServiceApi.class);
    private final ServiceServiceApi serviceLookupApi = SpringContextUtil.getBean(ServiceServiceApi.class);
    private final SubjectServiceApi subjectServiceApi = SpringContextUtil.getBean(SubjectServiceApi.class);
    private final SchoolLevelServiceApi levelServiceApi = SpringContextUtil.getBean(SchoolLevelServiceApi.class);
    private final AnnexServiceApi annexService = SpringContextUtil.getBean(AnnexServiceApi.class);

    private final TextField code = new TextField(I18n.t("staff.field.code"));
    private final TextField title = new TextField(I18n.t("staff.field.title"));
    private final TextField firstName = new TextField(I18n.t("staff.field.firstName"));
    private final TextField lastName = new TextField(I18n.t("staff.field.lastName"));
    private final ComboBox<IEnumGender.Types> gender = new ComboBox<>(I18n.t("staff.field.gender"));
    private final DatePicker birthDate = new DatePicker(I18n.t("staff.field.birthDate"));
    private final TextField nationalId = new TextField(I18n.t("staff.field.nationalId"));
    private final EmailField email = new EmailField(I18n.t("staff.field.email"));
    private final PhoneField phone = new PhoneField(I18n.t("staff.field.phone"));
    private final TextField address = new TextField(I18n.t("staff.field.address"));
    private final TextField city = new TextField(I18n.t("staff.field.city"));
    private final TextField postalCode = new TextField(I18n.t("staff.field.postalCode"));
    private final TextField country = new TextField(I18n.t("staff.field.country"));
    private final TextField emergencyContactName = new TextField(I18n.t("staff.field.emergencyContactName"));
    private final PhoneField emergencyContactPhone = new PhoneField(I18n.t("staff.field.emergencyContactPhone"));
    private final ComboBox<IEnumStaffRole.Types> role = new ComboBox<>(I18n.t("staff.field.role"));
    private final ComboBox<IEnumStaffStatus.Types> status = new ComboBox<>(I18n.t("staff.field.status"));

    /* Annex-backed pickers — custom values are persisted to the annex table. */
    private final ComboBox<String> staffCategory = AnnexPickers.picker(
            "staff.field.staffCategory", "STAFFCAT", annexService, AnnexPickers.currentLanguage());
    private final ComboBox<String> jobTitle = AnnexPickers.picker(
            "staff.field.jobTitle", "STAFFJOB", annexService, AnnexPickers.currentLanguage());
    private final ComboBox<String> grade = AnnexPickers.picker(
            "staff.field.grade", "STAFFGRADE", annexService, AnnexPickers.currentLanguage());

    private final TextField site = new TextField(I18n.t("staff.field.site"));
    private final ComboBox<DepartmentMinDto> department = new ComboBox<>(I18n.t("staff.field.department"));
    private final ComboBox<ServiceMinDto> service = new ComboBox<>(I18n.t("staff.field.service"));
    private final ComboBox<StaffMinDto> manager = new ComboBox<>(I18n.t("staff.field.manager"));
    private final DatePicker hireDate = new DatePicker(I18n.t("staff.field.hireDate"));
    private final DatePicker contractStartDate = new DatePicker(I18n.t("staff.field.contractStartDate"));
    private final DatePicker contractEndDate = new DatePicker(I18n.t("staff.field.contractEndDate"));
    private final DatePicker probationEndDate = new DatePicker(I18n.t("staff.field.probationEndDate"));
    private final ComboBox<IEnumContractType.Types> contractType = new ComboBox<>(I18n.t("staff.field.contractType"));
    private final ComboBox<IEnumWorkload.Types> workload = new ComboBox<>(I18n.t("staff.field.workload"));
    private final NumberField weeklyHours = new NumberField(I18n.t("staff.field.weeklyHours"));
    private final NumberField fte = new NumberField(I18n.t("staff.field.fte"));
    private final TextField workSchedule = new TextField(I18n.t("staff.field.workSchedule"));
    private final NumberField remainingLeave = new NumberField(I18n.t("staff.field.remainingLeave"));
    private final ComboBox<SubjectMinDto> mainSubject = new ComboBox<>(I18n.t("staff.field.mainSubject"));
    private final MultiSelectComboBox<SubjectMinDto> secondarySubjects =
            new MultiSelectComboBox<>(I18n.t("staff.field.secondarySubjects"));
    private final MultiSelectComboBox<SchoolLevelMinDto> teachingLevels =
            new MultiSelectComboBox<>(I18n.t("staff.field.teachingLevels"));
    private final MultiSelectComboBox<IEnumLanguage.Types> languages =
            new MultiSelectComboBox<>(I18n.t("staff.field.languages"));
    /* Free-value chips */
    private final MultiSelectComboBox<String> certifications =
            new MultiSelectComboBox<>(I18n.t("staff.field.certifications"));
    private final MultiSelectComboBox<String> skills =
            new MultiSelectComboBox<>(I18n.t("staff.field.skills"));
    private final MultiSelectComboBox<String> qualifications =
            new MultiSelectComboBox<>(I18n.t("staff.field.qualifications"));
    private final MultiSelectComboBox<String> trainings =
            new MultiSelectComboBox<>(I18n.t("staff.field.trainings"));
    private final TextArea notes = PilotDialogLayout.tall(new TextArea(I18n.t("staff.field.notes")));
    private final ProfilePhotoSection photoSection;
    private List<ServiceMinDto> allServices = List.of();
    private OneFilesManager primaryFile;
    private AdditionalFilesManager<StaffLinkedFileDto> additionalFiles;

    TeacherStaffEditor(StaffDto staff,
                       boolean enforceTeacherRole,
                       StaffFacadeServiceApi staffService) {
        this.enforceTeacherRole = enforceTeacherRole;
        this.source = staff;
        this.staffService = staffService;
        this.photoSection = new ProfilePhotoSection(
                I18n.t("teacher.field.profile.image"),
                I18n.t("teacher.field.profile.image.help"),
                I18n.t(sourceId() == null ? "teacher.field.upload.image" : "teacher.field.change.image"),
                I18n.t("teacher.field.image.remove"));
        configure();
        populate(staff);
        applyExistingPhoto(staff);
    }

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private static Tab addTab(TabSheet tabs, String labelKey, Component content) {
        Tab tab = new Tab(I18n.t(labelKey));
        tabs.add(tab, content);
        return tab;
    }

    private static void requireSuccess(ResponseEntity<?> response, String errorKey) {
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            String status = response == null ? "No response" : "HTTP " + response.getStatusCode();
            throw new IllegalStateException(I18n.t(errorKey, status));
        }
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

    private static String label(String code, String name) {
        if (name != null && !name.isBlank()) return name;
        return code == null ? "" : code;
    }

    private static <T> void selectByCode(ComboBox<T> combo, String code, Function<T, String> codeFn) {
        if (code == null || code.isBlank()) {
            combo.clear();
            return;
        }
        combo.getListDataView().getItems()
                .filter(i -> code.equals(codeFn.apply(i)))
                .findFirst()
                .ifPresentOrElse(combo::setValue, combo::clear);
    }

    /**
     * Widens a picker item to a {@link SubjectDto}.
     *
     * <p>{@code weeklyHours} and {@code coefficient} are <b>not</b> copied —
     * they were removed from {@link SubjectMinDto} when the per-level plan
     * moved to {@link SubjectForLevelDto}. They are only meaningful for a
     * (subject, level) pair, never for a standalone catalogue reference.
     */
    private static SubjectDto toSubjectDto(SubjectMinDto s) {
        if (s == null) return null;
        if (s instanceof SubjectDto dto) return dto;
        return SubjectDto.builder()
                .id(s.getId()).code(s.getCode()).name(s.getName())
                .category(s.getCategory()).status(s.getStatus())
                .build();
    }

    private static SchoolLevelDto toLevelDto(SchoolLevelMinDto l) {
        if (l == null) return null;
        if (l instanceof SchoolLevelDto dto) return dto;
        return SchoolLevelDto.builder()
                .id(l.getId()).code(l.getCode()).name(l.getName())
                .cycle(l.getCycle()).orderIndex(l.getOrderIndex()).status(l.getStatus())
                .build();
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

    /* ══════════════════════════════════════════════════════════════
     * Public surface used by the owning dialog
     * ══════════════════════════════════════════════════════════════ */

    ProfilePhotoSection photoSection() {
        return photoSection;
    }

    List<Tab> addTabsTo(TabSheet tabs) {
        List<Tab> added = new ArrayList<>();
        added.add(addTab(tabs, "teacher.tab.identity", identityTab()));
        added.add(addTab(tabs, "teacher.tab.contact", contactTab()));
        added.add(addTab(tabs, "teacher.tab.professional", professionalTab()));
        added.add(addTab(tabs, "teacher.tab.contract", contractTab()));
        added.add(addTab(tabs, "teacher.tab.teaching", teachingTab()));
        added.add(addTab(tabs, "teacher.tab.files", filesTab()));
        return added;
    }

    boolean isValid() {
        if (firstName.getValue().isBlank()
                || lastName.getValue().isBlank()
                || email.getValue().isBlank()
                || status.getValue() == null
                || contractType.getValue() == null) {
            return false;
        }
        ValueContext ctx = new ValueContext();
        if (CommonValidators.email("Invalid email address").apply(email.getValue(), ctx).isError()) {
            return false;
        }
        if (CommonValidators.phone("Invalid phone number").apply(phone.getValue(), ctx).isError()
                || CommonValidators.phone("Invalid phone number")
                .apply(emergencyContactPhone.getValue(), ctx).isError()) {
            return false;
        }
        if (CommonValidators.<LocalDate>notBefore(contractStartDate::getValue,
                        "Contract end date must not be before contract start date")
                .apply(contractEndDate.getValue(), ctx).isError()) {
            return false;
        }
        if (CommonValidators.<LocalDate>notBefore(hireDate::getValue,
                        "Probation end date must not be before hire date")
                .apply(probationEndDate.getValue(), ctx).isError()) {
            return false;
        }
        return true;
    }

    /* ══════════════════════════════════════════════════════════════
     * DTO ←→ form
     * ══════════════════════════════════════════════════════════════ */

    StaffDto applyTo(StaffDto staff) {
        if (!code.getValue().isBlank()) {
            staff.setCode(code.getValue().trim());
        }
        staff.setTitle(title.getValue());
        staff.setFirstName(firstName.getValue().trim());
        staff.setLastName(lastName.getValue().trim());
        staff.setGender(gender.getValue());
        staff.setBirthDate(birthDate.getValue());
        staff.setNationalId(nationalId.getValue());
        staff.setEmail(email.getValue().trim());
        staff.setPhone(phone.getValue());
        staff.setAddress(address.getValue());
        staff.setCity(city.getValue());
        staff.setPostalCode(postalCode.getValue());
        staff.setCountry(country.getValue());
        staff.setEmergencyContactName(emergencyContactName.getValue());
        staff.setEmergencyContactPhone(emergencyContactPhone.getValue());
        staff.setRole(enforceTeacherRole ? IEnumStaffRole.Types.TEACHER : role.getValue());
        staff.setStatus(status.getValue());
        staff.setStaffCategory(staffCategory.getValue());
        staff.setJobTitle(jobTitle.getValue());
        staff.setGrade(grade.getValue());
        staff.setSite(site.getValue());

        DepartmentMinDto dept = department.getValue();
        staff.setDepartment(dept == null ? null : dept.getCode());
        ServiceMinDto svc = service.getValue();
        staff.setService(svc == null ? null : svc.getCode());
        StaffMinDto mgr = manager.getValue();
        staff.setManagerId(mgr == null ? null : mgr.getId());

        staff.setHireDate(hireDate.getValue());
        staff.setContractStartDate(contractStartDate.getValue());
        staff.setContractEndDate(contractEndDate.getValue());
        staff.setProbationEndDate(probationEndDate.getValue());
        staff.setContractType(contractType.getValue());
        staff.setWorkload(workload.getValue());
        staff.setWeeklyHours(weeklyHours.getValue());
        staff.setFte(fte.getValue());
        staff.setWorkSchedule(workSchedule.getValue());
        staff.setRemainingLeaveDays(remainingLeave.getValue() == null ? null : remainingLeave.getValue().intValue());

        SubjectMinDto main = mainSubject.getValue();
        staff.setMainSubject(main == null ? null : main.getCode());
        staff.setMainSubjectRef(main == null ? null : toSubjectDto(main));
        staff.setSecondarySubjects(secondarySubjects.getValue() == null || secondarySubjects.getValue().isEmpty()
                ? List.of()
                : secondarySubjects.getValue().stream()
                .map(TeacherStaffEditor::toSubjectDto)
                .filter(Objects::nonNull)
                .collect(Collectors.toList()));
        staff.setTeachingLevels(teachingLevels.getValue() == null || teachingLevels.getValue().isEmpty()
                ? List.of()
                : teachingLevels.getValue().stream()
                .map(TeacherStaffEditor::toLevelDto)
                .filter(Objects::nonNull)
                .collect(Collectors.toList()));
        staff.setLanguages(languages.getValue() == null ? List.of() : List.copyOf(languages.getValue()));

        // Free-value chips → List<String> on the DTO
        staff.setCertifications(chipsToList(certifications));
        staff.setSkills(chipsToList(skills));
        staff.setQualifications(chipsToList(qualifications));
        staff.setTrainings(chipsToList(trainings));

        staff.setNotes(notes.getValue());
        return staff;
    }

    void savePendingFiles(Long staffId) {
        if (staffId == null) throw new IllegalArgumentException("Staff id is required to save staff files");
        if (photoSection.getSelectedFile() != null) {
            ResponseEntity<StaffDto> response = staffService.uploadImage(staffId, photoSection.getSelectedFile());
            requireSuccess(response, "staff.image.upload.error");
        }
        if (primaryFile.isMarkedForDeletion() && primaryFile.getPendingFile() == null) {
            ResponseEntity<Boolean> response = staffService.deleteFile(staffId);
            requireSuccess(response, "staff.file.delete.error");
            if (Boolean.FALSE.equals(response.getBody())) {
                throw new IllegalStateException(I18n.t("staff.file.delete.error", "Delete was rejected"));
            }
        }
        if (primaryFile.getPendingFile() != null) {
            ResponseEntity<StaffDto> response =
                    staffService.uploadFile(staffId, primaryFile.getPendingFile().toMultipartFile());
            requireSuccess(response, "staff.file.upload.error");
        }
        for (var pending : additionalFiles.getPendingFiles()) {
            ResponseEntity<List<StaffLinkedFileDto>> response =
                    staffService.uploadAdditionalFile(staffId, pending.toMultipartFile());
            requireSuccess(response, "staff.upload.error");
        }
        additionalFiles.clearPendingFiles();
    }

    /* ══════════════════════════════════════════════════════════════
     * Configure
     * ══════════════════════════════════════════════════════════════ */

    private void configure() {
        code.setReadOnly(true);
        firstName.setRequired(true);
        lastName.setRequired(true);
        email.setRequired(true);
        status.setRequired(true);
        contractType.setRequired(true);
        MaskedDatePicker.applyMask(birthDate);
        birthDate.setMax(LocalDate.now());
        MaskedDatePicker.applyMask(hireDate);
        MaskedDatePicker.applyMask(contractStartDate);
        MaskedDatePicker.applyMask(contractEndDate);
        MaskedDatePicker.applyMask(probationEndDate);
        DatePeriodBinder.bind(contractStartDate, contractEndDate);
        DatePeriodBinder.bind(hireDate, probationEndDate);
        title.setPlaceholder(I18n.t("staff.field.title.placeholder"));
        phone.setPlaceholder(I18n.t("staff.field.phone.placeholder"));
        gender.setItems(IEnumGender.Types.values());
        gender.setItemLabelGenerator(value -> I18n.t("staff.gender." + value.name()));

        role.setItems(IEnumStaffRole.Types.values());
        role.setItemLabelGenerator(value -> I18n.t("staff.role." + value.name()));
        role.setValue(IEnumStaffRole.Types.TEACHER);
        role.setReadOnly(true);

        status.setItems(IEnumStaffStatus.Types.values());
        status.setItemLabelGenerator(value -> I18n.t("staff.status." + value.name()));
        status.setValue(IEnumStaffStatus.Types.ACTIVE);

        contractType.setItems(IEnumContractType.Types.values());
        contractType.setItemLabelGenerator(value -> I18n.t("staff.contract." + value.name()));
        contractType.setValue(IEnumContractType.Types.PERMANENT);
        workload.setItems(IEnumWorkload.Types.values());
        workload.setItemLabelGenerator(value -> I18n.t("staff.workload." + value.name()));
        workload.setValue(IEnumWorkload.Types.FULL_TIME);
        weeklyHours.setMin(0);
        weeklyHours.setStep(0.5);
        fte.setMin(0);
        fte.setMax(1);
        fte.setStep(0.05);
        remainingLeave.setMin(0);
        remainingLeave.setStep(1);
        workSchedule.setPlaceholder(I18n.t("staff.field.workSchedule.placeholder"));

        // Department / Service cascade
        department.setItems(loadDepartments());
        department.setItemLabelGenerator(d -> label(d.getCode(), d.getName()));
        department.setClearButtonVisible(true);
        department.addValueChangeListener(e -> filterServicesByDepartment(e.getValue()));

        allServices = loadServices();
        service.setItems(allServices);
        service.setItemLabelGenerator(s -> label(s.getCode(), s.getName()));
        service.setClearButtonVisible(true);

        // Manager
        manager.setItems(loadStaffForManager());
        manager.setItemLabelGenerator(this::managerLabel);
        manager.setClearButtonVisible(true);

        // Teaching pickers
        List<SubjectMinDto> subjects = loadSubjects();
        mainSubject.setItems(subjects);
        mainSubject.setItemLabelGenerator(s -> label(s.getCode(), s.getName()));
        mainSubject.setClearButtonVisible(true);

        secondarySubjects.setItems(subjects);
        secondarySubjects.setItemLabelGenerator(s -> label(s.getCode(), s.getName()));
        secondarySubjects.setClearButtonVisible(true);

        teachingLevels.setItems(loadLevels());
        teachingLevels.setItemLabelGenerator(l -> label(l.getCode(), l.getName()));
        teachingLevels.setClearButtonVisible(true);

        // Languages — enum chips
        languages.setItems(IEnumLanguage.Types.values());
        languages.setItemLabelGenerator(value -> I18n.t("language." + value.name()));

        // Free-value chips
        certifications.setPlaceholder(I18n.t("staff.field.certifications.placeholder"));
        configureChips(certifications);

        skills.setPlaceholder(I18n.t("staff.field.skills.placeholder"));
        configureChips(skills);

        configureChips(qualifications);

        trainings.setPlaceholder(I18n.t("staff.field.trainings.placeholder"));
        configureChips(trainings);
    }

    /* ══════════════════════════════════════════════════════════════
     * Lookup loading
     * ══════════════════════════════════════════════════════════════ */

    private List<DepartmentMinDto> loadDepartments() {
        if (departmentLookupApi == null) return List.of();
        try {
            List<DepartmentMinDto> items = departmentLookupApi.findAllList().getBody();
            return items == null ? List.of() : items;
        } catch (Exception e) {
            log.warn("Failed to load departments for staff editor", e);
            return List.of();
        }
    }

    private List<ServiceMinDto> loadServices() {
        if (serviceLookupApi == null) return List.of();
        try {
            List<ServiceMinDto> items = serviceLookupApi.findAllList().getBody();
            return items == null ? List.of() : items;
        } catch (Exception e) {
            log.warn("Failed to load services for staff editor", e);
            return List.of();
        }
    }

    private List<SubjectMinDto> loadSubjects() {
        if (subjectServiceApi == null) return List.of();
        try {
            List<SubjectMinDto> items = subjectServiceApi.findAllList().getBody();
            return items == null ? List.of() : items;
        } catch (Exception e) {
            log.warn("Failed to load subjects for staff editor", e);
            return List.of();
        }
    }

    private List<SchoolLevelMinDto> loadLevels() {
        if (levelServiceApi == null) return List.of();
        try {
            List<SchoolLevelMinDto> items = levelServiceApi.findAllList().getBody();
            return items == null ? List.of() : items;
        } catch (Exception e) {
            log.warn("Failed to load school levels for staff editor", e);
            return List.of();
        }
    }

    private List<StaffMinDto> loadStaffForManager() {
        if (staffService == null) return List.of();
        List<StaffMinDto> list = new ArrayList<>();
        try {
            List<StaffMinDto> items = staffService.findAllList().getBody();
            if (items != null) list.addAll(items);
        } catch (Exception e) {
            log.warn("Failed to load staff for manager picker", e);
        }
        Long selfId = sourceId();
        if (selfId != null) list.removeIf(s -> selfId.equals(s.getId()));
        return list;
    }

    private void filterServicesByDepartment(DepartmentMinDto dept) {
        String deptCode = dept == null ? null : dept.getCode();
        List<ServiceMinDto> filtered = (deptCode == null || deptCode.isBlank())
                ? allServices
                : allServices.stream()
                .filter(s -> deptCode.equals(s.getDepartmentCode()))
                .toList();
        service.setItems(filtered);
        ServiceMinDto current = service.getValue();
        if (current != null && deptCode != null && !deptCode.isBlank()
                && !deptCode.equals(current.getDepartmentCode())) {
            service.clear();
        }
    }

    /**
     * Label for the manager picker: {@code name (code)} when both exist,
     * falling back through {@code name} → {@code code} → {@code #id}.
     */
    private String managerLabel(StaffMinDto s) {
        if (s == null) return "";
        String name = ((s.getFirstName() == null ? "" : s.getFirstName()) + " "
                + (s.getLastName() == null ? "" : s.getLastName())).trim();
        String code = s.getCode() == null || s.getCode().isBlank() ? null : s.getCode();
        if (!name.isEmpty()) {
            return code == null ? name : name + " (" + code + ")";
        }
        if (code != null) return code;
        return s.getId() == null ? "" : "#" + s.getId();
    }

    /* ══════════════════════════════════════════════════════════════
     * Tabs
     * ══════════════════════════════════════════════════════════════ */

    private Component identityTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("teacher.tab.identity"), VaadinIcon.USER_CARD);
        FormLayout form = PilotDialogLayout.responsiveForm();
        form.add(code, title);
        form.add(gender, firstName);
        form.add(lastName, birthDate);
        form.add(nationalId, 2);
        section.add(form);
        return section;
    }

    private Component contactTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("teacher.tab.contact"), VaadinIcon.PHONE);
        FormLayout form = PilotDialogLayout.responsiveForm();
        form.add(email, phone);
        form.add(address, 2);
        form.add(city, postalCode);
        form.add(country, 2);
        form.add(emergencyContactName, emergencyContactPhone);
        section.add(form);
        return section;
    }

    private Component professionalTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("teacher.tab.professional"), VaadinIcon.BRIEFCASE);
        FormLayout form = PilotDialogLayout.responsiveForm();
        form.add(role, status);
        form.add(staffCategory, jobTitle);
        form.add(grade, site);
        form.add(department, service);
        form.add(manager, 2);
        section.add(form);
        return section;
    }

    private Component contractTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("teacher.tab.contract"), VaadinIcon.FILE_TEXT);
        FormLayout form = PilotDialogLayout.responsiveForm();
        form.add(hireDate, probationEndDate);
        form.add(contractStartDate, contractEndDate);
        form.add(contractType, workload);
        form.add(weeklyHours, fte);
        form.add(workSchedule, remainingLeave);
        section.add(form);
        return section;
    }

    private Component teachingTab() {
        VerticalLayout section = PilotDialogLayout.section(I18n.t("teacher.tab.teaching"), VaadinIcon.ACADEMY_CAP);
        FormLayout form = PilotDialogLayout.responsiveForm();
        form.add(mainSubject, secondarySubjects);
        form.add(teachingLevels, languages);
        form.add(certifications, skills);
        form.add(trainings, 2);
        form.add(qualifications, 2);
        form.add(notes, 2);
        section.add(form);
        return section;
    }

    private Component filesTab() {
        VerticalLayout tab = PilotDialogLayout.stack();

        VerticalLayout primary = PilotDialogLayout.section(
                I18n.t("staff.field.primary.document"), VaadinIcon.FILE_TEXT_O);
        primaryFile = OneFilesManager.create()
                .dropLabel(I18n.t(sourceId() == null ? "staff.upload.drop.single" : "staff.upload.drop.single.replace"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES)
                .downloader((fileId, version) -> sourceId() == null
                        ? ResponseEntity.<Resource>notFound().build()
                        : staffService.downloadFile(sourceId(), null))
                .build();
        if (source != null && source.getOriginalFileName() != null && !source.getOriginalFileName().isBlank()) {
            primaryFile.setFile(source.getOriginalFileName(), source.getType(), source.getId());
        }
        primary.add(PilotDialogLayout.help(I18n.t("staff.field.primary.document.help")), primaryFile);

        VerticalLayout multi = PilotDialogLayout.section(
                I18n.t("staff.field.additional.files"), VaadinIcon.FILE);
        additionalFiles = AdditionalFilesManager.<StaffLinkedFileDto>empty()
                .dropLabel(I18n.t("staff.upload.drop.multi"))
                .staging(true)
                .maxFileSize(PilotUploads.MAX_FILE_BYTES)
                .acceptedMimeTypes(PilotUploads.DOCUMENT_MIME_TYPES)
                .downloader((fileId, version) -> sourceId() == null
                        ? ResponseEntity.<Resource>notFound().build()
                        : staffService.download(sourceId(), fileId, version))
                .deleter(fileId -> {
                    if (sourceId() == null) return false;
                    ResponseEntity<Boolean> response = staffService.deleteAdditionalFile(sourceId(), fileId);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .build();
        if (source != null) {
            additionalFiles.setFiles(source.getAdditionalFiles() == null
                    ? new ArrayList<>() : new ArrayList<>(source.getAdditionalFiles()));
        }
        multi.add(PilotDialogLayout.help(I18n.t("staff.field.additional.files.help")), additionalFiles);

        tab.add(primary, multi);
        return tab;
    }

    /* ══════════════════════════════════════════════════════════════
     * Photo
     * ══════════════════════════════════════════════════════════════ */

    private Long sourceId() {
        return source == null ? null : source.getId();
    }

    private void applyExistingPhoto(StaffDto staff) {
        String avatar = resolveAvatar(staff);
        if (avatar != null && !avatar.isBlank()) {
            photoSection.showExisting(avatar);
        }
    }

    private String resolveAvatar(StaffDto staff) {
        if (staff == null) return null;
        if (staff.getId() != null && staffService != null) {
            try {
                ResponseEntity<Resource> response = staffService.downloadImage(staff.getId());
                if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    byte[] bytes = response.getBody().getContentAsByteArray();
                    if (bytes != null && bytes.length > 0) {
                        return "data:" + detectImageMime(bytes) + ";base64,"
                                + Base64.getEncoder().encodeToString(bytes);
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to download avatar for staff {}", staff.getId(), e);
            }
        }
        return staff.getImagePath();
    }

    /* ══════════════════════════════════════════════════════════════
     * Populate
     * ══════════════════════════════════════════════════════════════ */

    private void populate(StaffDto staff) {
        if (staff == null) return;
        code.setValue(nvl(staff.getCode()));
        title.setValue(nvl(staff.getTitle()));
        firstName.setValue(nvl(staff.getFirstName()));
        lastName.setValue(nvl(staff.getLastName()));
        gender.setValue(staff.getGender());
        birthDate.setValue(staff.getBirthDate());
        nationalId.setValue(nvl(staff.getNationalId()));
        email.setValue(nvl(staff.getEmail()));
        phone.setValue(nvl(staff.getPhone()));
        address.setValue(nvl(staff.getAddress()));
        city.setValue(nvl(staff.getCity()));
        postalCode.setValue(nvl(staff.getPostalCode()));
        country.setValue(nvl(staff.getCountry()));
        emergencyContactName.setValue(nvl(staff.getEmergencyContactName()));
        emergencyContactPhone.setValue(nvl(staff.getEmergencyContactPhone()));
        role.setValue(staff.getRole() == null ? IEnumStaffRole.Types.TEACHER : staff.getRole());
        status.setValue(staff.getStatus() == null ? IEnumStaffStatus.Types.ACTIVE : staff.getStatus());

        AnnexPickers.select(staffCategory, staff.getStaffCategory());
        AnnexPickers.select(jobTitle, staff.getJobTitle());
        AnnexPickers.select(grade, staff.getGrade());

        site.setValue(nvl(staff.getSite()));

        selectDepartment(staff.getDepartment());
        selectService(staff.getService());
        selectManager(staff.getManagerId());

        hireDate.setValue(staff.getHireDate());
        contractStartDate.setValue(staff.getContractStartDate());
        contractEndDate.setValue(staff.getContractEndDate());
        probationEndDate.setValue(staff.getProbationEndDate());
        contractType.setValue(staff.getContractType() == null
                ? IEnumContractType.Types.PERMANENT : staff.getContractType());
        workload.setValue(staff.getWorkload() == null ? IEnumWorkload.Types.FULL_TIME : staff.getWorkload());
        weeklyHours.setValue(staff.getWeeklyHours());
        fte.setValue(staff.getFte());
        workSchedule.setValue(nvl(staff.getWorkSchedule()));
        remainingLeave.setValue(staff.getRemainingLeaveDays() == null
                ? null : staff.getRemainingLeaveDays().doubleValue());

        selectMainSubject(staff);
        selectSecondarySubjects(staff.getSecondarySubjects());
        selectTeachingLevels(staff.getTeachingLevels());
        languages.setValue(staff.getLanguages() == null
                ? new HashSet<>() : new HashSet<>(staff.getLanguages()));

        // Free-value chips
        populateChips(certifications, staff.getCertifications());
        populateChips(skills, staff.getSkills());
        populateChips(qualifications, staff.getQualifications());
        populateChips(trainings, staff.getTrainings());

        notes.setValue(nvl(staff.getNotes()));
    }

    private void selectDepartment(String code) {
        if (code == null || code.isBlank()) {
            department.clear();
            return;
        }
        DepartmentMinDto match = department.getListDataView().getItems()
                .filter(d -> code.equals(d.getCode())).findFirst().orElse(null);
        if (match == null) {
            DepartmentMinDto stub = DepartmentMinDto.builder().code(code).name(code).build();
            List<DepartmentMinDto> items = new ArrayList<>(department.getListDataView().getItems().toList());
            items.add(stub);
            department.setItems(items);
            match = stub;
        }
        department.setValue(match);
    }

    private void selectService(String code) {
        if (code == null || code.isBlank()) {
            service.clear();
            return;
        }
        ServiceMinDto match = service.getListDataView().getItems()
                .filter(s -> code.equals(s.getCode())).findFirst()
                .orElseGet(() -> allServices.stream()
                        .filter(s -> code.equals(s.getCode())).findFirst().orElse(null));
        if (match == null) {
            ServiceMinDto stub = ServiceMinDto.builder().code(code).name(code).build();
            List<ServiceMinDto> items = new ArrayList<>(service.getListDataView().getItems().toList());
            items.add(stub);
            service.setItems(items);
            match = stub;
        }
        service.setValue(match);
    }

    /**
     * Selects the manager on the picker. When the stored manager is not in the
     * loaded staff list, the full record is fetched by ID so the picker
     * displays their real name instead of a {@code #id} stub. If the fetch
     * fails, a {@code #id} stub is still inserted so the assignment survives
     * on save.
     */
    private void selectManager(Long managerId) {
        if (managerId == null) {
            manager.clear();
            return;
        }
        StaffMinDto match = manager.getListDataView().getItems()
                .filter(s -> managerId.equals(s.getId())).findFirst().orElse(null);
        if (match == null) {
            match = fetchStaffById(managerId);
            List<StaffMinDto> items = new ArrayList<>(manager.getListDataView().getItems().toList());
            items.add(match);
            manager.setItems(items);
        }
        manager.setValue(match);
    }

    /**
     * Fetches a staff record by ID and returns a minimal projection suitable
     * for display in the manager picker. Falls back to a {@code #id} stub when
     * the record no longer exists or the call fails.
     */
    private StaffMinDto fetchStaffById(Long id) {
        if (id == null) return StaffMinDto.builder().build();
        if (staffService == null) return StaffMinDto.builder().id(id).build();
        try {
            ResponseEntity<StaffDto> response = staffService.findById(id);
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

    private void selectMainSubject(StaffDto staff) {
        SubjectDto ref = staff.getMainSubjectRef();
        String code = ref != null ? ref.getCode() : staff.getMainSubject();
        selectByCode(mainSubject, code, SubjectMinDto::getCode);
    }

    private void selectSecondarySubjects(List<SubjectDto> current) {
        if (current == null || current.isEmpty()) {
            secondarySubjects.clear();
            return;
        }
        List<SubjectMinDto> items = new ArrayList<>(secondarySubjects.getListDataView().getItems().toList());
        Set<SubjectMinDto> matches = new LinkedHashSet<>();
        for (SubjectDto s : current) {
            SubjectMinDto match = items.stream()
                    .filter(i -> Objects.equals(i.getCode(), s.getCode()))
                    .findFirst().orElse(null);
            if (match == null) {
                match = toSubjectDto(s);
                if (match != null) items.add(match);
            }
            if (match != null) matches.add(match);
        }
        secondarySubjects.setItems(items);
        secondarySubjects.setValue(matches);
    }

    private void selectTeachingLevels(List<SchoolLevelDto> current) {
        if (current == null || current.isEmpty()) {
            teachingLevels.clear();
            return;
        }
        List<SchoolLevelMinDto> items = new ArrayList<>(teachingLevels.getListDataView().getItems().toList());
        Set<SchoolLevelMinDto> matches = new LinkedHashSet<>();
        for (SchoolLevelDto l : current) {
            SchoolLevelMinDto match = items.stream()
                    .filter(i -> Objects.equals(i.getCode(), l.getCode()))
                    .findFirst().orElse(null);
            if (match == null) {
                match = toLevelDto(l);
                if (match != null) items.add(match);
            }
            if (match != null) matches.add(match);
        }
        teachingLevels.setItems(items);
        teachingLevels.setValue(matches);
    }
}