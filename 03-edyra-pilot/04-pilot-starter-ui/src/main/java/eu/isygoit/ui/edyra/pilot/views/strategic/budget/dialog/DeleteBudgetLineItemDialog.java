package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.BudgetFacadeService;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteBudgetLineItemDialog extends PinBaseActionDialog {

    private final BudgetFacadeService service;
    private final Long budgetId;
    private final BudgetLineItemDto lineItem;

    public DeleteBudgetLineItemDialog(BudgetFacadeService service,
                                      Long budgetId,
                                      BudgetLineItemDto lineItem,
                                      Runnable onSuccess) {
        super(I18n.t("budget.line.dialog.delete.title"),
                I18n.t("budget.line.dialog.delete.confirmation", lineItem.getName()),
                onSuccess,
                true);
        this.service = service;
        this.budgetId = budgetId;
        this.lineItem = lineItem;

        setOkButtonText(I18n.t("budget.line.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("budget.line.dialog.delete.invalid.code"));
            return false;
        }

        try {
            service.deleteLineItem(budgetId, lineItem.getId());
            append(I18n.t("budget.line.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur suppression ligne budgétaire {}", lineItem.getId(), e);
            append(I18n.t("budget.line.dialog.delete.error", e.getMessage()));
            return false;
        }
    }
}