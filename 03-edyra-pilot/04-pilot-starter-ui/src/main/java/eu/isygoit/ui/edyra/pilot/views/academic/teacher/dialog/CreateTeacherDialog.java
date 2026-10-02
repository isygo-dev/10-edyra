package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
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
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Create dialog for {@link TeacherDto}.
 * <p>The teacher's file assets (profile photo, primary document, additional
 * files) belong to the linked {@link StaffDto} that the backend creates
 * alongside the teacher. Uploads are therefore performed <em>after</em> the
 * teacher has been created, using the returned {@code staffRef.getId()}.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class CreateTeacherDialog extends BaseActionDialog {

    private final TeacherView parentView;
    private final TeacherServiceApi service;
    private final StaffFacadeServiceApi staffService;
    private final Runnable onSuccess;

    /* identity */
    private TextField codeField;
    private TextField firstNameField;
    private TextField lastNameField;
    private EmailField emailField;
    private TextField phoneField;
    private ComboBox<IEnumTeacherStatus.Types> statusCombo;

    /* professional */
    private TextField specializationField;
    private DatePicker hireDatePicker;
    private TextField qualificationsField;
    private TextArea staffNotesArea;

    /* image (staged, uploaded to the created staff) */
    private Image imageThumbnail;
    private Icon avatarPlaceholderIcon;
    private MultipartFile selectedImageFile;
    private Button removeImageButton;

    /* single file (staged) */
    private Upload singleFileUpload;
    private MultiFileMemoryBuffer singleFileBuffer;
    private MultipartFile selectedSingleFile;
    private Span singleFileNameSpan;
    private Icon singleFileIcon;
    private HorizontalLayout singleFileRow;

    /* multi file (staged) */
    private AdditionalFilesManager<StaffLinkedFileDto> filesManager;

    public CreateTeacherDialog(TeacherView parentView,
                               TeacherServiceApi service,
                               StaffFacadeServiceApi staffService,
                               Runnable onSuccess) {
        super(I18n.t("teacher.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.staffService = staffService;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("teacher.dialog.create.button"));
        setWidth("880px");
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

    /* ══════════════════════════════════════════════════════════════
     * Profile photo
     * ══════════════════════════════════════════════════════════════ */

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
                .set("width", "96px").set("height", "96px")
                .set("border-radius", "50%").set("overflow", "hidden")
                .set("display", "flex").set("align-items", "center")
                .set("justify-content", "center").set("flex-shrink", "0")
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

        Span title = new Span(I18n.t("teacher.field.profile.image"));
        title.getStyle().set("font-weight", "600").set("font-size", "15px");

        Span help = new Span(I18n.t("teacher.field.profile.image.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");

        Button uploadImageButton = new Button(I18n.t("teacher.field.upload.image"),
                e -> openCropperDialog());
        uploadImageButton.setIcon(new Icon(VaadinIcon.CAMERA));
        uploadImageButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        removeImageButton = new Button(I18n.t("teacher.field.image.remove"),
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

    /* ══════════════════════════════════════════════════════════════
     * Tabs
     * ══════════════════════════════════════════════════════════════ */

    private Component buildTabs() {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab(I18n.t("teacher.tab.identity")), buildIdentityTab());
        tabs.add(new Tab(I18n.t("teacher.tab.professional")), buildProfessionalTab());
        tabs.add(new Tab(I18n.t("teacher.tab.files")), buildFilesTab());
        return tabs;
    }

    private FormLayout buildIdentityTab() {
        FormLayout form = twoCol();
        codeField = new TextField(I18n.t("teacher.field.code"));
        firstNameField = new TextField(I18n.t("teacher.field.first.name"));
        firstNameField.setRequired(true);
        lastNameField = new TextField(I18n.t("teacher.field.last.name"));
        lastNameField.setRequired(true);
        emailField = new EmailField(I18n.t("teacher.field.email"));
        emailField.setRequired(true);
        phoneField = new TextField(I18n.t("teacher.field.phone"));
        statusCombo = new ComboBox<>(I18n.t("teacher.field.status"));
        statusCombo.setItems(IEnumTeacherStatus.Types.values());
        statusCombo.setItemLabelGenerator(s -> I18n.t("teacher.status." + s.name()));
        statusCombo.setValue(IEnumTeacherStatus.Types.ACTIVE);
        statusCombo.setRequired(true);

        form.add(codeField, statusCombo);
        form.add(firstNameField, lastNameField);
        form.add(emailField, phoneField);
        return form;
    }

    private FormLayout buildProfessionalTab() {
        FormLayout form = twoCol();
        specializationField = new TextField(I18n.t("teacher.field.specialization"));
        hireDatePicker = new DatePicker(I18n.t("teacher.field.hire.date"));
        hireDatePicker.setValue(LocalDate.now());
        qualificationsField = new TextField(I18n.t("teacher.field.qualifications"));
        qualificationsField.setPlaceholder("CSV: PhD Mathematics, Cambridge CELTA");
        staffNotesArea = new TextArea(I18n.t("teacher.field.staff.notes"));
        staffNotesArea.setWidthFull();

        form.add(specializationField, hireDatePicker);
        form.add(qualificationsField, 2);
        form.add(staffNotesArea, 2);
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

        Span note = new Span(I18n.t("teacher.files.create.note"));
        note.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(note);

        wrap.add(buildSingleFileSection(), buildMultiFileSection());
        return wrap;
    }

    /* ══════════════════════════════════════════════════════════════
     * Single file (staged)
     * ══════════════════════════════════════════════════════════════ */

    private Component buildSingleFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("teacher.field.primary.document"),
                VaadinIcon.FILE_TEXT_O);

        Span help = new Span(I18n.t("teacher.field.primary.document.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        singleFileIcon = LinkedFilesSupport.getFileIcon(null);
        singleFileIcon.addClassName("file-row__icon");

        singleFileNameSpan = new Span();
        singleFileNameSpan.addClassName("file-row__name");

        Button removeBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removeBtn.addClassName("file-row__remove-pending");
        removeBtn.setTooltipText(I18n.t("files.remove.pending"));
        removeBtn.addClickListener(e -> {
            selectedSingleFile = null;
            singleFileRow.setVisible(false);
            singleFileUpload.clearFileList();
        });

        singleFileRow = new HorizontalLayout(singleFileIcon, singleFileNameSpan, removeBtn);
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
        singleFileUpload.setDropLabel(new Span(I18n.t("teacher.upload.drop.single")));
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

    private void updateSingleFileIcon(String mimeType) {
        singleFileRow.remove(singleFileIcon);
        singleFileIcon = LinkedFilesSupport.getFileIcon(mimeType);
        singleFileIcon.addClassName("file-row__icon");
        singleFileRow.addComponentAtIndex(0, singleFileIcon);
    }

    /* ══════════════════════════════════════════════════════════════
     * Multi-file (staged)
     * ══════════════════════════════════════════════════════════════ */

    private Component buildMultiFileSection() {
        VerticalLayout wrap = sectionWrapper(I18n.t("teacher.field.additional.files"),
                VaadinIcon.FILE);

        Span help = new Span(I18n.t("teacher.field.additional.files.help"));
        help.getStyle().set("font-size", "12px")
                .set("color", "var(--lumo-secondary-text-color)");
        wrap.add(help);

        filesManager = AdditionalFilesManager.<StaffLinkedFileDto>empty()
                .dropLabel(I18n.t("teacher.upload.drop.multi"))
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

    /* ══════════════════════════════════════════════════════════════
     * Helpers
     * ══════════════════════════════════════════════════════════════ */

    private static List<String> csv(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /* ══════════════════════════════════════════════════════════════
     * Save
     * ══════════════════════════════════════════════════════════════ */

    @Override
    protected boolean onOk() {
        if (firstNameField.getValue().isBlank()
                || lastNameField.getValue().isBlank()
                || emailField.getValue().isBlank()
                || statusCombo.getValue() == null) {
            append(I18n.t("teacher.error.required.fields"));
            return false;
        }

        parentView.showLoading(true);
        try {
            LocalDate hireLocal = hireDatePicker.getValue();

            TeacherDto newTeacher = TeacherDto.builder()
                    .code(codeField.getValue())
                    .firstName(firstNameField.getValue().trim())
                    .lastName(lastNameField.getValue().trim())
                    .email(emailField.getValue().trim())
                    .phone(phoneField.getValue())
                    .status(statusCombo.getValue())
                    .specialization(specializationField.getValue())
                    .hireDate(hireLocal != null ? hireLocal.atStartOfDay() : null)
                    .qualifications(csv(qualificationsField.getValue()))
                    .build();

            ResponseEntity<TeacherDto> createResponse = service.create(newTeacher);
            if (!createResponse.getStatusCode().is2xxSuccessful()
                    || createResponse.getBody() == null
                    || createResponse.getBody().getId() == null) {
                append(I18n.t("teacher.dialog.create.error",
                        "HTTP " + createResponse.getStatusCode()));
                return false;
            }

            TeacherDto created = createResponse.getBody();
            Long createdId = created.getId();

            /* ---- File uploads go to the linked staff, if any ---- */
            Long staffId = created.getStaffRef() != null
                    ? created.getStaffRef().getId() : null;
            int failures = 0;

            if (staffId != null) {
                /* 1. Image */
                if (selectedImageFile != null) {
                    try {
                        ResponseEntity<StaffDto> imgResp =
                                staffService.uploadImage(staffId, selectedImageFile);
                        if (!imgResp.getStatusCode().is2xxSuccessful()) {
                            failures++;
                            append(I18n.t("teacher.image.upload.error",
                                    "HTTP " + imgResp.getStatusCode()));
                        }
                    } catch (Exception ex) {
                        failures++;
                        log.error("Image upload failed for staff {}", staffId, ex);
                        append(I18n.t("teacher.image.upload.error", ex.getMessage()));
                    }
                }

                /* 2. Single primary document */
                if (selectedSingleFile != null) {
                    try {
                        ResponseEntity<StaffDto> fileResp =
                                staffService.uploadFile(staffId, selectedSingleFile);
                        if (!fileResp.getStatusCode().is2xxSuccessful()) {
                            failures++;
                            append(I18n.t("teacher.file.upload.error",
                                    "HTTP " + fileResp.getStatusCode()));
                        }
                    } catch (Exception ex) {
                        failures++;
                        log.error("Single file upload failed for staff {}", staffId, ex);
                        append(I18n.t("teacher.file.upload.error", ex.getMessage()));
                    }
                }

                /* 3. Multi files (staged) */
                for (PendingFile pending : filesManager.getPendingFiles()) {
                    try {
                        ResponseEntity<List<StaffLinkedFileDto>> upResp =
                                staffService.uploadAdditionalFile(
                                        staffId, pending.toMultipartFile());
                        if (!upResp.getStatusCode().is2xxSuccessful()) {
                            failures++;
                            append(I18n.t("teacher.upload.error", upResp.getStatusCode()));
                        }
                    } catch (Exception ex) {
                        failures++;
                        log.error("Multi-file upload failed for staff {}", staffId, ex);
                        append(I18n.t("teacher.upload.error", ex.getMessage()));
                    }
                }
                filesManager.clearPendingFiles();

                /* 4. Staff notes */
                if (staffNotesArea.getValue() != null
                        && !staffNotesArea.getValue().isBlank()) {
                    try {
                        StaffDto staff = created.getStaffRef();
                        staff.setNotes(staffNotesArea.getValue());
                        staffService.update(staffId, staff);
                    } catch (Exception ex) {
                        log.warn("Failed to write staff notes for staff {}", staffId, ex);
                    }
                }
            } else if (selectedImageFile != null
                    || selectedSingleFile != null
                    || !filesManager.getPendingFiles().isEmpty()) {
                log.warn("Teacher {} created but no linked staff — "
                        + "staged files were not uploaded", createdId);
                append(I18n.t("teacher.dialog.create.files.skipped"));
            }

            if (failures == 0) {
                append(I18n.t("teacher.dialog.create.success"));
            } else {
                append(I18n.t("teacher.dialog.create.success.with.warnings", failures));
            }
            return true;
        } catch (Exception e) {
            log.error("Error creating teacher", e);
            append(I18n.t("teacher.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}