package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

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
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.enums.*;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.StaffView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Create dialog for {@link StaffDto}.
 *
 * <p>Layout:
 * <ol>
 *   <li><b>Profile photo hero</b> — circular avatar with cropper</li>
 *   <li>Tabs: Identity / Contact / Professional / Contract / Teaching / Files &amp; Documents</li>
 *   <li>Files tab — single primary document + multi-file (staged)</li>
 * </ol>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class CreateStaffDialog extends BaseActionDialog {

    private final StaffView parentView;
    private final StaffFacadeServiceApi service;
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

    /* ── Contact ──────────────────────────────────────────────── */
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

    /* ── Teaching ─────────────────────────────────────────────── */
    private TextField mainSubjectField;
    private TextField secondarySubjectsField;
    private TextField teachingLevelsField;
    private MultiSelectComboBox<IEnumLanguage.Types> languagesCombo;
    private TextField certificationsField;
    private TextField skillsField;
    private TextArea qualificationsField;
    private TextField trainingsField;
    private TextArea notesField;

    /* ── Image ────────────────────────────────────────────────── */
    private Div avatarWrap;
    private Image imageThumbnail;
    private Icon avatarPlaceholderIcon;
    private MultipartFile selectedImageFile;
    private Button uploadImageButton;
    private Button removeImageButton;

    /* ── Single file ──────────────────────────────────────────── */
    private Upload singleFileUpload;
    private MultiFileMemoryBuffer singleFileBuffer;
    private MultipartFile selectedSingleFile;
    private Span singleFileNameSpan;
    private Icon singleFileIcon;
    private HorizontalLayout singleFileRow;

    /* ── Multi file ───────────────────────────────────────────── */
    private AdditionalFilesManager<StaffLinkedFileDto> filesManager;

    public CreateStaffDialog(StaffView parentView,
                             StaffFacadeServiceApi service,
                             Runnable onSuccess) {
        super(I18n.t("staff.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("staff.dialog.create.button"));
        setWidth("920px");
        setMaxWidth("95%");
        setResizable(true);

        VerticalLayout root = new VerticalLayout();
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();
        root.getStyle().set("gap", "18px");

        root.add(buildProfilePhotoSection(), buildTabs());
        add(root);
    }

    /* ==================================================================
     * Profile photo hero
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

        avatarWrap = new Div();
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

        avatarPlaceholderIcon = VaadinIcon.USER.create();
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

        Span title = new Span(I18n.t("staff.field.profile.image"));
        title.getStyle().set("font-weight", "600").set("font-size", "15px");

        Span help = new Span(I18n.t("staff.field.profile.image.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");

        uploadImageButton = new Button(I18n.t("staff.field.upload.image"),
                e -> openCropperDialog());
        uploadImageButton.setIcon(new Icon(VaadinIcon.CAMERA));
        uploadImageButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        removeImageButton = new Button(I18n.t("staff.field.image.remove"),
                VaadinIcon.TRASH.create());
        removeImageButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY,
                ButtonVariant.LUMO_ERROR);
        removeImageButton.setVisible(false);
        removeImageButton.addClickListener(e -> clearImage());

        HorizontalLayout actions = new HorizontalLayout(uploadImageButton, removeImageButton);
        actions.setPadding(false);
        actions.setSpacing(true);

        info.add(title, help, actions);
        section.add(avatarWrap, info);
        section.expand(info);
        return section;
    }

    /* ==================================================================
     * Tabs
     * ================================================================== */

    private void clearImage() {
        selectedImageFile = null;
        imageThumbnail.setVisible(false);
        avatarPlaceholderIcon.setVisible(true);
        removeImageButton.setVisible(false);
    }

    private void openCropperDialog() {
        new ImageCropperDialog(croppedImage -> {
            if (croppedImage != null) {
                selectedImageFile = croppedImage;
                updateImageThumbnail(croppedImage);
            }
        }).open();
    }

    /* ==================================================================
     * Single file — selected row above upload
     * ================================================================== */

    private void updateImageThumbnail(MultipartFile imageFile) {
        try {
            String base64 = "data:" + imageFile.getContentType() + ";base64,"
                    + java.util.Base64.getEncoder().encodeToString(imageFile.getBytes());
            imageThumbnail.setSrc(base64);
            imageThumbnail.setVisible(true);
            avatarPlaceholderIcon.setVisible(false);
            removeImageButton.setVisible(true);
        } catch (Exception ex) {
            log.warn("Failed to render image thumbnail", ex);
        }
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

    private Component buildFilesTab() {
        VerticalLayout wrap = new VerticalLayout();
        wrap.setPadding(false);
        wrap.setSpacing(true);
        wrap.setWidthFull();
        wrap.getStyle().set("gap", "18px");
        wrap.add(buildSingleFileSection(), buildMultiFileSection());
        return wrap;
    }

    /* ==================================================================
     * Tab builders
     * ================================================================== */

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

    private Component buildSingleFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("staff.field.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        Span help = new Span(I18n.t("staff.field.primary.document.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        singleFileIcon = LinkedFilesSupport.getFileIcon(null);
        singleFileIcon.addClassName("file-row__icon");

        singleFileNameSpan = new Span();
        singleFileNameSpan.addClassName("file-row__name");

        Button removeSingleFileBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removeSingleFileBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removeSingleFileBtn.addClassName("file-row__remove-pending");
        removeSingleFileBtn.setTooltipText(I18n.t("files.remove.pending"));
        removeSingleFileBtn.addClickListener(e -> {
            selectedSingleFile = null;
            singleFileRow.setVisible(false);
            singleFileUpload.clearFileList();
        });

        singleFileRow = new HorizontalLayout(singleFileIcon, singleFileNameSpan,
                removeSingleFileBtn);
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
        singleFileUpload.setDropLabel(new Span(I18n.t("staff.upload.drop.single")));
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

        wrap.add(singleFileRow, singleFileUpload);
        return wrap;
    }

    /* ==================================================================
     * Helpers
     * ================================================================== */

    private void updateSingleFileIcon(String mimeType) {
        singleFileRow.remove(singleFileIcon);
        singleFileIcon = LinkedFilesSupport.getFileIcon(mimeType);
        singleFileIcon.addClassName("file-row__icon");
        singleFileRow.addComponentAtIndex(0, singleFileIcon);
    }

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("staff.field.additional.files"),
                VaadinIcon.FILE);

        Span help = new Span(I18n.t("staff.field.additional.files.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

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
     * Save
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
                    .code(codeField.getValue())
                    .title(titleField.getValue())
                    .firstName(firstNameField.getValue().trim())
                    .lastName(lastNameField.getValue().trim())
                    .gender(genderCombo.getValue())
                    .birthDate(birthDatePicker.getValue())
                    .nationalId(nationalIdField.getValue())
                    .email(emailField.getValue().trim())
                    .phone(phoneField.getValue())
                    .address(addressField.getValue())
                    .city(cityField.getValue())
                    .postalCode(postalCodeField.getValue())
                    .country(countryField.getValue())
                    .emergencyContactName(emergencyContactNameField.getValue())
                    .emergencyContactPhone(emergencyContactPhoneField.getValue())
                    .role(roleCombo.getValue())
                    .status(statusCombo.getValue())
                    .staffCategory(staffCategoryField.getValue())
                    .jobTitle(jobTitleField.getValue())
                    .grade(gradeField.getValue())
                    .service(serviceField.getValue())
                    .site(siteField.getValue())
                    .department(departmentField.getValue())
                    .managerId(managerIdField.getValue() != null
                            ? managerIdField.getValue().longValue() : null)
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

            ResponseEntity<StaffDto> createResponse = service.create(newStaff);
            if (!createResponse.getStatusCode().is2xxSuccessful()
                    || createResponse.getBody() == null
                    || createResponse.getBody().getId() == null) {
                append(I18n.t("staff.dialog.create.error",
                        "HTTP " + createResponse.getStatusCode()));
                return false;
            }

            Long createdId = createResponse.getBody().getId();
            int failures = 0;

            /* 1. Image */
            if (selectedImageFile != null) {
                try {
                    ResponseEntity<StaffDto> imgResp =
                            service.uploadImage(createdId, selectedImageFile);
                    if (!imgResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("staff.image.upload.error",
                                "HTTP " + imgResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Image upload failed for staff {}", createdId, ex);
                    append(I18n.t("staff.image.upload.error", ex.getMessage()));
                }
            }

            /* 2. Single file */
            if (selectedSingleFile != null) {
                try {
                    ResponseEntity<StaffDto> fileResp =
                            service.uploadFile(createdId, selectedSingleFile);
                    if (!fileResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("staff.file.upload.error",
                                "HTTP " + fileResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file upload failed for staff {}", createdId, ex);
                    append(I18n.t("staff.file.upload.error", ex.getMessage()));
                }
            }

            /* 3. Multi files (staged) */
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<StaffLinkedFileDto>> upResp =
                            service.uploadAdditionalFile(createdId, pending.toMultipartFile());
                    if (!upResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("staff.upload.error", upResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Multi-file upload failed for staff {}", createdId, ex);
                    append(I18n.t("staff.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (failures == 0) {
                append(I18n.t("staff.dialog.create.success"));
            } else {
                append(I18n.t("staff.dialog.create.success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error creating staff", e);
            append(I18n.t("staff.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}