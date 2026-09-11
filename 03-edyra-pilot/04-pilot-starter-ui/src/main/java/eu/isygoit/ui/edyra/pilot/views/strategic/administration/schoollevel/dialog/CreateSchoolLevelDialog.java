package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import eu.isygoit.api.SchoolLevelUnifiedService;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.enums.IEnumSchoolCycle;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolLevelsPanel;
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
public class CreateSchoolLevelDialog extends BaseActionDialog {

    private final SchoolLevelsPanel parentView;
    private final SchoolLevelUnifiedService service;

    private TextField nameField;
    private TextField codeField;
    private TextField descriptionField;
    private ComboBox<IEnumSchoolCycle.Types> cycleCombo;
    private IntegerField orderField;
    private IntegerField minAgeField;
    private IntegerField maxAgeField;
    private TextField startGradeField;
    private TextField endGradeField;
    private IntegerField capacityField;
    private TextField colorCodeField;
    private TextField iconField;
    private Checkbox activeCheckbox;
    private Upload fileUpload;
    private VerticalLayout fileListLayout;

    private final List<PendingFile> pendingFiles = new ArrayList<>();

    public CreateSchoolLevelDialog(SchoolLevelsPanel parentView, SchoolLevelUnifiedService service, Runnable onSuccess) {
        super(I18n.t("school.level.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;

        setOkButtonText(I18n.t("school.level.dialog.create.button"));
        setWidth("700px");
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        nameField = new TextField(I18n.t("school.level.field.name"));
        nameField.setRequired(true);

        codeField = new TextField(I18n.t("school.level.field.code"));
        codeField.setRequired(true);

        descriptionField = new TextField(I18n.t("school.level.field.description"));

        cycleCombo = new ComboBox<>(I18n.t("school.level.field.cycle"));
        cycleCombo.setItems(IEnumSchoolCycle.Types.values());
        cycleCombo.setRequired(true);

        orderField = new IntegerField(I18n.t("school.level.field.order"));
        orderField.setRequired(true);

        minAgeField = new IntegerField(I18n.t("school.level.field.minAge"));
        maxAgeField = new IntegerField(I18n.t("school.level.field.maxAge"));
        startGradeField = new TextField(I18n.t("school.level.field.startGrade"));
        endGradeField = new TextField(I18n.t("school.level.field.endGrade"));
        capacityField = new IntegerField(I18n.t("school.level.field.capacity"));
        colorCodeField = new TextField(I18n.t("school.level.field.colorCode"));
        iconField = new TextField(I18n.t("school.level.field.icon"));
        activeCheckbox = new Checkbox(I18n.t("school.level.field.active"));
        activeCheckbox.setValue(true);

        form.add(nameField, codeField, descriptionField, cycleCombo, orderField,
                minAgeField, maxAgeField, startGradeField, endGradeField,
                capacityField, colorCodeField, iconField, activeCheckbox,
                buildFileUploadSection());
        add(form);
    }

    private VerticalLayout buildFileUploadSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);
        section.addClassName("files-section");

        Span sectionTitle = new Span(I18n.t("school.level.field.additional.files"));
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
        fileUpload.setDropLabel(new Span(I18n.t("school.level.upload.drop.label")));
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
                append(I18n.t("school.level.upload.error", e.getMessage()));
            }
        });
        fileUpload.addFileRejectedListener(event ->
                append(I18n.t("school.level.upload.rejected", event.getErrorMessage())));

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
        if (pendingFiles.isEmpty()) { fileListLayout.setVisible(false); return; }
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

        Span pendingChip = new Span(I18n.t("school.level.file.pending"));
        pendingChip.addClassName("status-chip");
        pendingChip.addClassName("status-chip--pending");
        pendingChip.getElement().setAttribute("title", I18n.t("school.level.file.pending.tooltip"));

        Button removeBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removeBtn.setTooltipText(I18n.t("school.level.file.remove.pending"));
        removeBtn.addClickListener(e -> { pendingFiles.remove(pending); refreshFileList(); });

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

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank() || codeField.getValue().isBlank()
                || cycleCombo.getValue() == null || orderField.getValue() == null) {
            append(I18n.t("school.level.error.fields.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            SchoolLevelDto newLevel = SchoolLevelDto.builder()
                    .name(nameField.getValue().trim())
                    .code(codeField.getValue().trim())
                    .description(descriptionField.getValue() != null ? descriptionField.getValue().trim() : null)
                    .cycle(cycleCombo.getValue())
                    .orderIndex(orderField.getValue())
                    .minAge(minAgeField.getValue())
                    .maxAge(maxAgeField.getValue())
                    .startGrade(startGradeField.getValue())
                    .endGrade(endGradeField.getValue())
                    .capacity(capacityField.getValue())
                    .colorCode(colorCodeField.getValue())
                    .icon(iconField.getValue())
                    .active(activeCheckbox.getValue())
                    .build();

            ResponseEntity<SchoolLevelDto> createResponse = service.create(newLevel);
            if (!createResponse.getStatusCode().is2xxSuccessful()
                    || createResponse.getBody() == null
                    || createResponse.getBody().getId() == null) {
                append(I18n.t("school.level.dialog.create.error", "HTTP " + createResponse.getStatusCode()));
                return false;
            }

            Long createdId = createResponse.getBody().getId();

            if (pendingFiles.isEmpty()) {
                append(I18n.t("school.level.dialog.create.success"));
                return true;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile pending : pendingFiles) {
                try {
                    ResponseEntity<List<SchoolLevelLinkedFileDto>> uploadResp =
                            service.uploadAdditionalFile(createdId, pending.toMultipartFile());
                    if (uploadResp.getStatusCode().is2xxSuccessful() && uploadResp.getBody() != null) {
                        uploaded += uploadResp.getBody().size();
                    } else {
                        failed++;
                        append(I18n.t("school.level.upload.error", uploadResp.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failed++;
                    log.error("Failed to upload file {}", pending.name, ex);
                    append(I18n.t("school.level.upload.error", ex.getMessage()));
                }
            }
            pendingFiles.clear();
            refreshFileList();

            if (failed == 0) {
                append(I18n.t("school.level.dialog.create.success.with.files", uploaded));
            } else {
                append(I18n.t("school.level.dialog.create.success.but.upload.failed", failed));
            }
            return true;

        } catch (Exception e) {
            log.error("Error creating school level", e);
            append(I18n.t("school.level.dialog.create.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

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

        @Override public String getName() { return name; }
        @Override public String getOriginalFilename() { return originalFilename; }
        @Override public String getContentType() { return contentType; }
        @Override public boolean isEmpty() { return content.length == 0; }
        @Override public long getSize() { return content.length; }
        @Override public byte[] getBytes() { return content; }
        @Override public InputStream getInputStream() { return new ByteArrayInputStream(content); }
        @Override public void transferTo(File dest) {
            throw new UnsupportedOperationException("Not implemented");
        }
    }
}