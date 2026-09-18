package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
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
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.enums.IEnumAllocationType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.common.files.LinkedFilesSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class CreateBudgetAllocationDialog extends BaseActionDialog {

    private final BudgetAllocationFacadeServiceApi allocationService;
    private final Long budgetId;
    private final Runnable onSuccess;

    private final List<LinkedFilesSupport.PendingFile> pendingFiles = new ArrayList<>();

    private ComboBox<IEnumAllocationType.Types> allocationTypeCombo;
    private NumberField targetIdField;
    private TextField targetNameField;
    private NumberField allocatedAmountField;
    private NumberField percentageField;
    private DatePicker allocatedAtPicker;

    private Upload fileUpload;
    private VerticalLayout fileListLayout;

    public CreateBudgetAllocationDialog(BudgetAllocationFacadeServiceApi allocationService,
                                        Long budgetId,
                                        Runnable onSuccess) {
        super(I18n.t("budget.allocation.dialog.create.title"), onSuccess);
        this.allocationService = allocationService;
        this.budgetId = budgetId;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.allocation.dialog.create.button"));
        setWidth("680px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        allocationTypeCombo = new ComboBox<>(I18n.t("budget.allocation.field.type"));
        allocationTypeCombo.setItems(IEnumAllocationType.Types.values());
        allocationTypeCombo.setRequired(true);
        allocationTypeCombo.setValue(IEnumAllocationType.Types.CLASS);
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
        allocatedAtPicker.setValue(LocalDate.now());

        form.add(allocationTypeCombo, targetIdField);
        form.add(targetNameField, allocatedAtPicker);
        form.add(allocatedAmountField, percentageField);
        form.add(buildFileUploadSection(), 2);

        add(form);
    }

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
                pendingFiles.add(new LinkedFilesSupport.PendingFile(event.getFileName(), event.getMIMEType(), content));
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

    private void refreshFileList() {
        fileListLayout.removeAll();
        if (pendingFiles.isEmpty()) {
            fileListLayout.setVisible(false);
            return;
        }
        fileListLayout.setVisible(true);
        for (LinkedFilesSupport.PendingFile p : pendingFiles) fileListLayout.add(createPendingFileRow(p));
    }

    private HorizontalLayout createPendingFileRow(LinkedFilesSupport.PendingFile pending) {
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
            BudgetAllocationDto dto = BudgetAllocationDto.builder()
                    .budgetId(budgetId)
                    .allocationType(allocationTypeCombo.getValue())
                    .targetId(targetIdField.getValue().longValue())
                    .targetName(targetNameField.getValue())
                    .allocatedAmount(asBigDecimal(allocatedAmountField))
                    .percentage(asBigDecimal(percentageField))
                    .allocatedAt(allocatedAtPicker.getValue())
                    .additionalFiles(new ArrayList<>())
                    .build();

            ResponseEntity<BudgetAllocationDto> createResp = allocationService.create(dto);
            if (!createResp.getStatusCode().is2xxSuccessful()
                    || createResp.getBody() == null || createResp.getBody().getId() == null) {
                append(I18n.t("budget.allocation.dialog.create.error", "HTTP " + createResp.getStatusCode()));
                return false;
            }
            Long createdId = createResp.getBody().getId();

            if (pendingFiles.isEmpty()) {
                append(I18n.t("budget.allocation.dialog.create.success"));
                return true;
            }

            int uploaded = 0;
            int failed = 0;
            for (LinkedFilesSupport.PendingFile p : pendingFiles) {
                try {
                    ResponseEntity<List<BudgetAllocationLinkedFileDto>> up =
                            allocationService.uploadAdditionalFile(createdId, p.toMultipartFile());
                    if (up.getStatusCode().is2xxSuccessful() && up.getBody() != null) {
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
                    ? I18n.t("budget.allocation.dialog.create.success.with.files", uploaded)
                    : I18n.t("budget.allocation.dialog.create.success.but.upload.failed", failed));
            return true;
        } catch (Exception e) {
            append(I18n.t("budget.allocation.dialog.create.error", e.getMessage()));
            return false;
        }
    }

    private BigDecimal asBigDecimal(NumberField field) {
        Double v = field.getValue();
        return v == null ? null : BigDecimal.valueOf(v);
    }
}