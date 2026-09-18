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
import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLinkedFileDto;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.BudgetView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Édition d'un budget, avec gestion des pièces jointes
 * (liste existante, téléchargement, suppression, upload en attente).
 *
 * <p>Note Vaadin 24 : {@code AbstractSinglePropertyField} refuse les valeurs
 * {@code null} sur les champs texte. Tous les {@code setValue(...)} sur un
 * champ String passent par {@link #safe(String)}.</p>
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class UpdateBudgetDialog extends BaseActionDialog {

    private final BudgetView parentView;
    private final BudgetFacadeServiceApi service;
    private final BudgetDto original;
    private final Runnable onSuccess;

    private final List<BudgetLinkedFileDto> existingFiles = new ArrayList<>();
    private final List<PendingFile> pendingFiles = new ArrayList<>();

    private TextField codeField;
    private TextField nameField;
    private TextArea descriptionField;
    private ComboBox<IEnumBudgetCategory.Types> categoryCombo;
    private ComboBox<IEnumBudgetStatus.Types> statusCombo;
    private NumberField yearField;
    private TextField currencyField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private NumberField plannedAmountField;
    private NumberField actualAmountField;
    private NumberField departmentIdField;
    private NumberField responsibleIdField;
    private TextField accountCodeField;
    private TextArea notesField;

    private Upload fileUpload;
    private VerticalLayout fileListLayout;

    public UpdateBudgetDialog(BudgetView parentView, BudgetFacadeServiceApi service,
                              BudgetDto original, Runnable onSuccess) {
        super(I18n.t("budget.dialog.update.title", original.getCode() + " - " + original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.dialog.update.button"));
        setWidth("760px");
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
                new FormLayout.ResponsiveStep("600px", 2)
        );

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);

        nameField = new TextField(I18n.t("budget.field.name"));
        nameField.setRequired(true);

        descriptionField = new TextArea(I18n.t("budget.field.description"));
        descriptionField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("budget.field.category"));
        categoryCombo.setItems(IEnumBudgetCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(true);
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("budget.category." + cat.name()));

        statusCombo = new ComboBox<>(I18n.t("budget.field.status"));
        statusCombo.setItems(IEnumBudgetStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(s -> I18n.t("budget.status." + s.name()));

        yearField = new NumberField(I18n.t("budget.field.year"));
        yearField.setRequired(true);
        yearField.setReadOnly(true);
        yearField.setMin(2000);
        yearField.setMax(2100);

        currencyField = new TextField(I18n.t("budget.field.currency"));
        currencyField.setMaxLength(3);

        startDatePicker = new DatePicker(I18n.t("budget.field.startDate"));
        endDatePicker = new DatePicker(I18n.t("budget.field.endDate"));

        plannedAmountField = new NumberField(I18n.t("budget.field.planned"));
        plannedAmountField.setMin(0.0);
        plannedAmountField.setStep(100.0);

        actualAmountField = new NumberField(I18n.t("budget.field.actual"));
        actualAmountField.setMin(0.0);
        actualAmountField.setStep(100.0);

        departmentIdField = new NumberField(I18n.t("budget.field.department"));
        departmentIdField.setMin(0);
        departmentIdField.setStep(1);

        responsibleIdField = new NumberField(I18n.t("budget.field.responsible"));
        responsibleIdField.setMin(0);
        responsibleIdField.setStep(1);

        accountCodeField = new TextField(I18n.t("budget.field.accountCode"));

        notesField = new TextArea(I18n.t("budget.field.notes"));
        notesField.setWidthFull();

        form.add(codeField, nameField);
        form.add(descriptionField, 2);
        form.add(categoryCombo, statusCombo);
        form.add(yearField, currencyField);
        form.add(startDatePicker, endDatePicker);
        form.add(plannedAmountField, actualAmountField);
        form.add(departmentIdField, responsibleIdField);
        form.add(accountCodeField, 2);
        form.add(notesField, 2);
        form.add(buildFileUploadSection(), 2);

        add(form);
    }

    private void prefill() {
        codeField.setValue(safe(original.getCode()));
        nameField.setValue(safe(original.getName()));
        descriptionField.setValue(safe(original.getDescription()));
        categoryCombo.setValue(original.getCategory());
        statusCombo.setValue(original.getStatus());

        if (original.getBudgetYear() != null) {
            yearField.setValue(original.getBudgetYear().doubleValue());
        }

        currencyField.setValue(safe(original.getCurrency()));
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());

        if (original.getPlannedAmount() != null) plannedAmountField.setValue(original.getPlannedAmount().doubleValue());
        if (original.getActualAmount() != null)  actualAmountField.setValue(original.getActualAmount().doubleValue());
        if (original.getDepartmentId() != null)  departmentIdField.setValue(original.getDepartmentId().doubleValue());
        if (original.getResponsibleId() != null) responsibleIdField.setValue(original.getResponsibleId().doubleValue());

        accountCodeField.setValue(safe(original.getAccountCode()));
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

        Span sectionTitle = new Span(I18n.t("budget.field.additional.files"));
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
        for (BudgetLinkedFileDto fileDto : existingFiles) {
            fileListLayout.add(createExistingFileRow(fileDto));
        }
    }

    private HorizontalLayout createExistingFileRow(BudgetLinkedFileDto fileDto) {
        HorizontalLayout row = new HorizontalLayout();
        row.setAlignItems(FlexComponent.Alignment.CENTER);
        row.setSpacing(true);
        row.setWidthFull();
        row.addClassName("file-row");

        Icon fileIcon = LinkedFilesSupport.getFileIcon(fileDto.getMimetype());
        fileIcon.addClassName("file-row__icon");

        Span fileName = new Span(fileDto.getOriginalFileName());
        fileName.addClassName("file-row__name");
        fileName.setTitle(fileDto.getOriginalFileName());

        Span fileSize = new Span(LinkedFilesSupport.formatFileSize(fileDto.getSize()));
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
            parentView.showLoading(true);
            try {
                ResponseEntity<Boolean> delResponse =
                        service.deleteAdditionalFile(original.getId(), fileDto.getId());
                if (delResponse.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(delResponse.getBody())) {
                    existingFiles.remove(fileDto);
                    refreshFileList();
                    append(I18n.t("budget.file.deleted"));
                } else {
                    append(I18n.t("budget.file.delete.error", delResponse.getStatusCode()));
                }
            } catch (Exception ex) {
                log.error("Failed to delete file {}", fileDto.getId(), ex);
                append(I18n.t("budget.file.delete.error", ex.getMessage()));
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

        Icon fileIcon = LinkedFilesSupport.getFileIcon(pending.mimeType);
        fileIcon.addClassName("file-row__icon");

        Span fileName = new Span(pending.name);
        fileName.addClassName("file-row__name");
        fileName.setTitle(pending.name);

        Span fileSize = new Span(LinkedFilesSupport.formatFileSize((long) pending.content.length));
        fileSize.addClassName("file-row__size");

        Span pendingChip = new Span(I18n.t("budget.file.pending"));
        pendingChip.addClassName("status-chip");
        pendingChip.addClassName("status-chip--pending");
        pendingChip.getElement().setAttribute("title", I18n.t("budget.file.pending.tooltip"));

        Button removeBtn = new Button(VaadinIcon.CLOSE_SMALL.create());
        removeBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        removeBtn.setTooltipText(I18n.t("budget.file.remove.pending"));
        removeBtn.addClickListener(e -> {
            pendingFiles.remove(pending);
            refreshFileList();
        });

        row.add(fileIcon, fileName, fileSize, pendingChip, removeBtn);
        row.expand(fileName);
        return row;
    }

    // ==================================================================
    // Save
    // ==================================================================

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("budget.error.name.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("budget.error.status.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setName(nameField.getValue().trim());
            original.setDescription(descriptionField.getValue());
            original.setStatus(statusCombo.getValue());
            original.setCurrency(currencyField.getValue());
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setPlannedAmount(asBigDecimal(plannedAmountField));
            original.setActualAmount(asBigDecimal(actualAmountField));
            original.setDepartmentId(asLong(departmentIdField));
            original.setResponsibleId(asLong(responsibleIdField));
            original.setAccountCode(accountCodeField.getValue());
            original.setNotes(notesField.getValue());

            ResponseEntity<BudgetDto> response = service.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.dialog.update.error", "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploaded = 0;
            for (PendingFile pending : pendingFiles) {
                try {
                    ResponseEntity<List<BudgetLinkedFileDto>> up =
                            service.uploadAdditionalFile(original.getId(), pending.toMultipartFile());
                    if (up.getStatusCode().is2xxSuccessful() && up.getBody() != null) {
                        existingFiles.addAll(up.getBody());
                        uploaded += up.getBody().size();
                    } else {
                        append(I18n.t("budget.upload.error", up.getStatusCode()));
                    }
                } catch (Exception ex) {
                    log.error("Failed to upload {}", pending.name, ex);
                    append(I18n.t("budget.upload.error", ex.getMessage()));
                }
            }
            pendingFiles.clear();
            refreshFileList();

            append(uploaded > 0
                    ? I18n.t("budget.dialog.update.success.with.files", uploaded)
                    : I18n.t("budget.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("budget.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }

    private Long asLong(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : v.longValue();
    }

    private BigDecimal asBigDecimal(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : BigDecimal.valueOf(v);
    }
}