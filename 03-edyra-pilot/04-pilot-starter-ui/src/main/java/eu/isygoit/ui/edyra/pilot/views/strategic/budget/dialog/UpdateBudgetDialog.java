package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.BudgetService;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.BudgetView;

public class UpdateBudgetDialog extends BaseActionDialog {

    private final BudgetView parentView;
    private final BudgetService service;
    private final BudgetDto original;
    private final Runnable onSuccess;

    private TextField codeField;
    private TextField nameField;
    private TextArea descriptionField;
    private ComboBox<IEnumBudgetCategory.Types> categoryCombo;
    private ComboBox<IEnumBudgetStatus.Types> statusCombo;
    private TextField yearField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private NumberField plannedAmountField;
    private NumberField actualAmountField;
    private TextField departmentField;
    private TextField responsibleField;
    private TextField accountCodeField;
    private TextArea notesField;

    public UpdateBudgetDialog(BudgetView parentView, BudgetService service,
                              BudgetDto original, Runnable onSuccess) {
        super(I18n.t("budget.dialog.update.title", original.getCode() + " - " + original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.dialog.update.button"));
        setWidth("700px");
        setMaxWidth("95%");
        setResizable(true);
        buildForm();
        prefill();
    }

    private void buildForm() {
        FormLayout form = new FormLayout();
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        codeField = new TextField(I18n.t("budget.field.code"));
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
        statusCombo.setItemLabelGenerator(status -> I18n.t("budget.status." + status.name()));
        yearField = new TextField(I18n.t("budget.field.year"));
        yearField.setRequired(true);
        startDatePicker = new DatePicker(I18n.t("budget.field.startDate"));
        endDatePicker = new DatePicker(I18n.t("budget.field.endDate"));
        plannedAmountField = new NumberField(I18n.t("budget.field.planned"));
        plannedAmountField.setPrefixComponent(new com.vaadin.flow.component.html.Span("€"));
        plannedAmountField.setMin(0.0);
        plannedAmountField.setStep(100.0);
        actualAmountField = new NumberField(I18n.t("budget.field.actual"));
        actualAmountField.setPrefixComponent(new com.vaadin.flow.component.html.Span("€"));
        actualAmountField.setMin(0.0);
        actualAmountField.setStep(100.0);
        departmentField = new TextField(I18n.t("budget.field.department"));
        responsibleField = new TextField(I18n.t("budget.field.responsible"));
        accountCodeField = new TextField(I18n.t("budget.field.accountCode"));
        notesField = new TextArea(I18n.t("budget.field.notes"));
        notesField.setWidthFull();

        form.add(codeField, nameField);
        form.add(descriptionField, 2);
        form.add(categoryCombo, statusCombo);
        form.add(yearField, 2);
        form.add(startDatePicker, endDatePicker);
        form.add(plannedAmountField, actualAmountField);
        form.add(departmentField, responsibleField);
        form.add(accountCodeField, 2);
        form.add(notesField, 2);

        add(form);
    }

    private void prefill() {
        codeField.setValue(original.getCode());
        nameField.setValue(original.getName());
        descriptionField.setValue(original.getDescription());
        categoryCombo.setValue(original.getCategory());
        statusCombo.setValue(original.getStatus());
        yearField.setValue(original.getBudgetYear());
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());
        if (original.getPlannedAmount() != null) plannedAmountField.setValue(original.getPlannedAmount());
        if (original.getActualAmount() != null) actualAmountField.setValue(original.getActualAmount());
        departmentField.setValue(original.getDepartment());
        responsibleField.setValue(original.getResponsible());
        accountCodeField.setValue(original.getAccountCode());
        notesField.setValue(original.getNotes());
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
        if (yearField.getValue().isBlank()) {
            append(I18n.t("budget.error.year.required"));
            return false;
        }

        parentView.showLoading(true);
        try {
            original.setCode(codeField.getValue());
            original.setName(nameField.getValue().trim());
            original.setDescription(descriptionField.getValue());
            original.setCategory(categoryCombo.getValue());
            original.setStatus(statusCombo.getValue());
            original.setBudgetYear(yearField.getValue().trim());
            original.setStartDate(startDatePicker.getValue());
            original.setEndDate(endDatePicker.getValue());
            original.setPlannedAmount(plannedAmountField.getValue());
            original.setActualAmount(actualAmountField.getValue());
            original.setDepartment(departmentField.getValue());
            original.setResponsible(responsibleField.getValue());
            original.setAccountCode(accountCodeField.getValue());
            original.setNotes(notesField.getValue());
            service.save(original);
            append(I18n.t("budget.dialog.update.success"));
            return true;
        } catch (Exception e) {
            append(I18n.t("budget.dialog.update.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}