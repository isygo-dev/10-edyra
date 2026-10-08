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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static eu.isygoit.ui.common.files.LinkedFilesSupport.PendingFile;

@Slf4j
@CssImport(value = "./styles/upload-file-list-theme.scss", themeFor = "vaadin-upload")
public class CreateBudgetAllocationDialog extends PilotActionDialog {

    private final BudgetAllocationFacadeServiceApi allocationService;
    private final String budgetCode;
    private final Runnable onSuccess;

    private ComboBox<IEnumAllocationType.Types> allocationTypeCombo;
    private TextField codeField;
    private TextField budgetField;
    private NumberField targetIdField;
    private NumberField allocatedAmountField;
    private NumberField percentageField;
    private DatePicker allocatedAtPicker;
    private AdditionalFilesManager<BudgetAllocationLinkedFileDto> filesManager;

    public CreateBudgetAllocationDialog(BudgetAllocationFacadeServiceApi allocationService,
                                        String budgetCode,
                                        Runnable onSuccess) {
        super(I18n.t("budget.allocation.dialog.create.title"), onSuccess);
        this.allocationService = allocationService;
        this.budgetCode = budgetCode;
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
        allocationTypeCombo.setItemLabelGenerator(t ->
                I18n.t("budget.allocation.type." + t.name()));

        codeField = new TextField(I18n.t("budget.field.code"));
        codeField.setReadOnly(true);
        budgetField = new TextField("Budget");
        budgetField.setReadOnly(true);
        budgetField.setValue(budgetCode != null ? budgetCode : "");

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
        allocatedAtPicker.setValue(LocalDate.now());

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
                .build();

        form.add(codeField, budgetField);
        form.add(allocationTypeCombo, targetIdField);
        form.add(allocatedAtPicker, allocatedAmountField);
        form.add(percentageField);
        form.add(filesManager, 2);

        add(form);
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
                    .budget(budgetCode)
                    .allocationType(allocationTypeCombo.getValue())
                    .targetId(targetIdField.getValue().longValue())
                    .allocatedAmount(asBigDecimal(allocatedAmountField))
                    .percentage(asBigDecimal(percentageField))
                    .allocatedAt(allocatedAtPicker.getValue())
                    .additionalFiles(new ArrayList<>())
                    .build();

            ResponseEntity<BudgetAllocationDto> createResp = allocationService.create(dto);
            if (!createResp.getStatusCode().is2xxSuccessful()
                    || createResp.getBody() == null
                    || createResp.getBody().getId() == null) {
                append(I18n.t("budget.allocation.dialog.create.error",
                        "HTTP " + createResp.getStatusCode()));
                return false;
            }
            Long createdId = createResp.getBody().getId();

            if (!filesManager.hasPendingFiles()) {
                append(I18n.t("budget.allocation.dialog.create.success"));
                return true;
            }

            int uploaded = 0;
            int failed = 0;
            for (PendingFile p : filesManager.getPendingFiles()) {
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
            filesManager.clearPendingFiles();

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