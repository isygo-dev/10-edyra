package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.IEnumContractType;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.enums.IEnumWorkload;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
final class TeacherStaffEditor {

    private final boolean enforceTeacherRole;
    private final StaffDto source;
    private final StaffFacadeServiceApi staffService;

    private final TextField code = new TextField(I18n.t("staff.field.code"));
    private final TextField title = new TextField(I18n.t("staff.field.title"));
    private final TextField firstName = new TextField(I18n.t("staff.field.firstName"));
    private final TextField lastName = new TextField(I18n.t("staff.field.lastName"));
    private final ComboBox<IEnumGender.Types> gender = new ComboBox<>(I18n.t("staff.field.gender"));
    private final DatePicker birthDate = new DatePicker(I18n.t("staff.field.birthDate"));
    private final TextField nationalId = new TextField(I18n.t("staff.field.nationalId"));
    private final EmailField email = new EmailField(I18n.t("staff.field.email"));
    private final TextField phone = new TextField(I18n.t("staff.field.phone"));

    private final TextField address = new TextField(I18n.t("staff.field.address"));
    private final TextField city = new TextField(I18n.t("staff.field.city"));
    private final TextField postalCode = new TextField(I18n.t("staff.field.postalCode"));
    private final TextField country = new TextField(I18n.t("staff.field.country"));
    private final TextField emergencyContactName = new TextField(I18n.t("staff.field.emergencyContactName"));
    private final TextField emergencyContactPhone = new TextField(I18n.t("staff.field.emergencyContactPhone"));

    private final ComboBox<IEnumStaffRole.Types> role = new ComboBox<>(I18n.t("staff.field.role"));
    private final ComboBox<IEnumStaffStatus.Types> status = new ComboBox<>(I18n.t("staff.field.status"));
    private final TextField staffCategory = new TextField(I18n.t("staff.field.staffCategory"));
    private final TextField jobTitle = new TextField(I18n.t("staff.field.jobTitle"));
    private final TextField grade = new TextField(I18n.t("staff.field.grade"));
    private final TextField service = new TextField(I18n.t("staff.field.service"));
    private final TextField site = new TextField(I18n.t("staff.field.site"));
    private final TextField department = new TextField(I18n.t("staff.field.department"));
    private final NumberField managerId = new NumberField(I18n.t("staff.field.managerId"));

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

    private final TextField mainSubject = new TextField(I18n.t("staff.field.mainSubject"));
    private final TextField secondarySubjects = new TextField(I18n.t("staff.field.secondarySubjects"));
    private final TextField teachingLevels = new TextField(I18n.t("staff.field.teachingLevels"));
    private final MultiSelectComboBox<IEnumLanguage.Types> languages =
            new MultiSelectComboBox<>(I18n.t("staff.field.languages"));
    private final TextField certifications = new TextField(I18n.t("staff.field.certifications"));
    private final TextField skills = new TextField(I18n.t("staff.field.skills"));
    private final TextArea qualifications = new TextArea(I18n.t("staff.field.qualifications"));
    private final TextField trainings = new TextField(I18n.t("staff.field.trainings"));
    private final TextArea notes = new TextArea(I18n.t("staff.field.notes"));
    private Div avatarWrap;
    private Image imageThumbnail;
    private Icon avatarPlaceholderIcon;
    private MultipartFile selectedImageFile;
    private Button uploadImageButton;
    private OneFilesManager primaryFile;
    private AdditionalFilesManager<StaffLinkedFileDto> additionalFiles;

    TeacherStaffEditor(StaffDto staff, boolean enforceTeacherRole, StaffFacadeServiceApi staffService) {
        this.enforceTeacherRole = enforceTeacherRole;
        this.source = staff;
        this.staffService = staffService;
        configure();
        populate(staff);
    }

    Component buildProfileSection() {
        HorizontalLayout section = new HorizontalLayout();
        section.setWidthFull();
        section.setAlignItems(FlexComponent.Alignment.CENTER);
        section.setSpacing(true);
        section.addClassName("edyra-strategic-staff-dialog-update-staff-dialog-section-aeb8375");

        avatarWrap = new Div();
        avatarWrap.addClassName("edyra-strategic-staff-dialog-update-staff-dialog-avatar-wrap-fcc5251");
        avatarPlaceholderIcon = VaadinIcon.USER.create();
        avatarPlaceholderIcon.setSize("42px");
        avatarPlaceholderIcon.addClassName(
                "edyra-strategic-staff-dialog-update-staff-dialog-avatar-placeholder-icon-1a38f4e");
        imageThumbnail = new Image();
        imageThumbnail.setWidth("100%");
        imageThumbnail.setHeight("100%");
        imageThumbnail.addClassName("edyra-strategic-staff-dialog-update-staff-dialog-image-thumbnail-1e5126a");
        imageThumbnail.setVisible(false);
        avatarWrap.add(avatarPlaceholderIcon, imageThumbnail);

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.addClassName("edyra-strategic-staff-dialog-update-staff-dialog-info-abaad5e");
        info.setWidthFull();
        Span title = new Span(I18n.t("staff.field.profile.image"));
        title.addClassName("edyra-strategic-staff-dialog-update-staff-dialog-title-dd5d684");
        Span help = new Span(I18n.t("staff.field.profile.image.help"));
        help.addClassName("edyra-strategic-staff-dialog-update-staff-dialog-help-7964932");
        uploadImageButton = new Button(I18n.t(sourceId() == null
                ? "staff.field.upload.image" : "staff.field.change.image"), event -> openImageCropper());
        uploadImageButton.setIcon(new Icon(VaadinIcon.CAMERA));
        uploadImageButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        info.add(title, help, uploadImageButton);
        section.add(avatarWrap, info);
        section.expand(info);

        if (source != null && source.getImagePath() != null && !source.getImagePath().isBlank()) {
            imageThumbnail.setSrc(source.getImagePath());
            imageThumbnail.setVisible(true);
            avatarPlaceholderIcon.setVisible(false);
        }
        return section;
    }

    Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("staff.tab.identity")), identityTab());
        tabs.add(new Tab(I18n.t("staff.tab.contact")), contactTab());
        tabs.add(new Tab(I18n.t("staff.tab.professional")), professionalTab());
        tabs.add(new Tab(I18n.t("staff.tab.contract")), contractTab());
        tabs.add(new Tab(I18n.t("staff.tab.teaching")), teachingTab());
        tabs.add(new Tab(I18n.t("staff.tab.files")), filesTab());
        return tabs;
    }

    boolean isValid() {
        return !firstName.getValue().isBlank()
                && !lastName.getValue().isBlank()
                && !email.getValue().isBlank()
                && !code.getValue().isBlank()
                && status.getValue() != null
                && contractType.getValue() != null;
    }

    StaffDto applyTo(StaffDto staff) {
        staff.setCode(code.getValue().trim());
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
        staff.setService(service.getValue());
        staff.setSite(site.getValue());
        staff.setDepartment(department.getValue());
        staff.setManagerId(managerId.getValue() == null ? null : managerId.getValue().longValue());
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
        staff.setMainSubject(mainSubject.getValue());
        staff.setSecondarySubjects(subjects(secondarySubjects.getValue()));
        staff.setTeachingLevels(levels(teachingLevels.getValue()));
        staff.setLanguages(languages.getValue() == null ? List.of() : List.copyOf(languages.getValue()));
        staff.setCertifications(csv(certifications.getValue()));
        staff.setSkills(csv(skills.getValue()));
        staff.setQualifications(qualifications.getValue());
        staff.setTrainings(csv(trainings.getValue()));
        staff.setNotes(notes.getValue());
        return staff;
    }

    void savePendingFiles(Long staffId) {
        if (staffId == null) {
            throw new IllegalArgumentException("Staff id is required to save staff files");
        }
        if (selectedImageFile != null) {
            ResponseEntity<StaffDto> response = staffService.uploadImage(staffId, selectedImageFile);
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

    private void openImageCropper() {
        new ImageCropperDialog(croppedImage -> {
            if (croppedImage != null) {
                selectedImageFile = croppedImage;
                updateImageThumbnail(croppedImage);
            }
        }).open();
    }

    private void updateImageThumbnail(MultipartFile imageFile) {
        try {
            String base64 = "data:" + imageFile.getContentType() + ";base64,"
                    + java.util.Base64.getEncoder().encodeToString(imageFile.getBytes());
            imageThumbnail.setSrc(base64);
            imageThumbnail.setVisible(true);
            avatarPlaceholderIcon.setVisible(false);
        } catch (IOException ex) {
            log.warn("Failed to render staff image preview", ex);
        }
    }

    private void configure() {
        code.setRequired(true);
        firstName.setRequired(true);
        lastName.setRequired(true);
        email.setRequired(true);
        birthDate.setMax(LocalDate.now());
        phone.setPlaceholder("+216 XX XXX XXX");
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

        languages.setItems(IEnumLanguage.Types.values());
        languages.setItemLabelGenerator(value -> I18n.t("language." + value.name()));
        mainSubject.setPlaceholder(I18n.t("staff.field.mainSubject.placeholder"));
        secondarySubjects.setPlaceholder(I18n.t("staff.field.secondarySubjects.placeholder"));
        teachingLevels.setPlaceholder(I18n.t("staff.field.teachingLevels.placeholder"));
    }

    private FormLayout identityTab() {
        FormLayout form = twoCol();
        form.add(code, title, firstName, lastName, gender, birthDate, nationalId, email, phone);
        form.setColspan(phone, 2);
        return form;
    }

    private FormLayout contactTab() {
        FormLayout form = twoCol();
        form.add(address, city, postalCode, country, emergencyContactName, emergencyContactPhone);
        form.setColspan(address, 2);
        form.setColspan(country, 2);
        form.setColspan(emergencyContactName, 2);
        form.setColspan(emergencyContactPhone, 2);
        return form;
    }

    private FormLayout professionalTab() {
        FormLayout form = twoCol();
        form.add(role, status, staffCategory, jobTitle, grade, service, site, department, managerId);
        form.setColspan(managerId, 2);
        return form;
    }

    private FormLayout contractTab() {
        FormLayout form = twoCol();
        form.add(hireDate, probationEndDate, contractStartDate, contractEndDate, contractType, workload,
                weeklyHours, fte, workSchedule, remainingLeave);
        return form;
    }

    private FormLayout teachingTab() {
        FormLayout form = twoCol();
        form.add(mainSubject, secondarySubjects, teachingLevels, languages, certifications, skills, qualifications,
                trainings, notes);
        form.setColspan(languages, 2);
        form.setColspan(qualifications, 2);
        form.setColspan(notes, 2);
        return form;
    }

    private Component filesTab() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(true);
        layout.setWidthFull();
        layout.add(new Span(I18n.t("staff.field.primary.document.help")));
        primaryFile = OneFilesManager.create()
                .dropLabel(I18n.t("staff.upload.drop.single"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(acceptedMimeTypes())
                .downloader((fileId, version) -> sourceId() == null
                        ? ResponseEntity.<Resource>notFound().build()
                        : staffService.downloadFile(sourceId(), null))
                .build();
        if (source != null && source.getOriginalFileName() != null && !source.getOriginalFileName().isBlank()) {
            primaryFile.setFile(source.getOriginalFileName(), source.getType(), source.getId());
        }
        layout.add(primaryFile, new Span(I18n.t("staff.field.additional.files.help")));
        additionalFiles = AdditionalFilesManager.<StaffLinkedFileDto>empty()
                .dropLabel(I18n.t("staff.upload.drop.multi"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(acceptedMimeTypes())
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
        layout.add(additionalFiles);
        return layout;
    }

    private static String[] acceptedMimeTypes() {
        return new String[]{"application/pdf", "image/*", "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"};
    }

    private Long sourceId() {
        return source == null ? null : source.getId();
    }

    private static void requireSuccess(ResponseEntity<?> response, String errorKey) {
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            String status = response == null ? "No response" : "HTTP " + response.getStatusCode();
            throw new IllegalStateException(I18n.t(errorKey, status));
        }
    }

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
        staffCategory.setValue(nvl(staff.getStaffCategory()));
        jobTitle.setValue(nvl(staff.getJobTitle()));
        grade.setValue(nvl(staff.getGrade()));
        service.setValue(nvl(staff.getService()));
        site.setValue(nvl(staff.getSite()));
        department.setValue(nvl(staff.getDepartment()));
        managerId.setValue(staff.getManagerId() == null ? null : staff.getManagerId().doubleValue());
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
        remainingLeave.setValue(staff.getRemainingLeaveDays() == null ? null : staff.getRemainingLeaveDays().doubleValue());
        mainSubject.setValue(nvl(staff.getMainSubject()));
        secondarySubjects.setValue(codes(staff.getSecondarySubjects()));
        teachingLevels.setValue(codes(staff.getTeachingLevels()));
        languages.setValue(staff.getLanguages() == null ? List.of() : new java.util.HashSet<>(staff.getLanguages()));
        certifications.setValue(join(staff.getCertifications()));
        skills.setValue(join(staff.getSkills()));
        qualifications.setValue(nvl(staff.getQualifications()));
        trainings.setValue(join(staff.getTrainings()));
        notes.setValue(nvl(staff.getNotes()));
    }

    private static FormLayout twoCol() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("700px", 2));
        return form;
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static String join(List<String> values) {
        return values == null ? "" : String.join(", ", values);
    }

    private static String codes(List<? extends Object> values) {
        if (values == null || values.isEmpty()) return "";
        return values.stream().map(value -> {
            if (value instanceof SubjectDto subject) return subject.getCode();
            if (value instanceof SchoolLevelDto level) return level.getCode();
            return null;
        }).filter(value -> value != null && !value.isBlank()).collect(Collectors.joining(", "));
    }

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .collect(Collectors.toList());
    }

    private static List<SubjectDto> subjects(String value) {
        List<SubjectDto> subjects = new ArrayList<>();
        for (String code : csv(value)) {
            subjects.add(SubjectDto.builder().code(code).build());
        }
        return subjects;
    }

    private static List<SchoolLevelDto> levels(String value) {
        List<SchoolLevelDto> levels = new ArrayList<>();
        for (String code : csv(value)) {
            levels.add(SchoolLevelDto.builder().code(code).build());
        }
        return levels;
    }
}
