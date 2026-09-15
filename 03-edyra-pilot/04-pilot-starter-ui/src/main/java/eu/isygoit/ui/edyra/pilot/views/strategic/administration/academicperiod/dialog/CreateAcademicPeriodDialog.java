package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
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
public class CreateAcademicPeriodDialog extends BaseActionDialog {

    private final AcademicPeriodsPanel parentView;
    private final AcademicPeriodUnifiedService service;
    private final SchoolYearFacadeServiceApi schoolYearService;
    private final Runnable onSuccess;

    private TextField nameField;
    private final List<PendingFile> pendingFiles = new ArrayList<>();
    private TextField codeField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private ComboBox<IEnumAcademicPeriodType.Types> typeCombo;
    private Checkbox activeCheckbox;
    private ComboBox<SchoolYearDto> schoolYearCombo;
    private Upload fileUpload;
    private VerticalLayout fileListLayout;

    public CreateAcademicPeriodDialog(AcademicPeriodsPanel parentView,
                                      AcademicPeriodUnifiedService service,
                                      SchoolYearFacadeServiceApi schoolYearService,
                                      Runnable onSuccess) {
        super(I18n.t("period.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.schoolYearService = schoolYearService;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("period.dialog.create.button"));
        setWidth("700px");
        buildForm();
    }

    // ------------------------------------------------------------------
    // Form construction
    // ------------------------------------------------------------------

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        // Identification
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

        // Classification
        typeCombo = new ComboBox<>(I18n.t("period.field.type"));
        typeCombo.setItems(IEnumAcademicPeriodType.Types.values());
        typeCombo.setItemLabelGenerator(this::translateType);
        typeCombo.setRequired(true);
        typeCombo.setClearButtonVisible(true);

        startDatePicker = new DatePicker(I18n.t("period.field.start"));
        startDatePicker.setRequired(true);

        endDatePicker = new DatePicker(I18n.t("period.field.end"));
        endDatePicker.setRequired(true);

        // School year
        schoolYearCombo = new ComboBox<>(I18n.t("period.field.schoolYear"));
        schoolYearCombo.setItems(loadSchoolYears());
        schoolYearCombo.setItemLabelGenerator(SchoolYearDto::getName);
        schoolYearCombo.setRequired(true);
        schoolYearCombo.setClearButtonVisible(true);

        // Status
        activeCheckbox = new Checkbox(I18n.t("period.field.active"));
        activeCheckbox.setValue(true);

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
            AcademicPeriodDto newPeriod = AcademicPeriodDto.builder()
                    .name(nameField.getValue().trim())
                    .code(codeField.getValue().trim().toUpperCase(Locale.ROOT))
                    .type(typeCombo.getValue())
                    .startDate(startDatePicker.getValue())
                    .endDate(endDatePicker.getValue())
                    .schoolYear(schoolYearCombo.getValue().getCode())   // ← store the CODE
                    .active(activeCheckbox.getValue())
                    .build();

            ResponseEntity<AcademicPeriodDto> createResponse = service.create(newPeriod);
            if (!createResponse.getStatusCode().is2xxSuccessful()
                    || createResponse.getBody() == null
                    || createResponse.getBody().getId() == null) {
                append(I18n.t("period.dialog.create.error", "HTTP " + createResponse.getStatusCode()));
                return false;
            }

            Long createdId = createResponse.getBody().getId();

            if (pendingFiles.isEmpty()) {
                append(I18n.t("period.dialog.create.success"));
                return true;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile pending : pendingFiles) {
                try {
                    ResponseEntity<List<AcademicPeriodLinkedFileDto>> uploadResp =
                            service.uploadAdditionalFile(createdId, pending.toMultipartFile());
                    if (uploadResp.getStatusCode().is2xxSuccessful() && uploadResp.getBody() != null) {
                        uploaded += uploadResp.getBody().size();
                    } else {
                        failed++;
                        append(I18n.t("period.upload.error", uploadResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failed++;
                    log.error("Failed to upload file {}", pending.name, ex);
                    append(I18n.t("period.upload.error", ex.getMessage()));
                }
            }
            pendingFiles.clear();
            refreshFileList();

            if (failed == 0) {
                append(I18n.t("period.dialog.create.success.with.files", uploaded));
            } else {
                append(I18n.t("period.dialog.create.success.but.upload.failed", failed));
            }
            return true;

        } catch (Exception e) {
            log.error("Error creating academic period", e);
            append(I18n.t("period.dialog.create.error", e.getMessage()));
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