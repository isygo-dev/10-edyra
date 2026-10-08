package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.enums.IEnumLineType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.pilot.views.common.PilotActionDialog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

/**
 * Édition d'une ligne budgétaire. Pièces jointes déléguées à
 * {@link AdditionalFilesManager} en mode staging.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class UpdateBudgetLineItemDialog extends PilotActionDialog {

    private final BudgetLineFacadeServiceApi lineService;
    private final BudgetLineItemDto original;
    private final Runnable onSuccess;

    private ComboBox<IEnumBudgetLineCategory.Types> categoryCombo;
    private TextField codeField;
    private TextField budgetField;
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
    private AdditionalFilesManager<BudgetLineLinkedFileDto> filesManager;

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

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        nameField = new TextField(I18n.t("budget.line.field.name"));
        nameField.setRequired(true);

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);
        budgetField = new TextField("Budget");
        budgetField.setReadOnly(true);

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

        filesManager = AdditionalFilesManager.<BudgetLineLinkedFileDto>empty()
                .title(I18n.t("budget.line.field.additional.files"))
                .dropLabel(I18n.t("budget.upload.drop.label"))
                .staging(true)
                .maxFileSize(20 * 1024 * 1024)
                .acceptedMimeTypes(
                        "application/pdf", "image/*",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .downloader((fileId, version) ->
                        lineService.download(original.getId(), fileId, version))
                .deleter(fileId -> {
                    ResponseEntity<Boolean> resp =
                            lineService.deleteAdditionalFile(original.getId(), fileId);
                    return resp.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(resp.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles)
                .build();

        form.add(codeField, budgetField);
        form.add(nameField, typeCombo);
        form.add(categoryCombo, currencyField);
        form.add(plannedAmountField, actualAmountField);
        form.add(dueDatePicker, incurredDatePicker);
        form.add(paymentDatePicker, assignedToIdField);
        form.add(resourceIdField, positionField);
        form.add(notesField, 2);
        form.add(filesManager, 2);

        add(form);
    }

    private void prefill() {
        codeField.setValue(safe(original.getCode()));
        budgetField.setValue(safe(original.getBudget()));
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

    private void loadExistingFiles() {
        filesManager.setFiles(original.getAdditionalFiles() != null
                ? new ArrayList<>(original.getAdditionalFiles())
                : new ArrayList<>());
    }

    private static String safe(String value) {
        return value != null ? value : "";
    }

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

            if (original.getAdditionalFiles() == null) {
                original.setAdditionalFiles(new ArrayList<>(filesManager.getFiles()));
            }

            ResponseEntity<BudgetLineItemDto> response =
                    lineService.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.line.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile p : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<BudgetLineLinkedFileDto>> up =
                            lineService.uploadAdditionalFile(original.getId(),
                                    p.toMultipartFile());
                    if (up.getStatusCode().is2xxSuccessful() && up.getBody() != null) {
                        for (BudgetLineLinkedFileDto f : up.getBody()) {
                            filesManager.addFile(f);
                        }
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
            filesManager.clearPendingFiles();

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