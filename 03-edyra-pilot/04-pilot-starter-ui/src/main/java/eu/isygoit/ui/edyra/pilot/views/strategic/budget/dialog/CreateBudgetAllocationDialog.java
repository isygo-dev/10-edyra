package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.BudgetAllocationFacadeService;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.enums.IEnumAllocationType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Création d'une allocation budgétaire (cible : classe, niveau, filière, service…).
 *
 * <p>Passe par {@link BudgetAllocationFacadeService#create} — le {@code budgetId}
 * est porté par le DTO, ce qui l'attache automatiquement à son budget côté service.</p>
 */
public class CreateBudgetAllocationDialog extends BaseActionDialog {

    private final BudgetAllocationFacadeService allocationService;
    private final Long budgetId;
    private final Runnable onSuccess;

    private ComboBox<IEnumAllocationType.Types> allocationTypeCombo;
    private NumberField targetIdField;
    private TextField targetNameField;
    private NumberField allocatedAmountField;
    private NumberField percentageField;
    private DatePicker allocatedAtPicker;

    public CreateBudgetAllocationDialog(BudgetAllocationFacadeService allocationService,
                                        Long budgetId,
                                        Runnable onSuccess) {
        super(I18n.t("budget.allocation.dialog.create.title"), onSuccess);
        this.allocationService = allocationService;
        this.budgetId = budgetId;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.allocation.dialog.create.button"));
        setWidth("620px");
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
                    .budgetId(budgetId)
                    .allocationType(allocationTypeCombo.getValue())
                    .targetId(targetIdField.getValue().longValue())
                    .targetName(targetNameField.getValue())
                    .allocatedAmount(asBigDecimal(allocatedAmountField))
                    .percentage(asBigDecimal(percentageField))
                    .allocatedAt(allocatedAtPicker.getValue())
                    .additionalFiles(new ArrayList<>())
                    .build();

            var response = allocationService.create(dto);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.allocation.dialog.create.error", "HTTP " + response.getStatusCode()));
                return false;
            }
            append(I18n.t("budget.allocation.dialog.create.success"));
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