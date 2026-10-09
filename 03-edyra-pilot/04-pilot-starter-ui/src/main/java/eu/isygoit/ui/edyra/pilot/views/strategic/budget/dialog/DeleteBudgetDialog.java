package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.dto.data.BudgetMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.BudgetView;

public class DeleteBudgetDialog extends DeleteActionDialog {

    public DeleteBudgetDialog(BudgetView parentView, BudgetFacadeServiceApi service, BudgetMinDto budget, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("budget.dialog.delete.title"),
                        I18n.t("budget.dialog.delete.confirmation", budget.getName()),
                        I18n.t("budget.dialog.delete.button"),
                        I18n.t("budget.dialog.delete.invalid.code"),
                        I18n.t("budget.dialog.delete.success"),
                        detail -> I18n.t("budget.dialog.delete.error", detail)),
                () -> service.delete(budget.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
