package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;

/**
 * Deletes a budget line item.
 *
 * <p>Goes through {@link BudgetLineFacadeServiceApi#delete} - the mock updates
 * the parent budget totals service-side.</p>
 */
public class DeleteBudgetLineItemDialog extends DeleteActionDialog {

    public DeleteBudgetLineItemDialog(BudgetLineFacadeServiceApi lineService, BudgetLineItemDto lineItem, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("budget.line.dialog.delete.title"),
                        I18n.t("budget.line.dialog.delete.confirmation", lineItem.getName()),
                        I18n.t("budget.line.dialog.delete.button"),
                        I18n.t("budget.line.dialog.delete.invalid.code"),
                        I18n.t("budget.line.dialog.delete.success"),
                        detail -> I18n.t("budget.line.dialog.delete.error", detail)),
                () -> lineService.delete(lineItem.getId()),
                onSuccess,
                null,
                null);
    }
}
