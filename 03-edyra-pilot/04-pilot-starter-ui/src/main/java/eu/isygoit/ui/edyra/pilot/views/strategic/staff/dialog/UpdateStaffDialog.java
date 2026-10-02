package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Anchor;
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
import com.vaadin.flow.server.StreamResource;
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
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.StaffView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Update dialog for {@link StaffDto}.
 *
 * <p>Same layout as {@link CreateStaffDialog}: profile photo hero + tabs,
 * with the {@code Files &amp; Documents} tab holding the single primary
 * document and the multi-file list.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class UpdateStaffDialog extends BaseActionDialog {

    private final StaffView parentView;
    private final StaffFacadeServiceApi service;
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

    /* image */
    private Div avatarWrap;
    private Image imageThumbnail;
    private Icon avatarPlaceholderIcon;
    private MultipartFile selectedImageFile;
    private Button uploadImageButton;
    private Button removeImageButton;

    /* single file */
    private Upload singleFileUpload;
    private MultiFileMemoryBuffer singleFileBuffer;
    private MultipartFile selectedSingleFile;
    private boolean singleFileMarkedForDeletion = false;
    private VerticalLayout singleFileExistingRow;
    private Span singleFileNameSpan;
    private Icon singleFileIcon;
    private HorizontalLayout singleFileRow;

    /* multi file */
    private AdditionalFilesManager<StaffLinkedFileDto> filesManager;
    private OneFilesManager singleFileManager;

    public UpdateStaffDialog(StaffView parentView,
                             StaffFacadeServiceApi service,
                             StaffDto original,
                             Runnable onSuccess) {
        super(I18n.t("staff.dialog.update.title",
                original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("staff.dialog.update.button"));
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

        prefill();
        loadExistingFiles();
    }

    /* ==================================================================
     * Profile photo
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

    /* ==================================================================
     * Tabs
     * ================================================================== */

    private static String joinLevelCodes(List<SchoolLevelDto> list) {
        if (list == null) return "";
        return list.stream()
                .map(SchoolLevelDto::getCode)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static List<SubjectDto> buildSubjects(String csvCodes) {
        return csv(csvCodes).stream()
                .map(c -> SubjectDto.builder().code(c).build())
                .collect(Collectors.toList());
    }

    /* ==================================================================
     * Single file — existing row + selected row above upload
     * ================================================================== */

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

        uploadImageButton = new Button(I18n.t("staff.field.change.image"),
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

        if (original.getImagePath() != null && !original.getImagePath().isBlank()) {
            try {
                imageThumbnail.setSrc(original.getImagePath());
                imageThumbnail.setVisible(true);
                avatarPlaceholderIcon.setVisible(false);
                removeImageButton.setVisible(true);
            } catch (Exception ex) {
                log.warn("Failed to render existing image for staff {}", original.getId(), ex);
            }
        }
        return section;
    }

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
     * Multi-file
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

    /* ==================================================================
     * Tab builders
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
     * Prefill + helpers
     * ================================================================== */

    private Component buildSingleFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("staff.field.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        Span help = new Span(I18n.t("staff.field.primary.document.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        singleFileExistingRow = new VerticalLayout();
        singleFileExistingRow.setPadding(false);
        singleFileExistingRow.setSpacing(false);
        singleFileExistingRow.setWidthFull();
        singleFileExistingRow.setVisible(false);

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

        singleFileManager = OneFilesManager.create()
                .dropLabel(I18n.t("staff.upload.drop.single.replace"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .downloader((fileId, version) -> service.downloadFile(original.getId(), null))
                .build();
        if (original.getOriginalFileName() != null && !original.getOriginalFileName().isBlank()) {
            singleFileManager.setFile(original.getOriginalFileName(), original.getType(), original.getId());
        }
        wrap.remove(singleFileExistingRow, singleFileRow, singleFileUpload);
        wrap.add(singleFileManager);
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
        if (singleFileMarkedForDeletion) {
            singleFileExistingRow.setVisible(false);
            return;
        }
        String name = original.getOriginalFileName();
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

        Icon icon = LinkedFilesSupport.getFileIcon(original.getType());
        icon.addClassName("file-row__icon");

        Span fileName = new Span(name);
        fileName.addClassName("file-row__name");
        fileName.setTitle(name);

        Anchor download = new Anchor(buildDownloadResource(), "");
        download.add(VaadinIcon.DOWNLOAD.create());
        download.setTarget("_blank");
        download.addClassName("file-row__download");
        download.getElement().setAttribute("title", I18n.t("files.download.tooltip"));

        Button deleteBtn = new Button(VaadinIcon.TRASH.create());
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_ERROR);
        deleteBtn.setTooltipText(I18n.t("files.delete.tooltip"));
        deleteBtn.addClickListener(e -> {
            singleFileMarkedForDeletion = true;
            renderExistingSingleFile();
        });

        row.add(icon, fileName, download, deleteBtn);
        row.expand(fileName);
        singleFileExistingRow.add(row);
        singleFileExistingRow.setVisible(true);
    }

    private StreamResource buildDownloadResource() {
        String name = original.getOriginalFileName() != null ? original.getOriginalFileName() : "file";
        return new StreamResource(name, () -> {
            try {
                ResponseEntity<Resource> resp = service.downloadFile(original.getId(), null);
                if (resp != null && resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                    return resp.getBody().getInputStream();
                }
            } catch (Exception ex) {
                log.error("Failed to open stream for staff file {}", original.getId(), ex);
            }
            throw new RuntimeException(I18n.t("files.download.failed"));
        });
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
                .downloader((fileId, version) -> service.download(original.getId(), fileId, version))
                .deleter(fileId -> {
                    ResponseEntity<Boolean> resp =
                            service.deleteAdditionalFile(original.getId(), fileId);
                    return resp.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(resp.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles)
                .build();

        wrap.add(filesManager);
        return wrap;
    }

    private void loadExistingFiles() {
        StaffDto source = original;
        boolean needsReload = original != null
                && original.getId() != null
                && (original.getAdditionalFiles() == null
                || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                var response = service.findById(original.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full staff {}", original.getId(), ex);
            }
        }

        filesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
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

    private void prefill() {
        codeField.setValue(nvl(original.getCode()));
        titleField.setValue(nvl(original.getTitle()));
        firstNameField.setValue(nvl(original.getFirstName()));
        lastNameField.setValue(nvl(original.getLastName()));
        genderCombo.setValue(original.getGender());
        birthDatePicker.setValue(original.getBirthDate());
        nationalIdField.setValue(nvl(original.getNationalId()));
        emailField.setValue(nvl(original.getEmail()));
        phoneField.setValue(nvl(original.getPhone()));

        addressField.setValue(nvl(original.getAddress()));
        cityField.setValue(nvl(original.getCity()));
        postalCodeField.setValue(nvl(original.getPostalCode()));
        countryField.setValue(nvl(original.getCountry()));
        emergencyContactNameField.setValue(nvl(original.getEmergencyContactName()));
        emergencyContactPhoneField.setValue(nvl(original.getEmergencyContactPhone()));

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

        mainSubjectField.setValue(nvl(original.getMainSubject()));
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

        renderExistingSingleFile();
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
            original.setCode(codeField.getValue());
            original.setTitle(titleField.getValue());
            original.setFirstName(firstNameField.getValue().trim());
            original.setLastName(lastNameField.getValue().trim());
            original.setGender(genderCombo.getValue());
            original.setBirthDate(birthDatePicker.getValue());
            original.setNationalId(nationalIdField.getValue());
            original.setEmail(emailField.getValue().trim());
            original.setPhone(phoneField.getValue());

            original.setAddress(addressField.getValue());
            original.setCity(cityField.getValue());
            original.setPostalCode(postalCodeField.getValue());
            original.setCountry(countryField.getValue());
            original.setEmergencyContactName(emergencyContactNameField.getValue());
            original.setEmergencyContactPhone(emergencyContactPhoneField.getValue());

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

            original.setMainSubject(mainSubjectField.getValue());
            original.setSecondarySubjects(buildSubjects(secondarySubjectsField.getValue()));
            original.setTeachingLevels(buildLevels(teachingLevelsField.getValue()));
            original.setLanguages(languagesCombo.getValue() == null
                    ? List.of() : List.copyOf(languagesCombo.getValue()));
            original.setCertifications(csv(certificationsField.getValue()));
            original.setSkills(csv(skillsField.getValue()));
            original.setQualifications(qualificationsField.getValue());
            original.setTrainings(csv(trainingsField.getValue()));
            original.setNotes(notesField.getValue());

            ResponseEntity<StaffDto> updateResponse = service.update(original.getId(), original);
            if (!updateResponse.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("staff.dialog.update.error",
                        "HTTP " + updateResponse.getStatusCode()));
                return false;
            }

            int failures = 0;

            /* 1. Image */
            if (selectedImageFile != null) {
                try {
                    ResponseEntity<StaffDto> imgResp =
                            service.uploadImage(original.getId(), selectedImageFile);
                    if (!imgResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("staff.image.upload.error",
                                "HTTP " + imgResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Image upload failed for staff {}", original.getId(), ex);
                    append(I18n.t("staff.image.upload.error", ex.getMessage()));
                }
            }

            /* 2. Single file */
            if (singleFileManager.isMarkedForDeletion()
                    && singleFileManager.getPendingFile() == null) {
                try {
                    service.deleteFile(original.getId());
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file delete failed for staff {}", original.getId(), ex);
                    append(I18n.t("staff.file.delete.error", ex.getMessage()));
                }
            }
            if (singleFileManager.getPendingFile() != null) {
                try {
                    ResponseEntity<StaffDto> fileResp =
                            service.uploadFile(original.getId(),
                                    singleFileManager.getPendingFile().toMultipartFile());
                    if (!fileResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("staff.file.upload.error",
                                "HTTP " + fileResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file upload failed for staff {}", original.getId(), ex);
                    append(I18n.t("staff.file.upload.error", ex.getMessage()));
                }
            }

            /* 3. Multi files (staged) */
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<StaffLinkedFileDto>> upResp =
                            service.uploadAdditionalFile(original.getId(), pending.toMultipartFile());
                    if (!upResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("staff.upload.error", upResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Multi-file upload failed for staff {}", original.getId(), ex);
                    append(I18n.t("staff.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (failures == 0) {
                append(I18n.t("staff.dialog.update.success"));
            } else {
                append(I18n.t("staff.dialog.update.success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error updating staff", e);
            append(I18n.t("staff.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}