package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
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
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumLanguage;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.academic.student.StudentView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Update dialog for {@link StudentDto}.
 * <p>Same six-tab layout as {@link CreateStudentDialog}.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class UpdateStudentDialog extends BaseActionDialog {

    private final StudentView parentView;
    private final StudentFacadeServiceApi service;
    private final ParentFacadeServiceApi parentService;
    private final StudentDto original;
    private final Runnable onSuccess;

    /* identity */
    private TextField titleField;
    private TextField firstNameField;
    private TextField lastNameField;
    private ComboBox<IEnumGender.Types> genderCombo;
    private DatePicker birthDatePicker;
    private TextField birthPlaceField;
    private TextField nationalIdField;
    private TextField nationalityField;

    /* contact */
    private EmailField emailField;
    private TextField phoneField;
    private TextField addressField;
    private TextField cityField;
    private TextField postalCodeField;
    private TextField countryField;

    /* academic */
    private TextField studentCategoryField;
    private DatePicker enrollmentDatePicker;
    private TextField admissionNumberField;
    private TextField registrationNumberField;
    private TextField previousSchoolField;
    private TextField previousClassField;
    private ComboBox<IEnumStudentStatus.Types> statusCombo;
    private TextField levelsField;
    private TextField classesField;

    /* parents */
    private StudentParentsEditor parentsEditor;

    /* learning & medical */
    private MultiSelectComboBox<IEnumLanguage.Types> languagesCombo;
    private Checkbox hasSpecialNeedsCheck;
    private TextArea specialNeedsDescriptionArea;
    private Checkbox hasScholarshipCheck;
    private TextField scholarshipReferenceField;
    private TextField bloodTypeField;
    private TextField allergiesField;
    private TextArea medicalNotesArea;
    private TextArea notesArea;

    /* image */
    private Image imageThumbnail;
    private Icon avatarPlaceholderIcon;
    private MultipartFile selectedImageFile;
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
    private AdditionalFilesManager<StudentLinkedFileDto> filesManager;
    private OneFilesManager singleFileManager;

    public UpdateStudentDialog(StudentView parentView,
                               StudentFacadeServiceApi service,
                               ParentFacadeServiceApi parentService,
                               StudentDto original,
                               Runnable onSuccess) {
        super(I18n.t("student.dialog.update.title",
                original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.parentService = parentService;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("student.dialog.update.button"));
        setWidth("900px");
        setMaxWidth("95%");
        setResizable(true);

        VerticalLayout root = new VerticalLayout();
        root.setPadding(false);
        root.setSpacing(true);
        root.setWidthFull();
        root.getStyle().set("gap", "18px");

        root.add(buildProfilePhotoSection(), buildTabs());
        add(root);

        prefillData();
        loadExistingFiles();
    }

    /* ══════════════════════════════════════════════════════════════
     * Profile photo
     * ══════════════════════════════════════════════════════════════ */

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

    private static String joinLevelCodes(List<SchoolLevelDto> list) {
        if (list == null) return "";
        return list.stream()
                .map(SchoolLevelDto::getCode)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private static String joinClassNames(List<SchoolClassDto> list) {
        if (list == null) return "";
        return list.stream()
                .map(SchoolClassDto::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    /* ══════════════════════════════════════════════════════════════
     * Tabs
     * ══════════════════════════════════════════════════════════════ */

    private static List<SchoolLevelDto> buildLevels(String csvCodes) {
        return csv(csvCodes).stream()
                .map(c -> SchoolLevelDto.builder().code(c).build())
                .collect(Collectors.toList());
    }

    private static List<SchoolClassDto> buildClasses(String csvCodes) {
        return csv(csvCodes).stream()
                .map(c -> SchoolClassDto.builder().name(c).build())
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

        Span title = new Span(I18n.t("student.field.profile.image"));
        title.getStyle().set("font-weight", "600").set("font-size", "15px");

        Span help = new Span(I18n.t("student.field.profile.image.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");

        Button uploadImageButton = new Button(I18n.t("student.field.change.image"),
                e -> openCropperDialog());
        uploadImageButton.setIcon(new Icon(VaadinIcon.CAMERA));
        uploadImageButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        removeImageButton = new Button(I18n.t("student.field.image.remove"),
                VaadinIcon.TRASH.create());
        removeImageButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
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
                log.warn("Failed to render existing image for student {}", original.getId(), ex);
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

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("student.tab.identity")), buildIdentityTab());
        tabs.add(new Tab(I18n.t("student.tab.contact")), buildContactTab());
        tabs.add(new Tab(I18n.t("student.tab.academic")), buildAcademicTab());
        tabs.add(new Tab(I18n.t("student.tab.parents")), buildParentsTab());
        tabs.add(new Tab(I18n.t("student.tab.learning")), buildLearningTab());
        tabs.add(new Tab(I18n.t("student.tab.files")), buildFilesTab());
        return tabs;
    }

    private Component buildIdentityTab() {
        VerticalLayout wrap = sectionWrapper(I18n.t("student.section.identity"),
                VaadinIcon.USER_CARD);
        FormLayout form = twoCol();

        titleField = new TextField(I18n.t("student.field.title"));
        genderCombo = new ComboBox<>(I18n.t("student.field.gender"));
        genderCombo.setItems(IEnumGender.Types.values());
        genderCombo.setItemLabelGenerator(g -> I18n.t("gender." + g.name()));

        firstNameField = new TextField(I18n.t("student.field.first.name"));
        firstNameField.setRequired(true);
        lastNameField = new TextField(I18n.t("student.field.last.name"));
        lastNameField.setRequired(true);

        birthDatePicker = new DatePicker(I18n.t("student.field.birth.date"));
        birthPlaceField = new TextField(I18n.t("student.field.birth.place"));
        nationalIdField = new TextField(I18n.t("student.field.national.id"));
        nationalityField = new TextField(I18n.t("student.field.nationality"));

        form.add(titleField, genderCombo);
        form.add(firstNameField, lastNameField);
        form.add(birthDatePicker, birthPlaceField);
        form.add(nationalIdField, nationalityField);

        wrap.add(form);
        return wrap;
    }

    private Component buildContactTab() {
        VerticalLayout wrap = sectionWrapper(I18n.t("student.section.contact"),
                VaadinIcon.PHONE);
        FormLayout form = twoCol();

        emailField = new EmailField(I18n.t("student.field.email"));
        emailField.setRequired(true);
        phoneField = new TextField(I18n.t("student.field.phone"));
        addressField = new TextField(I18n.t("student.field.address"));
        cityField = new TextField(I18n.t("student.field.city"));
        postalCodeField = new TextField(I18n.t("student.field.postal.code"));
        countryField = new TextField(I18n.t("student.field.country"));

        form.add(emailField, phoneField);
        form.add(addressField, 2);
        form.add(cityField, postalCodeField);
        form.add(countryField, 2);
        wrap.add(form);
        return wrap;
    }

    private Component buildAcademicTab() {
        VerticalLayout wrap = sectionWrapper(I18n.t("student.section.academic"),
                VaadinIcon.ACADEMY_CAP);
        FormLayout form = twoCol();

        studentCategoryField = new TextField(I18n.t("student.field.category"));
        statusCombo = new ComboBox<>(I18n.t("student.field.status"));
        statusCombo.setItems(IEnumStudentStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("student.status." + s.name()));
        statusCombo.setRequired(true);

        enrollmentDatePicker = new DatePicker(I18n.t("student.field.enrollment.date"));
        enrollmentDatePicker.setRequired(true);
        admissionNumberField = new TextField(I18n.t("student.field.admission.number"));
        registrationNumberField = new TextField(I18n.t("student.field.registration.number"));
        previousSchoolField = new TextField(I18n.t("student.field.previous.school"));
        previousClassField = new TextField(I18n.t("student.field.previous.class"));
        levelsField = new TextField(I18n.t("student.field.levels.csv"));
        classesField = new TextField(I18n.t("student.field.classes.csv"));

        form.add(studentCategoryField, statusCombo);
        form.add(enrollmentDatePicker, admissionNumberField);
        form.add(registrationNumberField, previousSchoolField);
        form.add(previousClassField, 2);
        form.add(levelsField, 2);
        form.add(classesField, 2);
        wrap.add(form);
        return wrap;
    }

    private Component buildParentsTab() {
        VerticalLayout wrap = sectionWrapper(I18n.t("student.section.parents"),
                VaadinIcon.USER_HEART);

        Span help = new Span(I18n.t("student.parents.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        parentsEditor = new StudentParentsEditor(parentService);
        wrap.add(parentsEditor);
        return wrap;
    }

    private Component buildLearningTab() {
        VerticalLayout wrap = sectionWrapper(I18n.t("student.section.learning.medical"),
                VaadinIcon.HEART);
        FormLayout form = twoCol();

        languagesCombo = new MultiSelectComboBox<>(I18n.t("student.field.languages"));
        languagesCombo.setItems(IEnumLanguage.Types.values());
        languagesCombo.setItemLabelGenerator(l -> I18n.t("language." + l.name()));
        languagesCombo.setWidthFull();

        bloodTypeField = new TextField(I18n.t("student.field.blood.type"));
        allergiesField = new TextField(I18n.t("student.field.allergies"));

        hasSpecialNeedsCheck = new Checkbox(I18n.t("student.field.has.special.needs"));
        specialNeedsDescriptionArea = new TextArea(I18n.t("student.field.special.needs.description"));
        specialNeedsDescriptionArea.setMinHeight("80px");
        specialNeedsDescriptionArea.setWidthFull();

        hasScholarshipCheck = new Checkbox(I18n.t("student.field.has.scholarship"));
        scholarshipReferenceField = new TextField(I18n.t("student.field.scholarship.reference"));

        medicalNotesArea = new TextArea(I18n.t("student.field.medical.notes"));
        medicalNotesArea.setMinHeight("80px");
        medicalNotesArea.setWidthFull();

        notesArea = new TextArea(I18n.t("student.field.notes"));
        notesArea.setMinHeight("80px");
        notesArea.setWidthFull();

        form.add(languagesCombo, 2);
        form.add(hasSpecialNeedsCheck, bloodTypeField);
        form.add(specialNeedsDescriptionArea, 2);
        form.add(hasScholarshipCheck, scholarshipReferenceField);
        form.add(allergiesField, 2);
        form.add(medicalNotesArea, 2);
        form.add(notesArea, 2);

        wrap.add(form);
        return wrap;
    }

    private void loadExistingFiles() {
        StudentDto source = original;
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
                log.warn("Failed to reload full student {}", original.getId(), ex);
            }
        }

        filesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }

    /* ══════════════════════════════════════════════════════════════
     * Layout helpers
     * ══════════════════════════════════════════════════════════════ */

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
        VerticalLayout wrap = sectionWrapper(I18n.t("student.field.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        Span help = new Span(I18n.t("student.field.primary.document.help"));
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
        singleFileUpload.setDropLabel(new Span(I18n.t("student.upload.drop.single.replace")));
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
                .dropLabel(I18n.t("student.upload.drop.single.replace"))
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

    /* ══════════════════════════════════════════════════════════════
     * Prefill
     * ══════════════════════════════════════════════════════════════ */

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
                log.error("Failed to open stream for student file {}", original.getId(), ex);
            }
            throw new RuntimeException(I18n.t("files.download.failed"));
        });
    }

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("student.field.additional.files"),
                VaadinIcon.FILE);

        Span help = new Span(I18n.t("student.field.additional.files.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        filesManager = AdditionalFilesManager.<StudentLinkedFileDto>empty()
                .dropLabel(I18n.t("student.upload.drop.multi"))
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

    private void prefillData() {
        titleField.setValue(nvl(original.getTitle()));
        firstNameField.setValue(nvl(original.getFirstName()));
        lastNameField.setValue(nvl(original.getLastName()));
        genderCombo.setValue(original.getGender());
        birthDatePicker.setValue(original.getBirthDate());
        birthPlaceField.setValue(nvl(original.getBirthPlace()));
        nationalIdField.setValue(nvl(original.getNationalId()));
        nationalityField.setValue(nvl(original.getNationality()));

        emailField.setValue(nvl(original.getEmail()));
        phoneField.setValue(nvl(original.getPhone()));
        addressField.setValue(nvl(original.getAddress()));
        cityField.setValue(nvl(original.getCity()));
        postalCodeField.setValue(nvl(original.getPostalCode()));
        countryField.setValue(nvl(original.getCountry()));

        studentCategoryField.setValue(nvl(original.getStudentCategory()));
        statusCombo.setValue(original.getStatus());
        enrollmentDatePicker.setValue(original.getEnrollmentDate());
        admissionNumberField.setValue(nvl(original.getAdmissionNumber()));
        registrationNumberField.setValue(nvl(original.getRegistrationNumber()));
        previousSchoolField.setValue(nvl(original.getPreviousSchool()));
        previousClassField.setValue(nvl(original.getPreviousClass()));
        levelsField.setValue(joinLevelCodes(original.getLevels()));
        classesField.setValue(joinClassNames(original.getClasses()));

        parentsEditor.setValue(original.getParents());

        languagesCombo.setValue(original.getLanguages() == null
                ? new HashSet<>()
                : new HashSet<>(original.getLanguages()));
        hasSpecialNeedsCheck.setValue(Boolean.TRUE.equals(original.getHasSpecialNeeds()));
        specialNeedsDescriptionArea.setValue(nvl(original.getSpecialNeedsDescription()));
        hasScholarshipCheck.setValue(Boolean.TRUE.equals(original.getHasScholarship()));
        scholarshipReferenceField.setValue(nvl(original.getScholarshipReference()));
        bloodTypeField.setValue(nvl(original.getBloodType()));
        allergiesField.setValue(nvl(original.getAllergies()));
        medicalNotesArea.setValue(nvl(original.getMedicalNotes()));
        notesArea.setValue(nvl(original.getNotes()));

        renderExistingSingleFile();
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected boolean onOk() {
        if (firstNameField.getValue().isBlank()) {
            append(I18n.t("student.error.first.name.required"));
            return false;
        }
        if (lastNameField.getValue().isBlank()) {
            append(I18n.t("student.error.last.name.required"));
            return false;
        }
        if (emailField.getValue().isBlank()) {
            append(I18n.t("student.error.email.required"));
            return false;
        }
        if (enrollmentDatePicker.getValue() == null) {
            append(I18n.t("student.error.enrollment.date.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("student.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setTitle(titleField.getValue());
            original.setFirstName(firstNameField.getValue().trim());
            original.setLastName(lastNameField.getValue().trim());
            original.setGender(genderCombo.getValue());
            original.setBirthDate(birthDatePicker.getValue());
            original.setBirthPlace(birthPlaceField.getValue());
            original.setNationalId(nationalIdField.getValue());
            original.setNationality(nationalityField.getValue());

            original.setEmail(emailField.getValue().trim());
            original.setPhone(phoneField.getValue());
            original.setAddress(addressField.getValue());
            original.setCity(cityField.getValue());
            original.setPostalCode(postalCodeField.getValue());
            original.setCountry(countryField.getValue());

            original.setStudentCategory(studentCategoryField.getValue());
            original.setStatus(statusCombo.getValue());
            original.setEnrollmentDate(enrollmentDatePicker.getValue());
            original.setAdmissionNumber(admissionNumberField.getValue());
            original.setRegistrationNumber(registrationNumberField.getValue());
            original.setPreviousSchool(previousSchoolField.getValue());
            original.setPreviousClass(previousClassField.getValue());
            original.setLevels(buildLevels(levelsField.getValue()));
            original.setClasses(buildClasses(classesField.getValue()));

            original.setParents(parentsEditor.getValue());

            original.setLanguages(languagesCombo.getValue() == null
                    ? List.of() : List.copyOf(languagesCombo.getValue()));
            original.setHasSpecialNeeds(hasSpecialNeedsCheck.getValue());
            original.setSpecialNeedsDescription(specialNeedsDescriptionArea.getValue());
            original.setHasScholarship(hasScholarshipCheck.getValue());
            original.setScholarshipReference(scholarshipReferenceField.getValue());
            original.setBloodType(bloodTypeField.getValue());
            original.setAllergies(allergiesField.getValue());
            original.setMedicalNotes(medicalNotesArea.getValue());
            original.setNotes(notesArea.getValue());

            ResponseEntity<StudentDto> updateResponse = service.update(original.getId(), original);
            if (!updateResponse.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("student.dialog.update.error",
                        "HTTP " + updateResponse.getStatusCode()));
                return false;
            }

            int failures = 0;

            if (selectedImageFile != null) {
                try {
                    ResponseEntity<StudentDto> imgResp =
                            service.uploadImage(original.getId(), selectedImageFile);
                    if (!imgResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("student.image.upload.error",
                                "HTTP " + imgResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Image upload failed for student {}", original.getId(), ex);
                    append(I18n.t("student.image.upload.error", ex.getMessage()));
                }
            }

            if (singleFileManager.isMarkedForDeletion()
                    && singleFileManager.getPendingFile() == null) {
                try {
                    service.deleteFile(original.getId());
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file delete failed for student {}", original.getId(), ex);
                    append(I18n.t("student.file.delete.error", ex.getMessage()));
                }
            }
            if (singleFileManager.getPendingFile() != null) {
                try {
                    ResponseEntity<StudentDto> fileResp =
                            service.uploadFile(original.getId(),
                                    singleFileManager.getPendingFile().toMultipartFile());
                    if (!fileResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("student.file.upload.error",
                                "HTTP " + fileResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file upload failed for student {}", original.getId(), ex);
                    append(I18n.t("student.file.upload.error", ex.getMessage()));
                }
            }

            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<StudentLinkedFileDto>> upResp =
                            service.uploadAdditionalFile(original.getId(), pending.toMultipartFile());
                    if (!upResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("student.upload.error", upResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Multi-file upload failed for student {}", original.getId(), ex);
                    append(I18n.t("student.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (failures == 0) {
                append(I18n.t("student.dialog.update.success"));
            } else {
                append(I18n.t("student.dialog.update.success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error updating student", e);
            append(I18n.t("student.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}