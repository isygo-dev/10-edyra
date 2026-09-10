package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.SchoolYearUnifiedService;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolYearsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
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
public class UpdateSchoolYearDialog extends BaseActionDialog {

    private final SchoolYearsPanel parentView;
    private final SchoolYearUnifiedService service;
    private final SchoolYearDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private Checkbox activeCheckbox;

    private Upload fileUpload;
    private VerticalLayout fileListLayout;
    private final List<SchoolYearLinkedFileDto> currentFiles = new ArrayList<>();

    public UpdateSchoolYearDialog(SchoolYearsPanel parentView, SchoolYearUnifiedService service,
                                  SchoolYearDto original, Runnable onSuccess) {
        super(I18n.t("school.year.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("school.year.dialog.update.button"));
        setWidth("700px");
        buildForm();
        prefill();
        loadExistingFiles();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("school.year.field.name"));
        nameField.setRequired(true);

        startDatePicker = new DatePicker(I18n.t("school.year.field.start"));
        startDatePicker.setRequired(true);

        endDatePicker = new DatePicker(I18n.t("school.year.field.end"));
        endDatePicker.setRequired(true);

        activeCheckbox = new Checkbox(I18n.t("school.year.field.active"));

        VerticalLayout uploadSection = buildFileUploadSection();

        form.add(nameField, startDatePicker, endDatePicker, activeCheckbox, uploadSection);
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
        fileUpload.addClassName("upload-dragger");
        fileUpload.getStyle()
                .set("border", "2px dashed var(--lumo-primary-color-50pct)")
                .set("borderRadius", "var(--lumo-border-radius)")
                .set("padding", "var(--lumo-space-m)");

        fileUpload.addSucceededListener(event -> {
            // Upload the file immediately after selection
            MultiFileMemoryBuffer buf = (MultiFileMemoryBuffer) fileUpload.getReceiver();
            try {
                byte[] content = buf.getInputStream(event.getFileName()).readAllBytes();
                MultipartFile multipartFile = new ByteArrayMultipartFile(
                        event.getFileName(),
                        event.getFileName(),
                        event.getMIMEType(),
                        content
                );
                ResponseEntity<List<SchoolYearLinkedFileDto>> response =
                        service.uploadAdditionalFile(original.getId(), multipartFile);
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    currentFiles.addAll(response.getBody());
                    refreshFileList();
                    append(I18n.t("school.year.upload.success"));
                } else {
                    append(I18n.t("school.year.upload.error", response.getStatusCode()));
                }
                fileUpload.clearFileList();
            } catch (IOException e) {
                log.error("Error uploading file", e);
                append(I18n.t("school.year.upload.error", e.getMessage()));
            }
        });
        fileUpload.addFileRejectedListener(event -> {
            append(I18n.t("school.year.upload.rejected", event.getErrorMessage()));
        });

        // File list
        fileListLayout = new VerticalLayout();
        fileListLayout.setSpacing(true);
        fileListLayout.setPadding(false);
        fileListLayout.setVisible(false);

        section.add(sectionTitle, fileUpload, fileListLayout);
        return section;
    }

    private void loadExistingFiles() {
        if (original.getAdditionalFiles() != null) {
            currentFiles.addAll(original.getAdditionalFiles());
            refreshFileList();
        }
    }

    private void refreshFileList() {
        fileListLayout.removeAll();
        if (currentFiles.isEmpty()) {
            fileListLayout.setVisible(false);
            return;
        }
        fileListLayout.setVisible(true);

        for (SchoolYearLinkedFileDto fileDto : currentFiles) {
            HorizontalLayout row = createFileRow(fileDto, true);
            fileListLayout.add(row);
        }
    }

    private HorizontalLayout createFileRow(SchoolYearLinkedFileDto fileDto, boolean showDelete) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");
        row.getStyle()
                .set("padding", "var(--lumo-space-s) var(--lumo-space-m)")
                .set("borderBottom", "1px solid var(--lumo-contrast-10pct)")
                .set("transition", "background-color 0.2s");

        // File icon
        Icon fileIcon = getFileIcon(fileDto.getMimetype());
        fileIcon.setSize("24px");
        fileIcon.getStyle().set("color", "var(--lumo-primary-text-color)");

        // File name with tooltip
        Span fileName = new Span(fileDto.getOriginalFileName());
        fileName.getStyle()
                .set("flex", "1")
                .set("fontWeight", "500")
                .set("overflow", "hidden")
                .set("textOverflow", "ellipsis")
                .set("whiteSpace", "nowrap");
        fileName.setTitle(fileDto.getOriginalFileName());

        // File size
        String sizeText = formatFileSize(fileDto.getSize());
        Span fileSize = new Span(sizeText);
        fileSize.getStyle()
                .set("color", "var(--lumo-secondary-text-color)")
                .set("fontSize", "var(--lumo-font-size-s)");

        // Actions
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);

        // Download
        Anchor downloadLink = new Anchor(
                new StreamResource(fileDto.getOriginalFileName(),
                        () -> {
                            ResponseEntity<Resource> response = service.download(original.getId(), fileDto.getId(), fileDto.getVersion());
                            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                                try {
                                    return response.getBody().getInputStream();
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            } else {
                                throw new RuntimeException(I18n.t("school.year.download.failed"));
                            }
                        }),
                ""
        );
        Icon downloadIcon = VaadinIcon.DOWNLOAD.create();
        downloadIcon.setSize("18px");
        downloadLink.add(downloadIcon);
        downloadLink.setTarget("_blank");
        downloadLink.getElement().setAttribute("title", I18n.t("school.year.download.tooltip"));
        actions.add(downloadLink);

        if (showDelete) {
            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY_INLINE);
            deleteBtn.setTooltipText(I18n.t("school.year.delete.tooltip"));
            deleteBtn.addClickListener(e -> {
                ResponseEntity<Boolean> delResponse = service.deleteAdditionalFile(original.getId(), fileDto.getId());
                if (delResponse.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(delResponse.getBody())) {
                    currentFiles.remove(fileDto);
                    refreshFileList();
                    append(I18n.t("school.year.file.deleted"));
                } else {
                    append(I18n.t("school.year.file.delete.error", delResponse.getStatusCode()));
                }
            });
            actions.add(deleteBtn);
        }

        row.add(fileIcon, fileName, fileSize, actions);
        row.expand(fileName);
        return row;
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
                return String.format(Locale.US, "%.1f %cB", (i == 0 ? (bytes / 1024.0) : (bytes / Math.pow(1024, i + 1))), ci.current());
            }
            ci.next();
        }
        return String.format(Locale.US, "%.1f EB", bytes / Math.pow(1024, 7));
    }

    private void prefill() {
        nameField.setValue(original.getName());
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());
        activeCheckbox.setValue(original.getActive() != null && original.getActive());
    }

    @Override
    protected boolean onOk() {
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
            original.setName(nameField.getValue().trim());
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setActive(activeCheckbox.getValue());
            // Keep additionalFiles in sync with currentFiles
            original.setAdditionalFiles(new ArrayList<>(currentFiles));

            ResponseEntity<SchoolYearDto> response = service.update(original.getId(), original);
            if (response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("school.year.dialog.update.success"));
                return true;
            } else {
                append(I18n.t("school.year.dialog.update.error", "HTTP " + response.getStatusCode()));
                return false;
            }
        } catch (Exception e) {
            log.error("Error updating school year", e);
            append(I18n.t("school.year.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    // Helper MultipartFile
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