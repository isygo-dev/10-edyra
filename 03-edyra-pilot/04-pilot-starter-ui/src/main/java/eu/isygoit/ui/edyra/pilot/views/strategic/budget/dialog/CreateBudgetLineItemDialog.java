package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.BudgetLineFacadeService;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.enums.IEnumLineType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * Création d'une ligne budgétaire.
 *
 * <p>Passe par {@link BudgetLineFacadeService#create} — le {@code budgetId}
 * est porté par le DTO, ce qui attache automatiquement la ligne à son budget
 * côté service (le mock synchronise les totaux).</p>
 */
public class CreateBudgetLineItemDialog extends BaseActionDialog {

    private final BudgetLineFacadeService lineService;
    private final Long budgetId;
    private final Runnable onSuccess;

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

    public CreateBudgetLineItemDialog(BudgetLineFacadeService lineService, Long budgetId, Runnable onSuccess) {
        super(I18n.t("budget.line.dialog.create.title"), onSuccess);
        this.lineService = lineService;
        this.budgetId = budgetId;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.line.dialog.create.button"));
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

        nameField = new TextField(I18n.t("budget.line.field.name"));
        nameField.setRequired(true);

        typeCombo = new ComboBox<>(I18n.t("budget.line.field.type"));
        typeCombo.setItems(IEnumLineType.Types.values());
        typeCombo.setRequired(true);
        typeCombo.setValue(IEnumLineType.Types.EXPENSE);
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

        add(form);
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
            BudgetLineItemDto newItem = BudgetLineItemDto.builder()
                    .budgetId(budgetId)
                    .name(nameField.getValue().trim())
                    .category(categoryCombo.getValue())
                    .type(typeCombo.getValue())
                    .plannedAmount(asBigDecimal(plannedAmountField))
                    .actualAmount(asBigDecimal(actualAmountField))
                    .currency(currencyField.getValue())
                    .dueDate(dueDatePicker.getValue())
                    .incurredDate(incurredDatePicker.getValue())
                    .paymentDate(paymentDatePicker.getValue())
                    .assignedToId(asLong(assignedToIdField))
                    .resourceId(asLong(resourceIdField))
                    .position(asInteger(positionField))
                    .notes(notesField.getValue())
                    .additionalFiles(new ArrayList<>())
                    .build();

            var response = lineService.create(newItem);
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.line.dialog.create.error", "HTTP " + response.getStatusCode()));
                return false;
            }
            append(I18n.t("budget.line.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("budget.line.dialog.create.error", e.getMessage()));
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