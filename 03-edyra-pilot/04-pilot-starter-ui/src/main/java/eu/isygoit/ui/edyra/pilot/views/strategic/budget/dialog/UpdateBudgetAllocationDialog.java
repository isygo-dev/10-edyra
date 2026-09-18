package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.enums.IEnumAllocationType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Édition d'une allocation budgétaire, avec gestion des pièces jointes
 * (liste existante, téléchargement, suppression, upload en attente).
 *
 * <p>Note Vaadin 24 : {@code AbstractSinglePropertyField} refuse les valeurs
 * {@code null} sur les champs texte. Tous les {@code setValue(...)} sur un
 * champ String passent par {@link #safe(String)}.</p>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class UpdateBudgetAllocationDialog extends BaseActionDialog {

    private final BudgetAllocationFacadeServiceApi allocationService;
    private final BudgetAllocationDto original;
    private final Runnable onSuccess;

    private final List<BudgetAllocationLinkedFileDto> existingFiles = new ArrayList<>();
    private final List<PendingFile> pendingFiles = new ArrayList<>();

    private ComboBox<IEnumAllocationType.Types> allocationTypeCombo;
    private NumberField targetIdField;
    private TextField targetNameField;
    private NumberField allocatedAmountField;
    private NumberField percentageField;
    private DatePicker allocatedAtPicker;

    private Upload fileUpload;
    private VerticalLayout fileListLayout;

    public UpdateBudgetAllocationDialog(BudgetAllocationFacadeServiceApi allocationService,
                                        BudgetAllocationDto original,
                                        Runnable onSuccess) {

        super(I18n.t("budget.allocation.dialog.update.title", targetNameForTitle(original)),
                onSuccess);
        this.allocationService = allocationService;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.allocation.dialog.update.button"));
        setWidth("680px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
        prefill();
        loadExistingFiles();
    }

    /**
     * Null- and blank-safe title fragment: name if present, else "#id", else "-".
     */
    private static String targetNameForTitle(BudgetAllocationDto dto) {
        if (dto == null) return "-";
        String name = dto.getTargetName();
        if (name != null && !name.isBlank()) return name;
        return dto.getId() != null ? "#" + dto.getId() : "-";
    }

    // ==================================================================
    // Form
    // ==================================================================

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        allocationTypeCombo = new ComboBox<>(I18n.t("budget.allocation.field.type"));
        allocationTypeCombo.setItems(IEnumAllocationType.Types.values());
        allocationTypeCombo.setRequired(true);
        allocationTypeCombo.setItemLabelGenerator(t -> I18n.t("budget.allocation.type." + t.name()));

        targetIdField = new NumberField(I18n.t("budget.allocation.field.targetId"));
        targetIdField.setRequired(true);
        targetIdField.setMin(0);
        targetIdField.setStep(1);

        targetNameField = new TextField(I18n.t("budget.allocation.field.targetName"));
        targetNameField.setPlaceholder(I18n.t("budget.allocation.field.targetName.hint"));

        allocatedAmountField = new NumberField(I18n.t("budget.field.allocated"));
        allocatedAmountField.setMin(0.0);
        allocatedAmountField.setStep(100.0);

        percentageField = new NumberField(I18n.t("budget.field.percentage"));
        percentageField.setMin(0.0);
        percentageField.setMax(100.0);
        percentageField.setStep(0.1);

        allocatedAtPicker = new DatePicker(I18n.t("budget.allocation.field.allocatedAt"));

        form.add(allocationTypeCombo, targetIdField);
        form.add(targetNameField, allocatedAtPicker);
        form.add(allocatedAmountField, percentageField);
        form.add(buildFileUploadSection(), 2);

        add(form);
    }

    private void prefill() {
        allocationTypeCombo.setValue(original.getAllocationType());

        if (original.getTargetId() != null) {
            targetIdField.setValue(original.getTargetId().doubleValue());
        }
        targetNameField.setValue(safe(original.getTargetName()));

        if (original.getAllocatedAmount() != null) {
            allocatedAmountField.setValue(original.getAllocatedAmount().doubleValue());
        }
        if (original.getPercentage() != null) {
            percentageField.setValue(original.getPercentage().doubleValue());
        }
        allocatedAtPicker.setValue(original.getAllocatedAt());
    }

    /** Vaadin 24 refuses {@code null} on String-based fields — normalise to "". */
    private static String safe(String value) {
        return value != null ? value : "";
    }

    // ==================================================================
    // File section
    // ==================================================================

    private VerticalLayout buildFileUploadSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);
        section.addClassName("files-section");

        Span title = new Span(I18n.t("budget.allocation.field.additional.files"));
        title.addClassName("files-section__title");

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
        fileUpload.setDropLabel(new Span(I18n.t("budget.upload.drop.label")));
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
                append(I18n.t("budget.upload.error", e.getMessage()));
            }
        });
        fileUpload.addFileRejectedListener(event ->
                append(I18n.t("budget.upload.rejected", event.getErrorMessage())));

        fileListLayout = new VerticalLayout();
        fileListLayout.setSpacing(false);
        fileListLayout.setPadding(false);
        fileListLayout.setWidthFull();
        fileListLayout.addClassName("files-section__list");
        fileListLayout.setVisible(false);

        section.add(title, fileUpload, fileListLayout);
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
        for (PendingFile p : pendingFiles) fileListLayout.add(createPendingFileRow(p));
        for (BudgetAllocationLinkedFileDto f : existingFiles) fileListLayout.add(createExistingFileRow(f));
    }

    private HorizontalLayout createExistingFileRow(BudgetAllocationLinkedFileDto fileDto) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");

        Icon icon = LinkedFilesSupport.getFileIcon(fileDto.getMimetype());
        icon.addClassName("file-row__icon");

        Span name = new Span(fileDto.getOriginalFileName());
        name.addClassName("file-row__name");
        name.setTitle(fileDto.getOriginalFileName());

        Span size = new Span(LinkedFilesSupport.formatFileSize(fileDto.getSize()));
        size.addClassName("file-row__size");

        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);
        actions.addClassName("file-row__actions");

        Anchor downloadLink = new Anchor(
                new StreamResource(fileDto.getOriginalFileName(),
                        () -> {
                            ResponseEntity<Resource> response =
                                    allocationService.download(original.getId(), fileDto.getId(), fileDto.getVersion());
                            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                                try {
                                    return response.getBody().getInputStream();
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            }
                            throw new RuntimeException(I18n.t("budget.download.failed"));
                        }),
                ""
        );
        Icon downloadIcon = VaadinIcon.DOWNLOAD.create();
        downloadIcon.addClassName("file-row__download-icon");
        downloadLink.add(downloadIcon);
        downloadLink.setTarget("_blank");
        downloadLink.addClassName("file-row__download");
        downloadLink.getElement().setAttribute("title", I18n.t("budget.download.tooltip"));
        actions.add(downloadLink);

        Button deleteBtn = new Button(VaadinIcon.TRASH.create());
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY_INLINE);
        deleteBtn.setTooltipText(I18n.t("budget.delete.tooltip"));
        deleteBtn.addClickListener(e -> {
            try {
                ResponseEntity<Boolean> del =
                        allocationService.deleteAdditionalFile(original.getId(), fileDto.getId());
                if (del.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(del.getBody())) {
                    existingFiles.remove(fileDto);
                    refreshFileList();
                    append(I18n.t("budget.file.deleted"));
                } else {
                    append(I18n.t("budget.file.delete.error", del.getStatusCode()));
                }
            } catch (Exception ex) {
                log.error("Failed to delete file {}", fileDto.getId(), ex);
                append(I18n.t("budget.file.delete.error", ex.getMessage()));
            }
        });
        actions.add(deleteBtn);

        row.add(icon, name, size, actions);
        row.expand(name);
        return row;
    }

    private HorizontalLayout createPendingFileRow(PendingFile pending) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");

        Icon icon = LinkedFilesSupport.getFileIcon(pending.mimeType);
        icon.addClassName("file-row__icon");

        Span name = new Span(pending.name);
        name.addClassName("file-row__name");
        name.setTitle(pending.name);

        Span size = new Span(LinkedFilesSupport.formatFileSize((long) pending.content.length));
        size.addClassName("file-row__size");

        Span chip = new Span(I18n.t("budget.file.pending"));
        chip.addClassName("status-chip");
        chip.addClassName("status-chip--pending");
        chip.getElement().setAttribute("title", I18n.t("budget.file.pending.tooltip"));

        Button removeBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removeBtn.setTooltipText(I18n.t("budget.file.remove.pending"));
        removeBtn.addClickListener(e -> {
            pendingFiles.remove(pending);
            refreshFileList();
        });

        row.add(icon, name, size, chip, removeBtn);
        row.expand(name);
        return row;
    }

    // ==================================================================
    // Save
    // ==================================================================

    @Override
    protected boolean onOk() {
        if (allocationTypeCombo.getValue() == null) {
            append(I18n.t("budget.allocation.error.type.required"));
            return false;
        }
        if (targetIdField.getValue() == null) {
            append(I18n.t("budget.allocation.error.target.required"));
            return false;
        }

        try {
            original.setAllocationType(allocationTypeCombo.getValue());
            original.setTargetId(targetIdField.getValue().longValue());
            original.setTargetName(targetNameField.getValue());
            original.setAllocatedAmount(asBigDecimal(allocatedAmountField));
            original.setPercentage(asBigDecimal(percentageField));
            original.setAllocatedAt(allocatedAtPicker.getValue());

            ResponseEntity<BudgetAllocationDto> response =
                    allocationService.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.allocation.dialog.update.error", "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile p : pendingFiles) {
                try {
                    ResponseEntity<List<BudgetAllocationLinkedFileDto>> up =
                            allocationService.uploadAdditionalFile(original.getId(), p.toMultipartFile());
                    if (up.getStatusCode().is2xxSuccessful() && up.getBody() != null) {
                        existingFiles.addAll(up.getBody());
                        uploaded += up.getBody().size();
                    } else {
                        failed++;
                        append(I18n.t("budget.upload.error", up.getStatusCode()));
                    }
                } catch (Exception ex) {
                    failed++;
                    log.error("Failed to upload {}", p.name, ex);
                    append(I18n.t("budget.upload.error", ex.getMessage()));
                }
            }
            pendingFiles.clear();
            refreshFileList();

            append(failed == 0
                    ? (uploaded > 0
                    ? I18n.t("budget.allocation.dialog.update.success.with.files", uploaded)
                    : I18n.t("budget.allocation.dialog.update.success"))
                    : I18n.t("budget.allocation.dialog.update.success.but.upload.failed", failed));
            return true;
        } catch (Exception e) {
            append(I18n.t("budget.allocation.dialog.update.error", e.getMessage()));
            return false;
        }
    }

    private BigDecimal asBigDecimal(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : BigDecimal.valueOf(v);
    }
}