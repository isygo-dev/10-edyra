package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.enums.IEnumAllocationType;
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
 * Édition d'une allocation budgétaire. Pièces jointes déléguées à
 * {@link AdditionalFilesManager} en mode staging.
 */
@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class UpdateBudgetAllocationDialog extends PilotActionDialog {

    private final BudgetAllocationFacadeServiceApi allocationService;
    private final BudgetAllocationDto original;
    private final Runnable onSuccess;

    private ComboBox<IEnumAllocationType.Types> allocationTypeCombo;
    private TextField codeField;
    private TextField budgetField;
    private NumberField targetIdField;
    private NumberField allocatedAmountField;
    private NumberField percentageField;
    private DatePicker allocatedAtPicker;
    private AdditionalFilesManager<BudgetAllocationLinkedFileDto> filesManager;

    public UpdateBudgetAllocationDialog(BudgetAllocationFacadeServiceApi allocationService,
                                        BudgetAllocationDto original,
                                        Runnable onSuccess) {
        super(I18n.t("budget.allocation.dialog.update.title",
                targetNameForTitle(original)), onSuccess);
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

    private static String targetNameForTitle(BudgetAllocationDto dto) {
        if (dto == null) return "-";
        String name = dto.getTargetName();
        if (name != null && !name.isBlank()) return name;
        return "-";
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
        allocationTypeCombo.setItemLabelGenerator(t ->
                I18n.t("budget.allocation.type." + t.name()));

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);
        budgetField = new TextField("Budget");
        budgetField.setReadOnly(true);

        targetIdField = new NumberField(I18n.t("budget.allocation.field.targetId"));
        targetIdField.setRequired(true);
        targetIdField.setMin(0);
        targetIdField.setStep(1);

        allocatedAmountField = new NumberField(I18n.t("budget.field.allocated"));
        allocatedAmountField.setMin(0.0);
        allocatedAmountField.setStep(100.0);

        percentageField = new NumberField(I18n.t("budget.field.percentage"));
        percentageField.setMin(0.0);
        percentageField.setMax(100.0);
        percentageField.setStep(0.1);

        allocatedAtPicker = new DatePicker(I18n.t("budget.allocation.field.allocatedAt"));

        filesManager = AdditionalFilesManager.<BudgetAllocationLinkedFileDto>empty()
                .title(I18n.t("budget.allocation.field.additional.files"))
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
                        allocationService.download(original.getId(), fileId, version))
                .deleter(fileId -> {
                    ResponseEntity<Boolean> resp =
                            allocationService.deleteAdditionalFile(original.getId(), fileId);
                    return resp.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(resp.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles)
                .build();

        form.add(codeField, budgetField);
        form.add(allocationTypeCombo, targetIdField);
        form.add(allocatedAtPicker, allocatedAmountField);
        form.add(percentageField);
        form.add(filesManager, 2);

        add(form);
    }

    private void prefill() {
        codeField.setValue(safe(original.getCode()));
        budgetField.setValue(safe(original.getBudget()));
        allocationTypeCombo.setValue(original.getAllocationType());

        if (original.getTargetId() != null) {
            targetIdField.setValue(original.getTargetId().doubleValue());
        }

        if (original.getAllocatedAmount() != null) {
            allocatedAmountField.setValue(original.getAllocatedAmount().doubleValue());
        }
        if (original.getPercentage() != null) {
            percentageField.setValue(original.getPercentage().doubleValue());
        }
        allocatedAtPicker.setValue(original.getAllocatedAt());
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
            original.setAllocatedAmount(asBigDecimal(allocatedAmountField));
            original.setPercentage(asBigDecimal(percentageField));
            original.setAllocatedAt(allocatedAtPicker.getValue());

            if (original.getAdditionalFiles() == null) {
                original.setAdditionalFiles(new ArrayList<>(filesManager.getFiles()));
            }

            ResponseEntity<BudgetAllocationDto> response =
                    allocationService.update(original.getId(), original);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.allocation.dialog.update.error",
                        "HTTP " + response.getStatusCode()));
                return false;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile p : filesManager.getPendingFiles()) {
                try {
                    ResponseEntity<List<BudgetAllocationLinkedFileDto>> up =
                            allocationService.uploadAdditionalFile(original.getId(),
                                    p.toMultipartFile());
                    if (up.getStatusCode().is2xxSuccessful() && up.getBody() != null) {
                        for (BudgetAllocationLinkedFileDto f : up.getBody()) {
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