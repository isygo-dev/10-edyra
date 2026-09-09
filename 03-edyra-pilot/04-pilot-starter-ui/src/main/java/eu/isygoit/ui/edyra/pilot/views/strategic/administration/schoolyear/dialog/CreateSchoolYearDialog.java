package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import com.vaadin.flow.component.Unit;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class CreateSchoolYearDialog extends BaseActionDialog {

    private final SchoolYearsPanel parentView;
    private final SchoolYearUnifiedService service;
    private final Runnable onSuccess;

    private TextField nameField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private Upload fileUpload;
    private final List<SchoolYearLinkedFileDto> uploadedFiles = new ArrayList<>();
    // Tracks MIME type per uploaded file name, since MultiFileMemoryBuffer only exposes file names.
    private final Map<String, String> fileMimeTypes = new LinkedHashMap<>();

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

        // File upload section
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
        fileUpload.setAcceptedFileTypes("application/pdf", "image/*", "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        fileUpload.setDropLabel(new Span(I18n.t("school.year.upload.drop.label")));
        fileUpload.addSucceededListener(event -> {
            // Files are uploaded on creation; just remember the MIME type per file name for later.
            fileMimeTypes.put(event.getFileName(), event.getMIMEType());
        });
        fileUpload.addFileRejectedListener(event -> {
            append(I18n.t("school.year.upload.rejected", event.getErrorMessage()));
        });

        Button clearFilesBtn = new Button(I18n.t("school.year.upload.clear"), VaadinIcon.TRASH.create());
        clearFilesBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        clearFilesBtn.addClickListener(e -> {
            fileUpload.clearFileList();
            fileMimeTypes.clear();
            uploadedFiles.clear();
        });

        HorizontalLayout uploadControls = new HorizontalLayout(fileUpload, clearFilesBtn);
        uploadControls.setAlignItems(FlexComponent.Alignment.CENTER);

        section.add(sectionTitle, uploadControls);
        return section;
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
            // 1. Create the school year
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

            // 2. Upload files if any
            MultiFileMemoryBuffer buffer = (MultiFileMemoryBuffer) fileUpload.getReceiver();
            Collection<String> fileNames = buffer.getFiles();
            if (fileNames.isEmpty()) {
                append(I18n.t("school.year.dialog.create.success"));
                return true;
            }

            // Convert buffered files to MultipartFile[]
            MultipartFile[] multipartFiles = fileNames.stream()
                    .map(fileName -> {
                        try {
                            byte[] content = buffer.getInputStream(fileName).readAllBytes();
                            String mimeType = fileMimeTypes.getOrDefault(fileName, "application/octet-stream");
                            return new ByteArrayMultipartFile(fileName, fileName, mimeType, content);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .toArray(MultipartFile[]::new);

            ResponseEntity<List<SchoolYearLinkedFileDto>> uploadResponse =
                    service.uploadAdditionalFiles(createdYear.getId(), multipartFiles);

            if (uploadResponse.getStatusCode().is2xxSuccessful() && uploadResponse.getBody() != null) {
                uploadedFiles.addAll(uploadResponse.getBody());
                append(I18n.t("school.year.dialog.create.success.with.files", uploadedFiles.size()));
            } else {
                append(I18n.t("school.year.dialog.create.success.but.upload.failed",
                        uploadResponse.getStatusCode()));
                // Still consider successful creation
                return true;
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

    // Helper MultipartFile implementation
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