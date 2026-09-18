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
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import com.vaadin.flow.server.StreamResource;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.enums.IEnumLineType;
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
 * Édition d'une ligne budgétaire, avec gestion des pièces jointes
 * (liste existante, téléchargement, suppression, upload en attente).
 *
 * <p>Note Vaadin 24 : {@code AbstractSinglePropertyField} refuse les valeurs
 * {@code null} sur les champs texte. Tous les {@code setValue(...)} sur un
 * champ String passent par {@link #safe(String)}.</p>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class UpdateBudgetLineItemDialog extends BaseActionDialog {

    private final BudgetLineFacadeServiceApi lineService;
    private final BudgetLineItemDto original;
    private final Runnable onSuccess;

    private final List<BudgetLineLinkedFileDto> existingFiles = new ArrayList<>();
    private final List<PendingFile> pendingFiles = new ArrayList<>();

    private ComboBox<IEnumBudgetLineCategory.Types> categoryCombo;
    private ComboBox<IEnumLineType.Types> typeCombo;
    private TextField nameField;
    private NumberField plannedAmountField;
    private NumberField actualAmountField;
    private TextField currencyField;
    private DatePicker dueDatePicker;
    private DatePicker incurredDatePicker;
    private DatePicker paymentDatePicker;
    private NumberField assignedToIdField;
    private NumberField resourceIdField;
    private NumberField positionField;
    private TextArea notesField;

    private Upload fileUpload;
    private VerticalLayout fileListLayout;

    public UpdateBudgetLineItemDialog(BudgetLineFacadeServiceApi lineService,
                                      BudgetLineItemDto original,
                                      Runnable onSuccess) {
        super(I18n.t("budget.line.dialog.update.title", original.getName()), onSuccess);
        this.lineService = lineService;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.line.dialog.update.button"));
        setWidth("720px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
        prefill();
        loadExistingFiles();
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

        nameField = new TextField(I18n.t("budget.line.field.name"));
        nameField.setRequired(true);

        typeCombo = new ComboBox<>(I18n.t("budget.line.field.type"));
        typeCombo.setItems(IEnumLineType.Types.values());
        typeCombo.setRequired(true);
        typeCombo.setItemLabelGenerator(t -> I18n.t("budget.line.type." + t.name()));

        categoryCombo = new ComboBox<>(I18n.t("budget.line.field.category"));
        categoryCombo.setItems(IEnumBudgetLineCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setItemLabelGenerator(c -> I18n.t("budget.lineCategory." + c.name()));

        plannedAmountField = new NumberField(I18n.t("budget.line.field.planned"));
        plannedAmountField.setMin(0.0);
        plannedAmountField.setStep(100.0);

        actualAmountField = new NumberField(I18n.t("budget.line.field.actual"));
        actualAmountField.setMin(0.0);
        actualAmountField.setStep(100.0);

        currencyField = new TextField(I18n.t("budget.line.field.currency"));
        currencyField.setMaxLength(3);
        currencyField.setPlaceholder("EUR");

        dueDatePicker = new DatePicker(I18n.t("budget.line.field.dueDate"));
        incurredDatePicker = new DatePicker(I18n.t("budget.line.field.incurredDate"));
        paymentDatePicker = new DatePicker(I18n.t("budget.line.field.paymentDate"));

        assignedToIdField = new NumberField(I18n.t("budget.line.field.assignedTo"));
        assignedToIdField.setMin(0);
        assignedToIdField.setStep(1);

        resourceIdField = new NumberField(I18n.t("budget.line.field.resource"));
        resourceIdField.setMin(0);
        resourceIdField.setStep(1);

        positionField = new NumberField(I18n.t("budget.line.field.position"));
        positionField.setMin(0);
        positionField.setStep(1);

        notesField = new TextArea(I18n.t("budget.line.field.notes"));
        notesField.setWidthFull();

        form.add(nameField, typeCombo);
        form.add(categoryCombo, currencyField);
        form.add(plannedAmountField, actualAmountField);
        form.add(dueDatePicker, incurredDatePicker);
        form.add(paymentDatePicker, assignedToIdField);
        form.add(resourceIdField, positionField);
        form.add(notesField, 2);
        form.add(buildFileUploadSection(), 2);

        add(form);
    }

    private void prefill() {
        nameField.setValue(safe(original.getName()));
        typeCombo.setValue(original.getType());
        categoryCombo.setValue(original.getCategory());

        if (original.getPlannedAmount() != null) {
            plannedAmountField.setValue(original.getPlannedAmount().doubleValue());
        }
        if (original.getActualAmount() != null) {
            actualAmountField.setValue(original.getActualAmount().doubleValue());
        }

        currencyField.setValue(safe(original.getCurrency()));
        dueDatePicker.setValue(original.getDueDate());
        incurredDatePicker.setValue(original.getIncurredDate());
        paymentDatePicker.setValue(original.getPaymentDate());

        if (original.getAssignedToId() != null) {
            assignedToIdField.setValue(original.getAssignedToId().doubleValue());
        }
        if (original.getResourceId() != null) {
            resourceIdField.setValue(original.getResourceId().doubleValue());
        }
        if (original.getPosition() != null) {
            positionField.setValue(original.getPosition().doubleValue());
        }

        notesField.setValue(safe(original.getNotes()));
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

        Span title = new Span(I18n.t("budget.line.field.additional.files"));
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
        for (BudgetLineLinkedFileDto f : existingFiles) fileListLayout.add(createExistingFileRow(f));
    }

    private HorizontalLayout createExistingFileRow(BudgetLineLinkedFileDto fileDto) {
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
                                    lineService.download(original.getId(), fileDto.getId(), fileDto.getVersion());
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
                        lineService.deleteAdditionalFile(original.getId(), fileDto.getId());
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
        if (nameField.getValue().isBlank()) {
            append(I18n.t("budget.line.error.name.required"));
            return false;
        }
        if (typeCombo.getValue() == null) {
            append(I18n.t("budget.line.error.type.required"));
            return false;
        }
        if (categoryCombo.getValue() == null) {
            append(I18n.t("budget.line.error.category.required"));
            return false;
        }

        try {
            original.setName(nameField.getValue().trim());
            original.setType(typeCombo.getValue());
            original.setCategory(categoryCombo.getValue());
            original.setPlannedAmount(asBigDecimal(plannedAmountField));
            original.setActualAmount(asBigDecimal(actualAmountField));
            original.setCurrency(currencyField.getValue());
            original.setDueDate(dueDatePicker.getValue());
            original.setIncurredDate(incurredDatePicker.getValue());
            original.setPaymentDate(paymentDatePicker.getValue());
            original.setAssignedToId(asLong(assignedToIdField));
            original.setResourceId(asLong(resourceIdField));
            original.setPosition(asInteger(positionField));
            original.setNotes(notesField.getValue());

            ResponseEntity<BudgetLineItemDto> response = lineService.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.line.dialog.update.error", "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile p : pendingFiles) {
                try {
                    ResponseEntity<List<BudgetLineLinkedFileDto>> up =
                            lineService.uploadAdditionalFile(original.getId(), p.toMultipartFile());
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
                    ? I18n.t("budget.line.dialog.update.success.with.files", uploaded)
                    : I18n.t("budget.line.dialog.update.success"))
                    : I18n.t("budget.line.dialog.update.success.but.upload.failed", failed));
            return true;
        } catch (Exception e) {
            append(I18n.t("budget.line.dialog.update.error", e.getMessage()));
            return false;
        }
    }

    private Long asLong(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.longValue();
    }

    private Integer asInteger(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.intValue();
    }

    private BigDecimal asBigDecimal(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : BigDecimal.valueOf(v);
    }
}