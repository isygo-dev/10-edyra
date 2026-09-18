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
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileMemoryBuffer;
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
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.css", themeFor = "vaadin-upload")
public class CreateBudgetDialog extends BaseActionDialog {

    private final BudgetView parentView;
    private final BudgetFacadeServiceApi service;
    private final Runnable onSuccess;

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

    public CreateBudgetDialog(BudgetView parentView, BudgetFacadeServiceApi service, Runnable onSuccess) {
        super(I18n.t("budget.dialog.create.title"), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.dialog.create.button"));
        setWidth("760px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setPlaceholder("ex: BUD-2025-001");

        nameField = new TextField(I18n.t("budget.field.name"));
        nameField.setRequired(true);

        descriptionField = new TextArea(I18n.t("budget.field.description"));
        descriptionField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("budget.field.category"));
        categoryCombo.setItems(IEnumBudgetCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("budget.category." + cat.name()));

        statusCombo = new ComboBox<>(I18n.t("budget.field.status"));
        statusCombo.setItems(IEnumBudgetStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setValue(IEnumBudgetStatus.Types.DRAFT);
        statusCombo.setItemLabelGenerator(s -> I18n.t("budget.status." + s.name()));

        yearField = new NumberField(I18n.t("budget.field.year"));
        yearField.setRequired(true);
        yearField.setValue((double) LocalDate.now().getYear());
        yearField.setMin(2000);
        yearField.setMax(2100);
        yearField.setStep(1);

        currencyField = new TextField(I18n.t("budget.field.currency"));
        currencyField.setValue("EUR");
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

    private VerticalLayout buildFileUploadSection() {
        VerticalLayout section = new VerticalLayout();
        section.setSpacing(true);
        section.setPadding(false);
        section.addClassName("files-section");

        Span title = new Span(I18n.t("budget.field.additional.files"));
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

    private void refreshFileList() {
        fileListLayout.removeAll();
        if (pendingFiles.isEmpty()) {
            fileListLayout.setVisible(false);
            return;
        }
        fileListLayout.setVisible(true);
        for (PendingFile p : pendingFiles) fileListLayout.add(createPendingFileRow(p));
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

    @Override
    protected boolean onOk() {
        if (nameField.getValue().isBlank()) {
            append(I18n.t("budget.error.name.required"));
            return false;
        }
        if (categoryCombo.getValue() == null) {
            append(I18n.t("budget.error.category.required"));
            return false;
        }
        if (statusCombo.getValue() == null) {
            append(I18n.t("budget.error.status.required"));
            return false;
        }
        if (yearField.getValue() == null) {
            append(I18n.t("budget.error.year.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            BudgetDto newBudget = BudgetDto.builder()
                    .code(codeField.getValue())
                    .name(nameField.getValue().trim())
                    .description(descriptionField.getValue())
                    .category(categoryCombo.getValue())
                    .status(statusCombo.getValue())
                    .budgetYear(yearField.getValue().intValue())
                    .currency(currencyField.getValue())
                    .startDate(startDatePicker.getValue())
                    .endDate(endDatePicker.getValue())
                    .plannedAmount(asBigDecimal(plannedAmountField))
                    .actualAmount(asBigDecimal(actualAmountField))
                    .departmentId(asLong(departmentIdField))
                    .responsibleId(asLong(responsibleIdField))
                    .accountCode(accountCodeField.getValue())
                    .notes(notesField.getValue())
                    .lineItems(new ArrayList<>())
                    .allocations(new ArrayList<>())
                    .additionalFiles(new ArrayList<>())
                    .build();

            ResponseEntity<BudgetDto> createResp = service.create(newBudget);
            if (!createResp.getStatusCode().is2xxSuccessful()
                    || createResp.getBody() == null || createResp.getBody().getId() == null) {
                append(I18n.t("budget.dialog.create.error", "HTTP " + createResp.getStatusCode()));
                return false;
            }
            Long createdId = createResp.getBody().getId();

            if (pendingFiles.isEmpty()) {
                append(I18n.t("budget.dialog.create.success"));
                return true;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile p : pendingFiles) {
                try {
                    ResponseEntity<List<BudgetLinkedFileDto>> up =
                            service.uploadAdditionalFile(createdId, p.toMultipartFile());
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
                    ? I18n.t("budget.dialog.create.success.with.files", uploaded)
                    : I18n.t("budget.dialog.create.success.but.upload.failed", failed));
            return true;
        } catch (Exception e) {
            append(I18n.t("budget.dialog.create.error", e.getMessage()));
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