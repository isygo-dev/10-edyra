package eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog;

import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;

public class DeleteBudgetAllocationDialog extends DeleteActionDialog {

    public DeleteBudgetAllocationDialog(BudgetAllocationFacadeServiceApi allocationService, BudgetAllocationDto allocation, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("budget.allocation.dialog.delete.title"),
                        I18n.t("budget.allocation.dialog.delete.confirmation", allocation.getTargetName()),
                        I18n.t("budget.allocation.dialog.delete.button"),
                        I18n.t("budget.allocation.dialog.delete.invalid.code"),
                        I18n.t("budget.allocation.dialog.delete.success"),
                        detail -> I18n.t("budget.allocation.dialog.delete.error", detail)),
                () -> allocationService.delete(allocation.getId()),
                onSuccess,
                null,
                null);
    }
}
