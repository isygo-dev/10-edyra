package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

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
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Create dialog for {@link StudentDto}.
 *
 * <p>Supports:
 * <ul>
 *   <li>Image upload with cropping ({@link ImageCropperDialog}).</li>
 *   <li>Single primary document upload ({@code IFileEntity}).</li>
 *   <li>Additional multi-file upload ({@code IMultiFileEntity}), staged and
 *       flushed after {@code service.create(...)} returns an id.</li>
 * </ul>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class CreateStudentDialog extends BaseActionDialog {

    private final StudentView parentView;
    private final StudentFacadeServiceApi service;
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
    private Span singleFileNameSpan;
    private Button removeSingleFileBtn;
    private HorizontalLayout singleFileRow;

    /* ── Multi-file ──────────────────────────────────────────────── */
    private AdditionalFilesManager<StudentLinkedFileDto> filesManager;

    public CreateStudentDialog(StudentView parentView,
                               StudentFacadeServiceApi service,
                               Runnable onSuccess) {
        super(I18n.t("student.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("student.dialog.create.button"));
        setWidth("750px");
        setMaxWidth("95%");

        buildForm();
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
        firstNameField.setPlaceholder(I18n.t("student.field.first.name.placeholder"));
        firstNameField.setClearButtonVisible(true);

        lastNameField = new TextField(I18n.t("student.field.last.name"));
        lastNameField.setRequired(true);
        lastNameField.setPlaceholder(I18n.t("student.field.last.name.placeholder"));
        lastNameField.setClearButtonVisible(true);

        birthDatePicker = new DatePicker(I18n.t("student.field.birth.date"));
        birthDatePicker.setPlaceholder(I18n.t("student.field.birth.date.placeholder"));

        emailField = new EmailField(I18n.t("student.field.email"));
        emailField.setRequired(true);
        emailField.setPlaceholder(I18n.t("student.field.email.placeholder"));

        phoneField = new TextField(I18n.t("student.field.phone"));
        phoneField.setPlaceholder(I18n.t("student.field.phone.placeholder"));

        statusCombo = new ComboBox<>(I18n.t("student.field.status"));
        statusCombo.setItems(IEnumStudentStatus.Types.ACTIVE,
                IEnumStudentStatus.Types.GRADUATED,
                IEnumStudentStatus.Types.TRANSFERRED);
        statusCombo.setValue(IEnumStudentStatus.Types.ACTIVE);
        statusCombo.setRequired(true);

        enrollmentDatePicker = new DatePicker(I18n.t("student.field.enrollment.date"));
        enrollmentDatePicker.setValue(LocalDate.now());
        enrollmentDatePicker.setRequired(true);

        form.add(firstNameField, lastNameField, birthDatePicker,
                emailField, phoneField, statusCombo, enrollmentDatePicker);

        /* ── Media sections ─────────────────────────────────────── */
        form.add(buildImageSection(), buildSingleFileSection(), buildMultiFileSection());
        form.setColspan(form.getComponentAt(form.getComponentCount() - 3), 2);
        form.setColspan(form.getComponentAt(form.getComponentCount() - 2), 2);
        form.setColspan(form.getComponentAt(form.getComponentCount() - 1), 2);

        add(form);
    }

    /* ══════════════════════════════════════════════════════════════
     * Image section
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
     * Single file section
     * ══════════════════════════════════════════════════════════════ */

    private VerticalLayout buildSingleFileSection() {
        VerticalLayout section = new VerticalLayout();
        section.setPadding(false);
        section.setSpacing(true);
        section.setWidthFull();

        Span title = new Span(I18n.t("student.field.primary.document"));
        title.addClassName("files-section__title");

        singleFileBuffer = new MultiFileMemoryBuffer();
        singleFileUpload = new Upload(singleFileBuffer);
        singleFileUpload.setWidthFull();
        singleFileUpload.setMaxFiles(1);
        singleFileUpload.setAutoUpload(true);
        singleFileUpload.setMaxFileSize(20 * 1024 * 1024);
        singleFileUpload.setDropLabel(new Span(I18n.t("student.upload.drop.single")));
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

        removeSingleFileBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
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

        section.add(title, singleFileUpload, singleFileRow);
        return section;
    }

    /* ══════════════════════════════════════════════════════════════
     * Multi-file section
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
                .build();

        section.add(filesManager);
        return section;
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
            StudentDto newStudent = StudentDto.builder()
                    .firstName(firstNameField.getValue().trim())
                    .lastName(lastNameField.getValue().trim())
                    .birthDate(birthDatePicker.getValue())
                    .email(emailField.getValue().trim())
                    .phone(phoneField.getValue())
                    .status(statusCombo.getValue())
                    .enrollmentDate(enrollmentDatePicker.getValue())
                    .build();

            ResponseEntity<StudentDto> createResponse = service.create(newStudent);
            if (!createResponse.getStatusCode().is2xxSuccessful()
                    || createResponse.getBody() == null
                    || createResponse.getBody().getId() == null) {
                append(I18n.t("student.dialog.create.error",
                        "HTTP " + createResponse.getStatusCode()));
                return false;
            }

            Long createdId = createResponse.getBody().getId();
            int failures = 0;

            /* ── 1. Image ─────────────────────────────────────────── */
            if (selectedImageFile != null) {
                try {
                    ResponseEntity<StudentDto> imgResp =
                            service.uploadImage(createdId, selectedImageFile);
                    if (!imgResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("student.image.upload.error",
                                "HTTP " + imgResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Image upload failed for student {}", createdId, ex);
                    append(I18n.t("student.image.upload.error", ex.getMessage()));
                }
            }

            /* ── 2. Single file ───────────────────────────────────── */
            if (selectedSingleFile != null) {
                try {
                    ResponseEntity<StudentDto> fileResp =
                            service.uploadFile(createdId, selectedSingleFile);
                    if (!fileResp.getStatusCode().is2xxSuccessful()) {
                        failures++;
                        append(I18n.t("student.file.upload.error",
                                "HTTP " + fileResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Single file upload failed for student {}", createdId, ex);
                    append(I18n.t("student.file.upload.error", ex.getMessage()));
                }
            }

            /* ── 3. Multi files (staged) ──────────────────────────── */
            int uploadedMulti = 0;
            for (PendingFile pending : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<StudentLinkedFileDto>> upResp =
                            service.uploadAdditionalFile(createdId, pending.toMultipartFile());
                    if (upResp.getStatusCode().is2xxSuccessful() && upResp.getBody() != null) {
                        uploadedMulti += upResp.getBody().size();
                    } else {
                        failures++;
                        append(I18n.t("student.upload.error", upResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failures++;
                    log.error("Multi-file upload failed for student {}", createdId, ex);
                    append(I18n.t("student.upload.error", ex.getMessage()));
                }
            }
            filesManager.clearPendingFiles();

            if (failures == 0) {
                append(I18n.t("student.dialog.create.success"));
            } else {
                append(I18n.t("student.dialog.create.success.with.warnings", failures));
            }
            return true;

        } catch (Exception e) {
            log.error("Error creating student", e);
            append(I18n.t("student.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}