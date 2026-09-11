package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolYearsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.CharacterIterator;
import java.text.StringCharacterIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Slf4j
public class CreateSchoolYearDialog extends BaseActionDialog {

    private final SchoolYearsPanel parentView;
    private final SchoolYearUnifiedService service;
    private final Runnable onSuccess;

    private TextField nameField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private Upload fileUpload;
    private VerticalLayout fileListLayout;

    /** Files buffered locally – uploaded only when the user clicks Create. */
    private final List<PendingFile> pendingFiles = new ArrayList<>();

    public CreateSchoolYearDialog(SchoolYearsPanel parentView, SchoolYearUnifiedService service, Runnable onSuccess) {
        super(I18n.t("school.year.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("school.year.dialog.create.button"));
        setWidth("600px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("school.year.field.name"));
        nameField.setRequired(true);
        nameField.setPlaceholder(I18n.t("school.year.field.name.placeholder"));

        startDatePicker = new DatePicker(I18n.t("school.year.field.start"));
        startDatePicker.setRequired(true);

        endDatePicker = new DatePicker(I18n.t("school.year.field.end"));
        endDatePicker.setRequired(true);

        VerticalLayout uploadSection = buildFileUploadSection();
        form.add(nameField, startDatePicker, endDatePicker, uploadSection);
        add(form);
    }

    private VerticalLayout buildFileUploadSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);

        Span sectionTitle = new Span(I18n.t("school.year.field.additional.files"));
        sectionTitle.addClassName("font-bold");

        MultiFileMemoryBuffer buffer = new MultiFileMemoryBuffer();
        fileUpload = new Upload(buffer);
        fileUpload.setMaxFiles(10);
        fileUpload.setAcceptedFileTypes(
                "application/pdf", "image/*",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );
        fileUpload.setDropLabel(new Span(I18n.t("school.year.upload.drop.label")));
        // Hide the built-in file list – we render our own custom list below
        fileUpload.addClassName("hide-upload-file-list");
        fileUpload.addClassName("upload-dragger");
        fileUpload.getStyle()
                .set("border", "2px dashed var(--lumo-primary-color-50pct)")
                .set("borderRadius", "var(--lumo-border-radius)")
                .set("padding", "var(--lumo-space-m)");

        fileUpload.addSucceededListener(event -> {
            // Buffer the file locally – do NOT upload yet
            MultiFileMemoryBuffer buf = (MultiFileMemoryBuffer) fileUpload.getReceiver();
            try {
                byte[] content = buf.getInputStream(event.getFileName()).readAllBytes();
                pendingFiles.add(new PendingFile(
                        event.getFileName(),
                        event.getMIMEType(),
                        content
                ));
                refreshFileList();
                // Reset the upload component so the next file can be queued
                fileUpload.clearFileList();
            } catch (IOException e) {
                log.error("Error buffering file {}", event.getFileName(), e);
                append(I18n.t("school.year.upload.error", e.getMessage()));
            }
        });
        fileUpload.addFileRejectedListener(event -> {
            append(I18n.t("school.year.upload.rejected", event.getErrorMessage()));
        });

        // Custom file list (pending files only in Create dialog)
        fileListLayout = new VerticalLayout();
        fileListLayout.setSpacing(true);
        fileListLayout.setPadding(false);
        fileListLayout.setVisible(false);

        section.add(sectionTitle, fileUpload, fileListLayout);
        return section;
    }

    private void refreshFileList() {
        fileListLayout.removeAll();
        if (pendingFiles.isEmpty()) {
            fileListLayout.setVisible(false);
            return;
        }
        fileListLayout.setVisible(true);

        for (PendingFile pending : pendingFiles) {
            fileListLayout.add(createPendingFileRow(pending));
        }
    }

    /** Row for a file waiting to be uploaded: pending chip + remove action. */
    private HorizontalLayout createPendingFileRow(PendingFile pending) {
        HorizontalLayout row = baseFileRow();

        Icon fileIcon = getFileIcon(pending.mimeType);
        fileIcon.setSize("24px");
        fileIcon.getStyle().set("color", "var(--lumo-primary-text-color)");

        Span fileName = buildFileNameSpan(pending.name);

        Span fileSize = new Span(formatFileSize((long) pending.content.length));
        fileSize.getStyle()
                .set("color", "var(--lumo-secondary-text-color)")
                .set("fontSize", "var(--lumo-font-size-s)");

        Span pendingChip = new Span(I18n.t("school.year.file.pending"));
        pendingChip.addClassName("status-chip");
        pendingChip.addClassName("status-chip--warning");
        pendingChip.getElement().setAttribute("title", I18n.t("school.year.file.pending.tooltip"));

        Button removeBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removeBtn.setTooltipText(I18n.t("school.year.file.remove.pending"));
        removeBtn.addClickListener(e -> {
            pendingFiles.remove(pending);
            refreshFileList();
        });

        row.add(fileIcon, fileName, fileSize, pendingChip, removeBtn);
        row.expand(fileName);
        return row;
    }

    private HorizontalLayout baseFileRow() {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");
        row.getStyle()
                .set("padding", "var(--lumo-space-s) var(--lumo-space-m)")
                .set("borderBottom", "1px solid var(--lumo-contrast-10pct)")
                .set("transition", "background-color 0.2s");
        return row;
    }

    private Span buildFileNameSpan(String name) {
        Span fileName = new Span(name);
        fileName.getStyle()
                .set("flex", "1")
                .set("fontWeight", "500")
                .set("overflow", "hidden")
                .set("textOverflow", "ellipsis")
                .set("whiteSpace", "nowrap");
        fileName.setTitle(name);
        return fileName;
    }

    private Icon getFileIcon(String mimetype) {
        if (mimetype == null) return VaadinIcon.FILE.create();
        if (mimetype.startsWith("image/")) return VaadinIcon.PICTURE.create();
        if (mimetype.equals("application/pdf")) return VaadinIcon.FILE.create();
        if (mimetype.contains("word") || mimetype.contains("document")) return VaadinIcon.FILE_TEXT.create();
        if (mimetype.contains("excel") || mimetype.contains("spreadsheet")) return VaadinIcon.TABLE.create();
        return VaadinIcon.FILE.create();
    }

    private String formatFileSize(Long size) {
        if (size == null || size <= 0) return "0 B";
        long bytes = size;
        double absBytes = Math.abs(bytes);
        if (absBytes < 1024) return bytes + " B";
        long value = (long) absBytes;
        CharacterIterator ci = new StringCharacterIterator("KMGTPE");
        for (int i = 0; i < 6; i++) {
            value /= 1024;
            if (value < 1024) {
                return String.format(Locale.US, "%.1f %cB",
                        (i == 0 ? (bytes / 1024.0) : (bytes / Math.pow(1024, i + 1))), ci.current());
            }
            ci.next();
        }
        return String.format(Locale.US, "%.1f EB", bytes / Math.pow(1024, 7));
    }

    @Override
    protected boolean onOk() {
        // ---- Validation ----
        if (nameField.getValue().isBlank()) {
            append(I18n.t("school.year.error.name.required"));
            return false;
        }
        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            append(I18n.t("school.year.error.dates.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("school.year.error.end.before.start"));
            return false;
        }

        parentView.showLoading(true);
        try {
            // ---- 1. Create the school year ----
            SchoolYearDto newYear = SchoolYearDto.builder()
                    .name(nameField.getValue().trim())
                    .startDate(startDatePicker.getValue())
                    .endDate(endDatePicker.getValue())
                    .active(false)
                    .build();

            ResponseEntity<SchoolYearDto> createResponse = service.create(newYear);
            if (!createResponse.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.year.dialog.create.error", "HTTP " + createResponse.getStatusCode()));
                return false;
            }

            SchoolYearDto createdYear = createResponse.getBody();
            if (createdYear == null || createdYear.getId() == null) {
                append(I18n.t("school.year.dialog.create.error", "No ID returned"));
                return false;
            }

            // ---- 2. Upload buffered files (if any) ----
            if (pendingFiles.isEmpty()) {
                append(I18n.t("school.year.dialog.create.success"));
                return true;
            }

            List<SchoolYearLinkedFileDto> uploaded = new ArrayList<>();
            int failed = 0;
            for (PendingFile pending : pendingFiles) {
                try {
                    MultipartFile multipartFile = new ByteArrayMultipartFile(
                            pending.name,
                            pending.name,
                            pending.mimeType,
                            pending.content
                    );
                    ResponseEntity<List<SchoolYearLinkedFileDto>> uploadResp =
                            service.uploadAdditionalFile(createdYear.getId(), multipartFile);
                    if (uploadResp.getStatusCode().is2xxSuccessful() && uploadResp.getBody() != null) {
                        uploaded.addAll(uploadResp.getBody());
                    } else {
                        failed++;
                        append(I18n.t("school.year.upload.error", uploadResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failed++;
                    log.error("Failed to upload file {}", pending.name, ex);
                    append(I18n.t("school.year.upload.error", ex.getMessage()));
                }
            }
            pendingFiles.clear();
            refreshFileList();

            if (failed == 0) {
                append(I18n.t("school.year.dialog.create.success.with.files", uploaded.size()));
            } else {
                append(I18n.t("school.year.dialog.create.success.but.upload.failed", failed));
            }
            return true;

        } catch (Exception e) {
            log.error("Error creating school year", e);
            append(I18n.t("school.year.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Represents a file selected by the user but not yet uploaded to the server. */
    private static class PendingFile {
        final String name;
        final String mimeType;
        final byte[] content;

        PendingFile(String name, String mimeType, byte[] content) {
            this.name = name;
            this.mimeType = mimeType;
            this.content = content;
        }
    }

    /** Simple MultipartFile wrapper backed by a byte array. */
    private static class ByteArrayMultipartFile implements MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        public ByteArrayMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content;
        }

        @Override public String getName() { return name; }
        @Override public String getOriginalFilename() { return originalFilename; }
        @Override public String getContentType() { return contentType; }
        @Override public boolean isEmpty() { return content.length == 0; }
        @Override public long getSize() { return content.length; }
        @Override public byte[] getBytes() throws IOException { return content; }
        @Override public InputStream getInputStream() throws IOException { return new ByteArrayInputStream(content); }
        @Override public void transferTo(File dest) throws IOException, IllegalStateException {
            throw new UnsupportedOperationException("Not implemented");
        }
    }
}