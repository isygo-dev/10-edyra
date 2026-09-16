package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.BudgetFacadeService;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.BaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.BudgetView;

import java.math.BigDecimal;

public class UpdateBudgetDialog extends BaseActionDialog {

    private final BudgetView parentView;
    private final BudgetFacadeService service;
    private final BudgetDto original;
    private final Runnable onSuccess;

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

    public UpdateBudgetDialog(BudgetView parentView, BudgetFacadeService service,
                              BudgetDto original, Runnable onSuccess) {
        super(I18n.t("budget.dialog.update.title", original.getCode() + " - " + original.getName()), onSuccess);
        this.parentView = parentView;
        this.service = service;
        this.original = original;
        this.onSuccess = onSuccess;

        setOkButtonText(I18n.t("budget.dialog.update.button"));
        setWidth("720px");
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
        codeField.setReadOnly(true); // identity immutable

        nameField = new TextField(I18n.t("budget.field.name"));
        nameField.setRequired(true);

        descriptionField = new TextArea(I18n.t("budget.field.description"));
        descriptionField.setWidthFull();

        categoryCombo = new ComboBox<>(I18n.t("budget.field.category"));
        categoryCombo.setItems(IEnumBudgetCategory.Types.values());
        categoryCombo.setRequired(true);
        categoryCombo.setReadOnly(true); // immutable
        categoryCombo.setItemLabelGenerator(cat -> I18n.t("budget.category." + cat.name()));

        statusCombo = new ComboBox<>(I18n.t("budget.field.status"));
        statusCombo.setItems(IEnumBudgetStatus.Types.values());
        statusCombo.setRequired(true);
        statusCombo.setItemLabelGenerator(s -> I18n.t("budget.status." + s.name()));

        yearField = new NumberField(I18n.t("budget.field.year"));
        yearField.setRequired(true);
        yearField.setReadOnly(true); // immutable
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

        add(form);
    }

    private void prefill() {
        codeField.setValue(original.getCode());
        nameField.setValue(original.getName());
        descriptionField.setValue(original.getDescription());
        categoryCombo.setValue(original.getCategory());
        statusCombo.setValue(original.getStatus());
        if (original.getBudgetYear() != null) {
            yearField.setValue(original.getBudgetYear().doubleValue());
        }
        currencyField.setValue(original.getCurrency());
        startDatePicker.setValue(original.getStartDate());
        endDatePicker.setValue(original.getEndDate());
        if (original.getPlannedAmount() != null) plannedAmountField.setValue(original.getPlannedAmount().doubleValue());
        if (original.getActualAmount() != null)  actualAmountField.setValue(original.getActualAmount().doubleValue());
        if (original.getDepartmentId() != null)  departmentIdField.setValue(original.getDepartmentId().doubleValue());
        if (original.getResponsibleId() != null) responsibleIdField.setValue(original.getResponsibleId().doubleValue());
        accountCodeField.setValue(original.getAccountCode());
        notesField.setValue(original.getNotes());
    }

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

            service.update(original.getId(), original);
            append(I18n.t("budget.dialog.update.success"));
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