package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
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
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Update dialog for a Teacher. Same 7-tab design as
 * {@link CreateTeacherDialog}. The backing staff is updated alongside the
 * teacher.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class UpdateTeacherDialog extends BaseActionDialog {

    private final TeacherView parentView;
    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final TeacherDto original;
    private final Runnable onSuccess;

    /* teacher */
    private ComboBox<IEnumTeacherStatus.Types> statusCombo;
    private TextField specializationField;
    private TextArea qualificationsArea;
    private DatePicker hireDatePicker;

    /* staff link */
    private ComboBox<eu.isygoit.dto.data.StaffMinDto> staffCombo;
    private final List<eu.isygoit.dto.data.StaffMinDto> staffOptions = new ArrayList<>();

    /* staff fields (copied from create) */
    private TextField codeField;
    private TextField titleField;
    private TextField firstNameField;
    private TextField lastNameField;
    private ComboBox<IEnumGender.Types> genderCombo;
    private DatePicker birthDatePicker;
    private TextField nationalIdField;
    private EmailField emailField;
    private TextField phoneField;

    private TextField addressField;
    private TextField cityField;
    private TextField postalCodeField;
    private TextField countryField;
    private TextField emergencyContactNameField;
    private TextField emergencyContactPhoneField;

    private ComboBox<IEnumStaffRole.Types> roleCombo;
    private ComboBox<IEnumStaffStatus.Types> staffStatusCombo;
    private TextField staffCategoryField;
    private TextField jobTitleField;
    private TextField gradeField;
    private TextField serviceField;
    private TextField siteField;
    private TextField departmentField;
    private NumberField managerIdField;

    private DatePicker contractStartDatePicker;
    private DatePicker contractEndDatePicker;
    private DatePicker probationEndDatePicker;
    private ComboBox<IEnumContractType.Types> contractCombo;
    private ComboBox<IEnumWorkload.Types> workloadCombo;
    private NumberField weeklyHoursField;
    private NumberField fteField;
    private TextField workScheduleField;
    private NumberField remainingLeaveField;

    private TextField mainSubjectField;
    private TextField secondarySubjectsField;
    private TextField teachingLevelsField;
    private MultiSelectComboBox<IEnumLanguage.Types> languagesCombo;
    private TextField certificationsField;
    private TextField skillsField;
    private TextArea staffQualificationsArea;
    private TextField trainingsField;
    private TextArea notesField;

    /* image / files */
    private Image imageThumbnail;
    private Icon avatarPlaceholderIcon;
    private MultipartFile selectedImageFile;
    private Button removeImageButton;

    private Upload singleFileUpload;
    private MultiFileMemoryBuffer singleFileBuffer;
    private MultipartFile selectedSingleFile;
    private boolean singleFileMarkedForDeletion = false;
    private VerticalLayout singleFileExistingRow;
    private Span singleFileNameSpan;
    private Icon singleFileIcon;
    private HorizontalLayout singleFileRow;

    private AdditionalFilesManager<StaffLinkedFileDto> filesManager;

    /* Reference to the backing staff once resolved */
    private StaffDto backingStaff;

    public UpdateTeacherDialog(TeacherView parentView,
                               TeacherServiceApi service,
                               StaffFacadeServiceApi staffService,
                               TeacherDto original,
                               Runnable onSuccess) {
        super(I18n.t("teacher.dialog.update.title", original.getFullName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("teacher.dialog.update.button"));
        setWidth("960px");
        setMaxWidth("95%");
        setResizable(true);

        loadStaffOptions();

        VerticalLayout root = new VerticalLayout();
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();
        root.getStyle().set("gap", "18px");

        root.add(buildProfilePhotoSection(), buildStaffSelector(), buildTabs());
        add(root);

        prefill();
        loadExistingFiles();
    }

    /* ==================================================================
     * Data loading
     * ================================================================== */

    private void loadStaffOptions() {
        try {
            ResponseEntity<List<eu.isygoit.dto.data.StaffMinDto>> resp = staffService.findAllList();
            staffOptions.clear();
            if (resp != null && resp.getBody() != null) {
                staffOptions.addAll(resp.getBody());
            }
        } catch (Exception e) {
            log.warn("Failed to load staff options", e);
        }
    }

    /* ==================================================================
     * Hero — profile photo
     * ================================================================== */

    private Component buildProfilePhotoSection() {
        HorizontalLayout section = new HorizontalLayout();
        section.setWidthFull();
        section.setAlignItems(FlexComponent.Alignment.CENTER);
        section.setSpacing(true);
        section.getStyle()
                .set("padding", "18px")
                .set("border-radius", "14px")
                .set("background", "linear-gradient(135deg, var(--lumo-primary-color-5pct), var(--lumo-contrast-5pct))")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "20px");

        Div avatarWrap = new Div();
        avatarWrap.getStyle()
                .set("width", "96px")
                .set("height", "96px")
                .set("border-radius", "50%")
                .set("overflow", "hidden")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("flex-shrink", "0")
                .set("background", "var(--lumo-base-color)")
                .set("border", "3px solid var(--lumo-primary-color-50pct)")
                .set("box-shadow", "0 4px 14px rgba(0,0,0,0.08)");

        avatarPlaceholderIcon = VaadinIcon.USER_STAR.create();
        avatarPlaceholderIcon.setSize("42px");
        avatarPlaceholderIcon.getStyle().set("color", "var(--lumo-contrast-40pct)");

        imageThumbnail = new Image();
        imageThumbnail.setWidth("100%");
        imageThumbnail.setHeight("100%");
        imageThumbnail.getStyle().set("object-fit", "cover");
        imageThumbnail.setVisible(false);

        avatarWrap.add(avatarPlaceholderIcon, imageThumbnail);

        VerticalLayout info = new VerticalLayout();
        info.setPadding(false);
        info.setSpacing(false);
        info.getStyle().set("gap", "6px");
        info.setWidthFull();

        Span title = new Span(I18n.t("teacher.field.profile.image"));
        title.getStyle().set("font-weight", "600").set("font-size", "15px");

        Span help = new Span(I18n.t("teacher.field.profile.image.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");

        Button uploadImageBtn = new Button(I18n.t("teacher.field.change.image"),
                e -> openCropperDialog());
        uploadImageBtn.setIcon(new Icon(VaadinIcon.CAMERA));
        uploadImageBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        removeImageButton = new Button(I18n.t("teacher.field.image.remove"),
                VaadinIcon.TRASH.create());
        removeImageButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        removeImageButton.setVisible(false);
        removeImageButton.addClickListener(e -> clearImage());

        HorizontalLayout actions = new HorizontalLayout(uploadImageBtn, removeImageButton);
        actions.setPadding(false);
        actions.setSpacing(true);

        info.add(title, help, actions);
        section.add(avatarWrap, info);
        section.expand(info);
        return section;
    }

    private void openCropperDialog() {
        new ImageCropperDialog(cropped -> {
            if (cropped != null) {
                selectedImageFile = cropped;
                updateImageThumbnail(cropped);
            }
        }).open();
    }

    private void updateImageThumbnail(MultipartFile file) {
        try {
            String base64 = "data:" + file.getContentType() + ";base64,"
                    + java.util.Base64.getEncoder().encodeToString(file.getBytes());
            imageThumbnail.setSrc(base64);
            imageThumbnail.setVisible(true);
            avatarPlaceholderIcon.setVisible(false);
            removeImageButton.setVisible(true);
        } catch (Exception ex) {
            log.warn("Failed to render image thumbnail", ex);
        }
    }

    private void clearImage() {
        selectedImageFile = null;
        imageThumbnail.setVisible(false);
        avatarPlaceholderIcon.setVisible(true);
        removeImageButton.setVisible(false);
    }

    /* ==================================================================
     * Staff selector
     * ================================================================== */

    private Component buildStaffSelector() {
        VerticalLayout wrap = sectionWrapper(I18n.t("teacher.field.staff.link"),
                VaadinIcon.LINK);

        Span help = new Span(I18n.t("teacher.field.staff.link.helper"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        staffCombo = new ComboBox<>();
        staffCombo.setItems(staffOptions);
        staffCombo.setItemLabelGenerator(s -> (nvl(s.getFirstName()) + " " + nvl(s.getLastName())).trim()
                + " (" + nvl(s.getCode()) + ")");
        staffCombo.setClearButtonVisible(true);
        staffCombo.setPlaceholder(I18n.t("teacher.field.staff.link.placeholder"));
        staffCombo.setWidthFull();
        staffCombo.addValueChangeListener(e -> applyStaffSelection(e.getValue()));

        wrap.add(staffCombo);
        return wrap;
    }

    private void applyStaffSelection(eu.isygoit.dto.data.StaffMinDto staff) {
        boolean linked = staff != null;
        if (linked) {
            try {
                ResponseEntity<StaffDto> resp = staffService.findById(staff.getId());
                StaffDto full = resp != null ? resp.getBody() : null;
                if (full != null) {
                    backingStaff = full;
                    hydrateStaffTabs(full);
                    hydrateImage(full.getImagePath());
                }
            } catch (Exception ex) {
                log.warn("Could not load full staff {}", staff.getId(), ex);
            }
        }
        setStaffFieldsReadOnly(linked);
    }

    private void hydrateStaffTabs(StaffDto staff) {
        codeField.setValue(nvl(staff.getCode()));
        titleField.setValue(nvl(staff.getTitle()));
        firstNameField.setValue(nvl(staff.getFirstName()));
        lastNameField.setValue(nvl(staff.getLastName()));
        genderCombo.setValue(staff.getGender());
        birthDatePicker.setValue(staff.getBirthDate());
        nationalIdField.setValue(nvl(staff.getNationalId()));
        emailField.setValue(nvl(staff.getEmail()));
        phoneField.setValue(nvl(staff.getPhone()));

        addressField.setValue(nvl(staff.getAddress()));
        cityField.setValue(nvl(staff.getCity()));
        postalCodeField.setValue(nvl(staff.getPostalCode()));
        countryField.setValue(nvl(staff.getCountry()));
        emergencyContactNameField.setValue(nvl(staff.getEmergencyContactName()));
        emergencyContactPhoneField.setValue(nvl(staff.getEmergencyContactPhone()));

        roleCombo.setValue(staff.getRole());
        staffStatusCombo.setValue(staff.getStatus());
        staffCategoryField.setValue(nvl(staff.getStaffCategory()));
        jobTitleField.setValue(nvl(staff.getJobTitle()));
        gradeField.setValue(nvl(staff.getGrade()));
        serviceField.setValue(nvl(staff.getService()));
        siteField.setValue(nvl(staff.getSite()));
        departmentField.setValue(nvl(staff.getDepartment()));
        if (staff.getManagerId() != null) managerIdField.setValue(staff.getManagerId().doubleValue());

        contractStartDatePicker.setValue(staff.getContractStartDate());
        contractEndDatePicker.setValue(staff.getContractEndDate());
        probationEndDatePicker.setValue(staff.getProbationEndDate());
        contractCombo.setValue(staff.getContractType());
        workloadCombo.setValue(staff.getWorkload());
        if (staff.getWeeklyHours() != null) weeklyHoursField.setValue(staff.getWeeklyHours());
        if (staff.getFte() != null) fteField.setValue(staff.getFte());
        workScheduleField.setValue(nvl(staff.getWorkSchedule()));
        if (staff.getRemainingLeaveDays() != null) {
            remainingLeaveField.setValue(staff.getRemainingLeaveDays().doubleValue());
        }

        mainSubjectField.setValue(nvl(staff.getMainSubject()));
        secondarySubjectsField.setValue(joinSubjectCodes(staff.getSecondarySubjects()));
        teachingLevelsField.setValue(joinLevelCodes(staff.getTeachingLevels()));
        if (staff.getLanguages() != null) languagesCombo.setValue(new HashSet<>(staff.getLanguages()));
        certificationsField.setValue(joinStrings(staff.getCertifications()));
        skillsField.setValue(joinStrings(staff.getSkills()));
        staffQualificationsArea.setValue(nvl(staff.getQualifications()));
        trainingsField.setValue(joinStrings(staff.getTrainings()));
        notesField.setValue(nvl(staff.getNotes()));
    }

    private void hydrateImage(String path) {
        if (path != null && !path.isBlank()) {
            imageThumbnail.setSrc(path);
            imageThumbnail.setVisible(true);
            avatarPlaceholderIcon.setVisible(false);
            removeImageButton.setVisible(true);
        } else {
            clearImage();
        }
    }

    private void setStaffFieldsReadOnly(boolean readOnly) {
        List<Component> staffFields = List.of(
                codeField, titleField, firstNameField, lastNameField, genderCombo, birthDatePicker,
                nationalIdField, emailField, phoneField, addressField, cityField, postalCodeField,
                countryField, emergencyContactNameField, emergencyContactPhoneField,
                roleCombo, staffStatusCombo, staffCategoryField, jobTitleField, gradeField,
                serviceField, siteField, departmentField, managerIdField,
                contractStartDatePicker, contractEndDatePicker, probationEndDatePicker,
                contractCombo, workloadCombo, weeklyHoursField, fteField, workScheduleField,
                remainingLeaveField, mainSubjectField, secondarySubjectsField, teachingLevelsField,
                languagesCombo, certificationsField, skillsField, staffQualificationsArea,
                trainingsField, notesField
        );
        staffFields.forEach(f -> f.getElement().setEnabled(!readOnly));
    }

    /* ==================================================================
     * Tabs
     * ================================================================== */

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("teacher.tab.teacher")), buildTeacherTab());
        tabs.add(new Tab(I18n.t("staff.tab.identity")), buildIdentityTab());
        tabs.add(new Tab(I18n.t("staff.tab.contact")), buildContactTab());
        tabs.add(new Tab(I18n.t("staff.tab.professional")), buildProfessionalTab());
        tabs.add(new Tab(I18n.t("staff.tab.contract")), buildContractTab());
        tabs.add(new Tab(I18n.t("staff.tab.teaching")), buildTeachingTab());
        tabs.add(new Tab(I18n.t("staff.tab.files")), buildFilesTab());
        return tabs;
    }

    private Component buildTeacherTab() {
        VerticalLayout wrap = sectionWrapper(I18n.t("teacher.section.teacher"),
                VaadinIcon.USER_STAR);
        FormLayout form = twoCol();

        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        specializationField.setRequired(true);

        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems(IEnumTeacherStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("teacher.status." + s.name().toLowerCase()));
        statusCombo.setRequired(true);

        hireDatePicker = new DatePicker(I18n.t("teacher.field.hire.date"));

        qualificationsArea = new TextArea(I18n.t("teacher.field.qualifications"));
        qualificationsArea.setWidthFull();

        form.add(specializationField, statusCombo);
        form.add(hireDatePicker, 2);
        form.add(qualificationsArea, 2);

        wrap.add(form);
        return wrap;
    }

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
        staffStatusCombo = new ComboBox<>(I18n.t("staff.field.status"));
        staffStatusCombo.setItems(IEnumStaffStatus.Types.values());
        staffStatusCombo.setRequired(true);
        staffStatusCombo.setItemLabelGenerator(s -> I18n.t("staff.status." + s.name()));
        staffCategoryField = new TextField(I18n.t("staff.field.staffCategory"));
        jobTitleField = new TextField(I18n.t("staff.field.jobTitle"));
        gradeField = new TextField(I18n.t("staff.field.grade"));
        serviceField = new TextField(I18n.t("staff.field.service"));
        siteField = new TextField(I18n.t("staff.field.site"));
        departmentField = new TextField(I18n.t("staff.field.department"));
        managerIdField = new NumberField(I18n.t("staff.field.managerId"));
        managerIdField.setMin(0);
        managerIdField.setStep(1);

        form.add(roleCombo, staffStatusCombo);
        form.add(staffCategoryField, jobTitleField);
        form.add(gradeField, serviceField);
        form.add(siteField, departmentField);
        form.add(managerIdField, 2);
        return form;
    }

    private FormLayout buildContractTab() {
        FormLayout form = twoCol();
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

        form.add(contractStartDatePicker, contractEndDatePicker);
        form.add(probationEndDatePicker, 2);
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
        staffQualificationsArea = new TextArea(I18n.t("staff.field.qualifications"));
        staffQualificationsArea.setWidthFull();
        trainingsField = new TextField(I18n.t("staff.field.trainings"));
        notesField = new TextArea(I18n.t("staff.field.notes"));
        notesField.setWidthFull();

        form.add(mainSubjectField, secondarySubjectsField);
        form.add(teachingLevelsField, languagesCombo);
        form.add(certificationsField, skillsField);
        form.add(staffQualificationsArea, 2);
        form.add(trainingsField, 2);
        form.add(notesField, 2);
        return form;
    }

    private Component buildFilesTab() {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.getStyle().set("gap", "18px");
        wrap.add(buildSingleFileSection(), buildMultiFileSection());
        return wrap;
    }

    private Component buildSingleFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("staff.field.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        singleFileExistingRow = new VerticalLayout();
        singleFileExistingRow.setPadding(false);
        singleFileExistingRow.setSpacing(false);
        singleFileExistingRow.setWidthFull();
        singleFileExistingRow.setVisible(false);

        singleFileIcon = LinkedFilesSupport.getFileIcon(null);
        singleFileIcon.addClassName("file-row__icon");

        singleFileNameSpan = new Span();
        singleFileNameSpan.addClassName("file-row__name");

        Button removePendingBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removePendingBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removePendingBtn.addClassName("file-row__remove-pending");
        removePendingBtn.setTooltipText(I18n.t("files.remove.pending"));
        removePendingBtn.addClickListener(e -> {
            selectedSingleFile = null;
            singleFileRow.setVisible(false);
            singleFileUpload.clearFileList();
        });

        singleFileRow = new HorizontalLayout(singleFileIcon, singleFileNameSpan, removePendingBtn);
        singleFileRow.setAlignItems(FlexComponent.Alignment.CENTER);
        singleFileRow.setSpacing(true);
        singleFileRow.setWidthFull();
        singleFileRow.addClassName("file-row");
        singleFileRow.getStyle()
                .set("padding", "8px 12px")
                .set("border-radius", "10px")
                .set("background", "var(--lumo-success-color-10pct)")
                .set("border", "1px solid var(--lumo-success-color-50pct)");
        singleFileRow.setVisible(false);

        singleFileBuffer = new MultiFileMemoryBuffer();
        singleFileUpload = new Upload(singleFileBuffer);
        singleFileUpload.setWidthFull();
        singleFileUpload.setMaxFiles(1);
        singleFileUpload.setAutoUpload(true);
        singleFileUpload.setMaxFileSize(20 * 1024 * 1024);
        singleFileUpload.setDropLabel(new Span(I18n.t("staff.upload.drop.single.replace")));
        singleFileUpload.setAcceptedFileTypes(
                "application/pdf", "image/*",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        singleFileUpload.addClassName("files-section__upload");
        singleFileUpload.addClassName("upload-dragger");
        singleFileUpload.addClassName("hide-upload-file-list");

        singleFileUpload.addSucceededListener(event -> {
            try {
                byte[] content = singleFileBuffer.getInputStream(event.getFileName()).readAllBytes();
                selectedSingleFile = new LinkedFilesSupport.ByteArrayMultipartFile(
                        event.getFileName(), event.getFileName(),
                        event.getMIMEType(), content);
                singleFileNameSpan.setText(event.getFileName());
                updateSingleFileIcon(event.getMIMEType());
                singleFileRow.setVisible(true);
                singleFileUpload.clearFileList();
            } catch (Exception ex) {
                log.error("Failed to stage single file", ex);
            }
        });

        wrap.add(singleFileExistingRow, singleFileRow, singleFileUpload);
        return wrap;
    }

    private void updateSingleFileIcon(String mimeType) {
        singleFileRow.remove(singleFileIcon);
        singleFileIcon = LinkedFilesSupport.getFileIcon(mimeType);
        singleFileIcon.addClassName("file-row__icon");
        singleFileRow.addComponentAtIndex(0, singleFileIcon);
    }

    private void renderExistingSingleFile() {
        singleFileExistingRow.removeAll();
        if (singleFileMarkedForDeletion || backingStaff == null) {
            singleFileExistingRow.setVisible(false);
            return;
        }
        String name = backingStaff.getOriginalFileName();
        if (name == null || name.isBlank()) {
            singleFileExistingRow.setVisible(false);
            return;
        }

        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");
        row.getStyle()
                .set("padding", "8px 12px")
                .set("border-radius", "10px")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border", "1px solid var(--lumo-contrast-20pct)");

        Icon icon = LinkedFilesSupport.getFileIcon(backingStaff.getType());
        icon.addClassName("file-row__icon");

        Span fileName = new Span(name);
        fileName.addClassName("file-row__name");

        Button deleteBtn = new Button(VaadinIcon.TRASH.create());
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_ERROR);
        deleteBtn.addClickListener(e -> {
            singleFileMarkedForDeletion = true;
            renderExistingSingleFile();
        });

        row.add(icon, fileName, deleteBtn);
        row.expand(fileName);
        singleFileExistingRow.add(row);
        singleFileExistingRow.setVisible(true);
    }

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("staff.field.additional.files"),
                VaadinIcon.FILE);

        filesManager = AdditionalFilesManager.<StaffLinkedFileDto>empty()
                .dropLabel(I18n.t("staff.upload.drop.multi"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .build();

        wrap.add(filesManager);
        return wrap;
    }

    private void loadExistingFiles() {
        if (backingStaff == null) return;
        try {
            var response = staffService.findById(backingStaff.getId());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                backingStaff = response.getBody();
                filesManager.setFiles(backingStaff.getAdditionalFiles() != null
                        ? new ArrayList<>(backingStaff.getAdditionalFiles())
                        : new ArrayList<>());
            }
        } catch (Exception ex) {
            log.warn("Failed to reload staff {}", backingStaff.getId(), ex);
        }
        renderExistingSingleFile();
    }

    /* ==================================================================
     * Layout helpers
     * ================================================================== */

    private FormLayout twoCol() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2));
        return form;
    }

    private VerticalLayout sectionWrapper(String titleText, VaadinIcon icon) {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.getStyle()
                .set("padding", "16px")
                .set("border-radius", "12px")
                .set("background", "var(--lumo-base-color)")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("gap", "10px");

        Icon ic = icon.create();
        ic.setSize("16px");
        ic.getStyle().set("color", "var(--lumo-primary-color)");

        Span title = new Span(ic, new Span(" " + titleText));
        title.getStyle()
                .set("font-weight", "600")
                .set("font-size", "14px")
                .set("display", "inline-flex")
                .set("align-items", "center");

        wrap.add(title);
        return wrap;
    }

    /* ==================================================================
     * Prefill
     * ================================================================== */

    private void prefill() {
        // Teacher fields
        specializationField.setValue(nvl(original.getSpecialization()));
        statusCombo.setValue(original.getStatus());
        if (original.getHireDate() != null) {
            hireDatePicker.setValue(original.getHireDate().toLocalDate());
        }
        if (original.getQualifications() != null) {
            qualificationsArea.setValue(String.join(", ", original.getQualifications()));
        }

        // Resolve the backing staff
        if (original.getStaffRef() != null) {
            // Already provided
            backingStaff = original.getStaffRef();
            hydrateStaffTabs(backingStaff);
            hydrateImage(backingStaff.getImagePath());

            staffCombo.getListDataView().getItems()
                    .filter(s -> Objects.equals(s.getCode(), original.getStaff()))
                    .findFirst()
                    .ifPresent(staffCombo::setValue);
        } else if (original.getStaff() != null && !original.getStaff().isBlank()) {
            try {
                ResponseEntity<List<eu.isygoit.dto.data.StaffMinDto>> resp = staffService.findAllList();
                if (resp != null && resp.getBody() != null) {
                    resp.getBody().stream()
                            .filter(s -> Objects.equals(s.getCode(), original.getStaff()))
                            .findFirst()
                            .ifPresent(s -> {
                                staffCombo.setValue(s);
                                // value change listener will hydrate the tabs
                            });
                }
            } catch (Exception ex) {
                log.warn("Could not resolve staff for teacher {}", original.getId(), ex);
            }
        }
    }

    /* ==================================================================
     * Helpers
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

    private static String joinStrings(List<String> list) {
        return list == null ? "" : String.join(", ", list);
    }

    private static String joinSubjectCodes(List<SubjectDto> list) {
        if (list == null) return "";
        return list.stream().map(SubjectDto::getCode).filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String joinLevelCodes(List<SchoolLevelDto> list) {
        if (list == null) return "";
        return list.stream().map(SchoolLevelDto::getCode).filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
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
     * Save
     * ================================================================== */

    @Override
    protected boolean onOk() {
        if (specializationField.getValue() == null || specializationField.getValue().isBlank()) {
            append(I18n.t("teacher.error.specialization.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("teacher.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            /* ── 1. Update the backing staff ────────────────────────── */
            if (backingStaff != null && backingStaff.getId() != null) {
                backingStaff.setTitle(titleField.getValue());
                backingStaff.setFirstName(firstNameField.getValue().trim());
                backingStaff.setLastName(lastNameField.getValue().trim());
                backingStaff.setGender(genderCombo.getValue());
                backingStaff.setBirthDate(birthDatePicker.getValue());
                backingStaff.setNationalId(nationalIdField.getValue());
                backingStaff.setEmail(emailField.getValue().trim());
                backingStaff.setPhone(phoneField.getValue());
                backingStaff.setAddress(addressField.getValue());
                backingStaff.setCity(cityField.getValue());
                backingStaff.setPostalCode(postalCodeField.getValue());
                backingStaff.setCountry(countryField.getValue());
                backingStaff.setEmergencyContactName(emergencyContactNameField.getValue());
                backingStaff.setEmergencyContactPhone(emergencyContactPhoneField.getValue());
                backingStaff.setRole(roleCombo.getValue());
                backingStaff.setStatus(staffStatusCombo.getValue());
                backingStaff.setStaffCategory(staffCategoryField.getValue());
                backingStaff.setJobTitle(jobTitleField.getValue());
                backingStaff.setGrade(gradeField.getValue());
                backingStaff.setService(serviceField.getValue());
                backingStaff.setSite(siteField.getValue());
                backingStaff.setDepartment(departmentField.getValue());
                backingStaff.setManagerId(managerIdField.getValue() != null
                        ? managerIdField.getValue().longValue() : null);
                backingStaff.setContractStartDate(contractStartDatePicker.getValue());
                backingStaff.setContractEndDate(contractEndDatePicker.getValue());
                backingStaff.setProbationEndDate(probationEndDatePicker.getValue());
                backingStaff.setContractType(contractCombo.getValue());
                backingStaff.setWorkload(workloadCombo.getValue());
                backingStaff.setWeeklyHours(weeklyHoursField.getValue());
                backingStaff.setFte(fteField.getValue());
                backingStaff.setWorkSchedule(workScheduleField.getValue());
                backingStaff.setRemainingLeaveDays(remainingLeaveField.getValue() != null
                        ? remainingLeaveField.getValue().intValue() : 0);
                backingStaff.setMainSubject(mainSubjectField.getValue());
                backingStaff.setSecondarySubjects(buildSubjects(secondarySubjectsField.getValue()));
                backingStaff.setTeachingLevels(buildLevels(teachingLevelsField.getValue()));
                backingStaff.setLanguages(languagesCombo.getValue() == null
                        ? List.of() : List.copyOf(languagesCombo.getValue()));
                backingStaff.setCertifications(csv(certificationsField.getValue()));
                backingStaff.setSkills(csv(skillsField.getValue()));
                backingStaff.setQualifications(staffQualificationsArea.getValue());
                backingStaff.setTrainings(csv(trainingsField.getValue()));
                backingStaff.setNotes(notesField.getValue());

                staffService.update(backingStaff.getId(), backingStaff);

                // Upload image + files to the staff
                if (selectedImageFile != null) {
                    try { staffService.uploadImage(backingStaff.getId(), selectedImageFile); }
                    catch (Exception ex) { log.error("Image upload failed", ex); }
                }
                if (singleFileMarkedForDeletion && selectedSingleFile == null) {
                    try { staffService.deleteFile(backingStaff.getId()); }
                    catch (Exception ex) { log.error("Single file delete failed", ex); }
                }
                if (selectedSingleFile != null) {
                    try { staffService.uploadFile(backingStaff.getId(), selectedSingleFile); }
                    catch (Exception ex) { log.error("Single file upload failed", ex); }
                }
                for (PendingFile pending : filesManager.getPendingFiles()) {
                    try { staffService.uploadAdditionalFile(backingStaff.getId(), pending.toMultipartFile()); }
                    catch (Exception ex) { log.error("Multi file upload failed", ex); }
                }
                filesManager.clearPendingFiles();
            }

            /* ── 2. Update the teacher ──────────────────────────────── */
            original.setSpecialization(specializationField.getValue().trim());
            original.setQualifications(csv(qualificationsArea.getValue()));
            original.setStatus(statusCombo.getValue());
            if (hireDatePicker.getValue() != null) {
                original.setHireDate(hireDatePicker.getValue().atStartOfDay());
            }
            if (backingStaff != null) {
                original.setStaff(backingStaff.getCode());
                original.setFirstName(backingStaff.getFirstName());
                original.setLastName(backingStaff.getLastName());
                original.setEmail(backingStaff.getEmail());
                original.setPhone(backingStaff.getPhone());
            }

            service.update(original.getId(), original);

            append(I18n.t("teacher.dialog.update.success"));
            return true;
        } catch (Exception e) {
            log.error("Error updating teacher", e);
            append(I18n.t("teacher.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}