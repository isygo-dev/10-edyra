package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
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
import eu.isygoit.api.AcademicPeriodUnifiedService;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.AcademicPeriodsPanel;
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
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class UpdateAcademicPeriodDialog extends BaseActionDialog {

    private final AcademicPeriodsPanel parentView;
    private final AcademicPeriodUnifiedService service;
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final AcademicPeriodDto original;
    private final Runnable onSuccess;

    private TextField nameField;
    private final List<AcademicPeriodLinkedFileDto> existingFiles = new ArrayList<>();
    private final List<PendingFile> pendingFiles = new ArrayList<>();
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private TextField codeField;
    private Checkbox activeCheckbox;
    private ComboBox<IEnumAcademicPeriodType.Types> typeCombo;
    private ComboBox<SchoolYearDto> schoolYearCombo;
    private Upload fileUpload;
    private VerticalLayout fileListLayout;

    public UpdateAcademicPeriodDialog(AcademicPeriodsPanel parentView,
                                      AcademicPeriodUnifiedService service,
                                      SchoolYearFacadeServiceApi schoolYearService,
                                      AcademicPeriodDto original,
                                      Runnable onSuccess) {
        super(I18n.t("period.dialog.update.title", original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("period.dialog.update.button"));
        setWidth("700px");
        buildForm();
        prefill();
        loadExistingFiles();
    }

    // ------------------------------------------------------------------
    // Form construction
    // ------------------------------------------------------------------

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("period.field.name"));
        nameField.setRequired(true);
        nameField.setMaxLength(50);
        nameField.setClearButtonVisible(true);

        codeField = new TextField(I18n.t("period.field.code"));
        codeField.setRequired(true);
        codeField.setMaxLength(20);
        codeField.setHelperText(I18n.t("period.field.code.help"));
        codeField.setAllowedCharPattern("[A-Za-z0-9_-]");
        codeField.setClearButtonVisible(true);

        typeCombo = new ComboBox<>(I18n.t("period.field.type"));
        typeCombo.setItems(IEnumAcademicPeriodType.Types.values());
        typeCombo.setItemLabelGenerator(this::translateType);
        typeCombo.setRequired(true);
        typeCombo.setClearButtonVisible(true);

        startDatePicker = new DatePicker(I18n.t("period.field.start"));
        startDatePicker.setRequired(true);

        endDatePicker = new DatePicker(I18n.t("period.field.end"));
        endDatePicker.setRequired(true);

        schoolYearCombo = new ComboBox<>(I18n.t("period.field.schoolYear"));
        schoolYearCombo.setItems(loadSchoolYears());
        schoolYearCombo.setItemLabelGenerator(SchoolYearDto::getName);
        schoolYearCombo.setRequired(true);
        schoolYearCombo.setClearButtonVisible(true);

        activeCheckbox = new Checkbox(I18n.t("period.field.active"));

        form.add(nameField, codeField, typeCombo, startDatePicker, endDatePicker,
                schoolYearCombo, activeCheckbox, buildFileUploadSection());
        add(form);
    }

    private List<SchoolYearDto> loadSchoolYears() {
        if (schoolYearService == null) return List.of();
        try {
            ResponseEntity<List<SchoolYearDto>> response = schoolYearService.findAllList();
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            log.warn("Failed to load school years", e);
        }
        return List.of();
    }

    private String translateType(IEnumAcademicPeriodType.Types type) {
        return I18n.t("academic.period.type." + type.name().toLowerCase());
    }

    // ------------------------------------------------------------------
    // File upload section
    // ------------------------------------------------------------------

    private VerticalLayout buildFileUploadSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);
        section.addClassName("files-section");

        Span sectionTitle = new Span(I18n.t("period.field.additional.files"));
        sectionTitle.addClassName("files-section__title");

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
        fileUpload.setDropLabel(new Span(I18n.t("period.upload.drop.label")));
        fileUpload.addClassName("upload-dragger");
        fileUpload.addClassName("hide-upload-file-list");

        fileUpload.addSucceededListener(event -> {
            MultiFileMemoryBuffer buf = (MultiFileMemoryBuffer) fileUpload.getReceiver();
            try {
                byte[] content = buf.getInputStream(event.getFileName()).readAllBytes();
                pendingFiles.add(new PendingFile(event.getFileName(), event.getMIMEType(), content));
                refreshFileList();
                fileUpload.clearFileList();
            } catch (IOException e) {
                log.error("Error buffering file {}", event.getFileName(), e);
                append(I18n.t("period.upload.error", e.getMessage()));
            }
        });
        fileUpload.addFileRejectedListener(event ->
                append(I18n.t("period.upload.rejected", event.getErrorMessage())));

        fileListLayout = new VerticalLayout();
        fileListLayout.setSpacing(false);
        fileListLayout.setPadding(false);
        fileListLayout.setWidthFull();
        fileListLayout.addClassName("files-section__list");
        fileListLayout.setVisible(false);

        section.add(sectionTitle, fileUpload, fileListLayout);
        return section;
    }

    private void loadExistingFiles() {
        if (original.getAdditionalFiles() != null) {
            existingFiles.addAll(original.getAdditionalFiles());
            refreshFileList();
        }
    }

    private void refreshFileList() {
        fileListLayout.removeAll();
        if (existingFiles.isEmpty() && pendingFiles.isEmpty()) {
            fileListLayout.setVisible(false);
            return;
        }
        fileListLayout.setVisible(true);
        for (PendingFile pending : pendingFiles) {
            fileListLayout.add(createPendingFileRow(pending));
        }
        for (AcademicPeriodLinkedFileDto fileDto : existingFiles) {
            fileListLayout.add(createExistingFileRow(fileDto));
        }
    }

    private HorizontalLayout createExistingFileRow(AcademicPeriodLinkedFileDto fileDto) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");

        Icon fileIcon = getFileIcon(fileDto.getMimetype());
        fileIcon.addClassName("file-row__icon");

        Span fileName = new Span(fileDto.getOriginalFileName());
        fileName.addClassName("file-row__name");
        fileName.setTitle(fileDto.getOriginalFileName());

        Span fileSize = new Span(formatFileSize(fileDto.getSize()));
        fileSize.addClassName("file-row__size");

        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        actions.addClassName("file-row__actions");

        Anchor downloadLink = new Anchor(
                new StreamResource(fileDto.getOriginalFileName(),
                        () -> {
                            ResponseEntity<Resource> response =
                                    service.download(original.getId(), fileDto.getId(), fileDto.getVersion());
                            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                                try {
                                    return response.getBody().getInputStream();
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                            throw new RuntimeException(I18n.t("period.download.failed"));
                        }),
                ""
        );
        Icon downloadIcon = VaadinIcon.DOWNLOAD.create();
        downloadIcon.addClassName("file-row__download-icon");
        downloadLink.add(downloadIcon);
        downloadLink.setTarget("_blank");
        downloadLink.addClassName("file-row__download");
        downloadLink.getElement().setAttribute("title", I18n.t("period.download.tooltip"));
        actions.add(downloadLink);

        Button deleteBtn = new Button(VaadinIcon.TRASH.create());
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY_INLINE);
        deleteBtn.setTooltipText(I18n.t("period.delete.tooltip"));
        deleteBtn.addClickListener(e -> {
            parentView.showLoading(true);
            try {
                ResponseEntity<Boolean> delResponse =
                        service.deleteAdditionalFile(original.getId(), fileDto.getId());
                if (delResponse.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(delResponse.getBody())) {
                    existingFiles.remove(fileDto);
                    refreshFileList();
                    append(I18n.t("period.file.deleted"));
                } else {
                    append(I18n.t("period.file.delete.error", delResponse.getStatusCode()));
                }
            } catch (Exception ex) {
                log.error("Failed to delete file {}", fileDto.getId(), ex);
                append(I18n.t("period.file.delete.error", ex.getMessage()));
            } finally {
                parentView.showLoading(false);
            }
        });
        actions.add(deleteBtn);

        row.add(fileIcon, fileName, fileSize, actions);
        row.expand(fileName);
        return row;
    }

    private HorizontalLayout createPendingFileRow(PendingFile pending) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");

        Icon fileIcon = getFileIcon(pending.mimeType);
        fileIcon.addClassName("file-row__icon");

        Span fileName = new Span(pending.name);
        fileName.addClassName("file-row__name");
        fileName.setTitle(pending.name);

        Span fileSize = new Span(formatFileSize((long) pending.content.length));
        fileSize.addClassName("file-row__size");

        Span pendingChip = new Span(I18n.t("period.file.pending"));
        pendingChip.addClassName("status-chip");
        pendingChip.addClassName("status-chip--pending");
        pendingChip.getElement().setAttribute("title", I18n.t("period.file.pending.tooltip"));

        Button removeBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removeBtn.setTooltipText(I18n.t("period.file.remove.pending"));
        removeBtn.addClickListener(e -> {
            pendingFiles.remove(pending);
            refreshFileList();
        });

        row.add(fileIcon, fileName, fileSize, pendingChip, removeBtn);
        row.expand(fileName);
        return row;
    }

    private Icon getFileIcon(String mimetype) {
        if (mimetype == null) return VaadinIcon.FILE.create();
        if (mimetype.startsWith("image/")) return VaadinIcon.PICTURE.create();
        if (mimetype.equals("application/pdf")) return VaadinIcon.FILE_O.create();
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

    // ------------------------------------------------------------------
    // Prefill
    // ------------------------------------------------------------------

    private void prefill() {
        nameField.setValue(original.getName() != null ? original.getName() : "");
        codeField.setValue(original.getCode() != null ? original.getCode() : "");
        typeCombo.setValue(original.getType());
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());
        activeCheckbox.setValue(original.getActive() != null && original.getActive());

        // Resolve the combo selection by matching the school year code
        String code = original.getSchoolYear();
        if (code != null && !code.isBlank()) {
            schoolYearCombo.getListDataView().getItems()
                    .filter(y -> code.equals(y.getCode()))
                    .findFirst()
                    .ifPresent(schoolYearCombo::setValue);
        }
    }

    // ------------------------------------------------------------------
    // Save
    // ------------------------------------------------------------------

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank() || codeField.getValue().isBlank()
                || typeCombo.getValue() == null
                || startDatePicker.getValue() == null || endDatePicker.getValue() == null
                || schoolYearCombo.getValue() == null) {
            append(I18n.t("period.error.fields.required"));
            return false;
        }
        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            append(I18n.t("period.error.end.before.start"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setCode(codeField.getValue().trim().toUpperCase(Locale.ROOT));
            original.setType(typeCombo.getValue());
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setSchoolYear(schoolYearCombo.getValue().getCode());   // ← store the CODE
            original.setActive(activeCheckbox.getValue());

            ResponseEntity<AcademicPeriodDto> response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("period.dialog.update.error", "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploadedCount = 0;
            for (PendingFile pending : pendingFiles) {
                try {
                    ResponseEntity<List<AcademicPeriodLinkedFileDto>> uploadResp =
                            service.uploadAdditionalFile(original.getId(), pending.toMultipartFile());
                    if (uploadResp.getStatusCode().is2xxSuccessful() && uploadResp.getBody() != null) {
                        existingFiles.addAll(uploadResp.getBody());
                        uploadedCount += uploadResp.getBody().size();
                    } else {
                        append(I18n.t("period.upload.error", uploadResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    log.error("Failed to upload pending file {}", pending.name, ex);
                    append(I18n.t("period.upload.error", ex.getMessage()));
                }
            }
            pendingFiles.clear();
            refreshFileList();

            if (uploadedCount > 0) {
                append(I18n.t("period.dialog.update.success.with.files", uploadedCount));
            } else {
                append(I18n.t("period.dialog.update.success"));
            }
            return true;

        } catch (Exception e) {
            log.error("Error updating academic period", e);
            append(I18n.t("period.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    // ------------------------------------------------------------------
    // Inner types
    // ------------------------------------------------------------------

    private static class PendingFile {
        final String name;
        final String mimeType;
        final byte[] content;

        PendingFile(String name, String mimeType, byte[] content) {
            this.name = name;
            this.mimeType = mimeType;
            this.content = content;
        }

        MultipartFile toMultipartFile() {
            return new ByteArrayMultipartFile(name, name, mimeType, content);
        }
    }

    private static class ByteArrayMultipartFile implements MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        ByteArrayMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(File dest) {
            throw new UnsupportedOperationException("Not implemented");
        }
    }
}