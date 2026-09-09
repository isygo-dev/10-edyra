package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Span;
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
import java.util.ArrayList;
import java.util.List;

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

        // File upload section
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
        fileUpload.setAcceptedFileTypes("application/pdf", "image/*", "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        fileUpload.setDropLabel(new Span(I18n.t("school.year.upload.drop.label")));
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

        // File list display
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
            HorizontalLayout row = new HorizontalLayout();
            row.setAlignItems(FlexComponent.Alignment.CENTER);
            row.setSpacing(true);
            row.setWidthFull();

            Span fileName = new Span(fileDto.getOriginalFileName());
            fileName.getStyle().set("flex", "1");

            // Download link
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
            downloadLink.add(VaadinIcon.DOWNLOAD.create());
            downloadLink.setTarget("_blank");

            // Delete button
            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY_INLINE);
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

            row.add(fileName, downloadLink, deleteBtn);
            fileListLayout.add(row);
        }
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

    // Helper MultipartFile (same as in Create dialog)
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