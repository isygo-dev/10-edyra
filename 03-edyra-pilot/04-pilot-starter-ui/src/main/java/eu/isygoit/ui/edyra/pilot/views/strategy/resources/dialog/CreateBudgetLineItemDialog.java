package eu.isygoit.ui.edyra.pilot.views.strategy.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.BudgetService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;

public class CreateBudgetLineItemDialog extends BaseActionDialog {

    private final BudgetService service;
    private final Long budgetId;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private TextArea descriptionField; // on utilise notes pour description
    private ComboBox<BudgetLineItemDto.LineType> typeCombo;
    private TextField categoryField;
    private NumberField plannedAmountField;
    private NumberField actualAmountField;
    private DatePicker dueDatePicker;
    private TextField assignedToField;
    private TextArea notesField;

    public CreateBudgetLineItemDialog(BudgetService service, Long budgetId, Runnable onSuccess) {
        super(I18n.t("budget.line.dialog.create.title"), onSuccess);
        this.service = service;
        this.budgetId = budgetId;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.line.dialog.create.button"));
        setWidth("600px");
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

        codeField = new TextField(I18n.t("budget.line.field.code"));
        codeField.setPlaceholder("ex: LI-001");

        nameField = new TextField(I18n.t("budget.line.field.name"));
        nameField.setRequired(true);

        typeCombo = new ComboBox<>(I18n.t("budget.line.field.type"));
        typeCombo.setItems(BudgetLineItemDto.LineType.values());
        typeCombo.setRequired(true);
        typeCombo.setItemLabelGenerator(type -> I18n.t("budget.line.type." + type.name()));

        categoryField = new TextField(I18n.t("budget.line.field.category"));
        categoryField.setPlaceholder("ex: SALAIRES, MATERIEL, etc.");

        plannedAmountField = new NumberField(I18n.t("budget.line.field.planned"));
        plannedAmountField.setPrefixComponent(new com.vaadin.flow.component.html.Span("€"));
        plannedAmountField.setMin(0.0);
        plannedAmountField.setStep(100.0);

        actualAmountField = new NumberField(I18n.t("budget.line.field.actual"));
        actualAmountField.setPrefixComponent(new com.vaadin.flow.component.html.Span("€"));
        actualAmountField.setMin(0.0);
        actualAmountField.setStep(100.0);

        dueDatePicker = new DatePicker(I18n.t("budget.line.field.dueDate"));

        assignedToField = new TextField(I18n.t("budget.line.field.assignedTo"));
        assignedToField.setPlaceholder("ex: Classe 6A, Service informatique");

        notesField = new TextArea(I18n.t("budget.line.field.notes"));
        notesField.setWidthFull();

        form.add(codeField, nameField);
        form.add(typeCombo, categoryField);
        form.add(plannedAmountField, actualAmountField);
        form.add(dueDatePicker, assignedToField);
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

        try {
            BudgetLineItemDto newItem = BudgetLineItemDto.builder()
                    .code(codeField.getValue())
                    .name(nameField.getValue().trim())
                    .category(categoryField.getValue())
                    .type(typeCombo.getValue())
                    .plannedAmount(plannedAmountField.getValue())
                    .actualAmount(actualAmountField.getValue())
                    .dueDate(dueDatePicker.getValue())
                    .assignedTo(assignedToField.getValue())
                    .notes(notesField.getValue())
                    .build();

            service.addLineItem(budgetId, newItem);
            append(I18n.t("budget.line.dialog.create.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("budget.line.dialog.create.error", e.getMessage()));
            return false;
        }
    }
}