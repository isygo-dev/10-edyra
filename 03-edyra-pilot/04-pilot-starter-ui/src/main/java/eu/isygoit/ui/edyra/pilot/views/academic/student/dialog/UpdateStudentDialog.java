package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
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
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.dialog.ImageCropperDialog;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.edyra.pilot.views.academic.student.StudentView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Update dialog for {@link StudentDto}.
 *
 * <p>Same media capabilities as {@link CreateStudentDialog}:
 * <ul>
 *   <li>Image — existing preview + replace via cropper.</li>
 *   <li>Single file — existing download + replace.</li>
 *   <li>Multi-file — existing download/delete + staged additions.</li>
 * </ul>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class UpdateStudentDialog extends BaseActionDialog {

    private final StudentView parentView;
    private final StudentFacadeServiceApi service;
    private final StudentDto original;
    private final Runnable onSuccess;

    /* ── Form fields ─────────────────────────────────────────────── */
    private TextField firstNameField;
    private TextField lastNameField;
    private DatePicker birthDatePicker;
    private EmailField emailField;
    private TextField phoneField;
    private ComboBox<IEnumStudentStatus.Types> statusCombo;
    private DatePicker enrollmentDatePicker;

    /* ── Image ───────────────────────────────────────────────────── */
    private Image imageThumbnail;
    private Div imagePlaceholder;
    private MultipartFile selectedImageFile;
    private Button uploadImageButton;
    private Button removeImageButton;

    /* ── Single file ─────────────────────────────────────────────── */
    private Upload singleFileUpload;
    private MultiFileMemoryBuffer singleFileBuffer;
    private MultipartFile selectedSingleFile;
    private boolean singleFileMarkedForDeletion = false;
    private VerticalLayout singleFileExistingRow;
    private Span singleFileNameSpan;
    private HorizontalLayout singleFileRow;

    /* ── Multi-file ──────────────────────────────────────────────── */
    private AdditionalFilesManager<StudentLinkedFileDto> filesManager;

    public UpdateStudentDialog(StudentView parentView,
                               StudentFacadeServiceApi service,
                               StudentDto original,
                               Runnable onSuccess) {
        super(I18n.t("student.dialog.update.title",
                original.getFirstName() + " " + original.getLastName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("student.dialog.update.button"));
        setWidth("750px");
        setMaxWidth("95%");

        buildForm();
        prefillData();
        loadExistingFiles();
    }

    /* ══════════════════════════════════════════════════════════════
     * Form construction
     * ══════════════════════════════════════════════════════════════ */

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        firstNameField = new TextField(I18n.t("student.field.first.name"));
        firstNameField.setRequired(true);

        lastNameField = new TextField(I18n.t("student.field.last.name"));
        lastNameField.setRequired(true);

        birthDatePicker = new DatePicker(I18n.t("student.field.birth.date"));

        emailField = new EmailField(I18n.t("student.field.email"));
        emailField.setRequired(true);

        phoneField = new TextField(I18n.t("student.field.phone"));

        statusCombo = new ComboBox<>(I18n.t("student.field.status"));
        statusCombo.setItems(IEnumStudentStatus.Types.ACTIVE,
                IEnumStudentStatus.Types.GRADUATED,
                IEnumStudentStatus.Types.TRANSFERRED);
        statusCombo.setRequired(true);

        enrollmentDatePicker = new DatePicker(I18n.t("student.field.enrollment.date"));
        enrollmentDatePicker.setRequired(true);

        form.add(firstNameField, lastNameField, birthDatePicker,
                emailField, phoneField, statusCombo, enrollmentDatePicker);

        form.add(buildImageSection(), buildSingleFileSection(), buildMultiFileSection());
        form.setColspan(form.getComponentAt(form.getComponentCount() - 3), 2);
        form.setColspan(form.getComponentAt(form.getComponentCount() - 2), 2);
        form.setColspan(form.getComponentAt(form.getComponentCount() - 1), 2);

        add(form);
    }

    /* ══════════════════════════════════════════════════════════════
     * Image
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout buildImageSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);
        section.setWidthFull();

        Span title = new Span(I18n.t("student.field.profile.image"));
        title.addClassName("files-section__title");

        imageThumbnail = new Image();
        imageThumbnail.setWidth("80px");
        imageThumbnail.setHeight("80px");
        imageThumbnail.setVisible(false);
        imageThumbnail.addClassName("wams-image-thumbnail");

        imagePlaceholder = new Div(new Icon(VaadinIcon.USER));
        imagePlaceholder.setWidth("80px");
        imagePlaceholder.setHeight("80px");
        imagePlaceholder.addClassName("wams-image-placeholder");

        uploadImageButton = new Button(I18n.t("student.field.upload.image"),
                e -> openCropperDialog());
        uploadImageButton.setIcon(new Icon(VaadinIcon.UPLOAD));

        removeImageButton = new Button(VaadinIcon.TRASH.create());
        removeImageButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE,
                ButtonVariant.LUMO_ERROR);
        removeImageButton.setTooltipText(I18n.t("student.field.image.remove"));
        removeImageButton.setVisible(false);
        removeImageButton.addClickListener(e -> {
            selectedImageFile = null;
            imageThumbnail.setVisible(false);
            imagePlaceholder.setVisible(true);
            removeImageButton.setVisible(false);
        });

        HorizontalLayout row = new HorizontalLayout(imagePlaceholder, imageThumbnail,
                uploadImageButton, removeImageButton);
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);

        section.add(title, row);

        /* Show existing image if present */
        if (original.getImagePath() != null && !original.getImagePath().isBlank()) {
            try {
                imageThumbnail.setSrc(original.getImagePath());
                imageThumbnail.setVisible(true);
                imagePlaceholder.setVisible(false);
                removeImageButton.setVisible(true);
            } catch (Exception ex) {
                log.warn("Failed to render existing image for student {}", original.getId(), ex);
            }
        }

        return section;
    }

    private void openCropperDialog() {
        ImageCropperDialog cropperDialog = new ImageCropperDialog(croppedImage -> {
            if (croppedImage != null) {
                selectedImageFile = croppedImage;
                updateImageThumbnail(croppedImage);
            }
        });
        cropperDialog.open();
    }

    private void updateImageThumbnail(MultipartFile imageFile) {
        try {
            String base64 = "data:" + imageFile.getContentType() + ";base64,"
                    + java.util.Base64.getEncoder().encodeToString(imageFile.getBytes());
            imageThumbnail.setSrc(base64);
            imageThumbnail.setVisible(true);
            imagePlaceholder.setVisible(false);
            removeImageButton.setVisible(true);
        } catch (Exception ex) {
            log.warn("Failed to render image thumbnail", ex);
        }
    }

    /* ══════════════════════════════════════════════════════════════
     * Single file
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout buildSingleFileSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);
        section.setWidthFull();

        Span title = new Span(I18n.t("student.field.primary.document"));
        title.addClassName("files-section__title");

        /* Existing file row (download + delete) */
        singleFileExistingRow = new VerticalLayout();
        singleFileExistingRow.setPadding(false);
        singleFileExistingRow.setSpacing(false);
        singleFileExistingRow.setWidthFull();
        singleFileExistingRow.setVisible(false);

        /* Upload replacement */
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

        singleFileNameSpan = new Span();
        singleFileNameSpan.addClassName("file-row__name");

        Button removeSingleFileBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removeSingleFileBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removeSingleFileBtn.addClassName("file-row__remove-pending");
        removeSingleFileBtn.setTooltipText(I18n.t("files.remove.pending"));
        removeSingleFileBtn.setVisible(false);
        removeSingleFileBtn.addClickListener(e -> {
            selectedSingleFile = null;
            singleFileRow.setVisible(false);
            singleFileUpload.clearFileList();
        });

        singleFileRow = new HorizontalLayout(
                LinkedFilesSupport.getFileIcon(null),
                singleFileNameSpan, removeSingleFileBtn);
        singleFileRow.setAlignItems(FlexComponent.Alignment.CENTER);
        singleFileRow.setSpacing(true);
        singleFileRow.setWidthFull();
        singleFileRow.addClassName("file-row");
        singleFileRow.setVisible(false);

        singleFileUpload.addSucceededListener(event -> {
            try {
                byte[] content = singleFileBuffer.getInputStream(event.getFileName()).readAllBytes();
                selectedSingleFile = new LinkedFilesSupport.ByteArrayMultipartFile(
                        event.getFileName(), event.getFileName(),
                        event.getMIMEType(), content);
                singleFileNameSpan.setText(event.getFileName());
                singleFileRow.setVisible(true);
                removeSingleFileBtn.setVisible(true);
                singleFileUpload.clearFileList();
            } catch (Exception ex) {
                log.error("Failed to stage single file", ex);
            }
        });

        section.add(title, singleFileExistingRow, singleFileUpload, singleFileRow);
        return section;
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

        Icon icon = LinkedFilesSupport.getFileIcon(original.getType());
        icon.addClassName("file-row__icon");

        Span fileName = new Span(name);
        fileName.addClassName("file-row__name");
        fileName.setTitle(name);

        Button downloadBtn = new Button(VaadinIcon.DOWNLOAD.create());
        downloadBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        downloadBtn.setTooltipText(I18n.t("files.download.tooltip"));
        downloadBtn.addClickListener(e -> {
            try {
                ResponseEntity<Resource> resp = service.downloadFile(original.getId(), null);
                if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                    StreamResource sr = new StreamResource(name,
                            () -> {
                                try {
                                    return resp.getBody().getInputStream();
                                } catch (Exception ex) {
                                    throw new RuntimeException(ex);
                                }
                            });
                    Anchor anchor = new Anchor(sr, "");
                    anchor.getElement().setAttribute("download", name);
                    anchor.setVisible(false);
                    add(anchor);
                    anchor.getElement().callJsFunction("click");
                }
            } catch (Exception ex) {
                log.error("Download failed", ex);
            }
        });

        Button deleteBtn = new Button(VaadinIcon.TRASH.create());
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_ERROR);
        deleteBtn.setTooltipText(I18n.t("files.delete.tooltip"));
        deleteBtn.addClickListener(e -> {
            singleFileMarkedForDeletion = true;
            renderExistingSingleFile();
        });

        row.add(icon, fileName, downloadBtn, deleteBtn);
        row.expand(fileName);
        singleFileExistingRow.add(row);
        singleFileExistingRow.setVisible(true);
    }

    /* ══════════════════════════════════════════════════════════════
     * Multi-file
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout buildMultiFileSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);
        section.setWidthFull();

        filesManager = AdditionalFilesManager.<StudentLinkedFileDto>empty()
                .title(I18n.t("student.field.additional.files"))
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

        section.add(filesManager);
        return section;
    }

    /**
     * The list endpoint returns DTOs that may not carry additionalFiles.
     * Re-fetch the full DTO when needed.
     */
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
     * Prefill
     * ══════════════════════════════════════════════════════════════ */

    private void prefillData() {
        firstNameField.setValue(original.getFirstName() != null ? original.getFirstName() : "");
        lastNameField.setValue(original.getLastName() != null ? original.getLastName() : "");
        birthDatePicker.setValue(original.getBirthDate());
        emailField.setValue(original.getEmail() != null ? original.getEmail() : "");
        phoneField.setValue(original.getPhone());
        statusCombo.setValue(original.getStatus());
        enrollmentDatePicker.setValue(original.getEnrollmentDate());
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

        parentView.showLoading(true);
        try {
            original.setFirstName(firstNameField.getValue().trim());
            original.setLastName(lastNameField.getValue().trim());
            original.setBirthDate(birthDatePicker.getValue());
            original.setEmail(emailField.getValue().trim());
            original.setPhone(phoneField.getValue());
            original.setStatus(statusCombo.getValue());
            original.setEnrollmentDate(enrollmentDatePicker.getValue());

            ResponseEntity<StudentDto> updateResponse = service.update(original.getId(), original);
            if (!updateResponse.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("student.dialog.update.error",
                        "HTTP " + updateResponse.getStatusCode()));
                return false;
            }

            int failures = 0;

            /* ── 1. Image ─────────────────────────────────────────── */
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

            /* ── 2. Single file ───────────────────────────────────── */
            if (singleFileMarkedForDeletion && selectedSingleFile == null) {
                try {
                    service.deleteFile(original.getId());
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file delete failed for student {}", original.getId(), ex);
                    append(I18n.t("student.file.delete.error", ex.getMessage()));
                }
            }
            if (selectedSingleFile != null) {
                try {
                    ResponseEntity<StudentDto> fileResp =
                            service.uploadFile(original.getId(), selectedSingleFile);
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

            /* ── 3. Multi files (staged) ──────────────────────────── */
            int uploadedMulti = 0;
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<StudentLinkedFileDto>> upResp =
                            service.uploadAdditionalFile(original.getId(), pending.toMultipartFile());
                    if (upResp.getStatusCode().is2xxSuccessful() && upResp.getBody() != null) {
                        uploadedMulti += upResp.getBody().size();
                    } else {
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