package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.dto.data.BudgetMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.BudgetView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteBudgetDialog extends PilotPinActionDialog {

    private final BudgetView parentView;
    private final BudgetFacadeServiceApi service;
    private final BudgetMinDto budget;

    public DeleteBudgetDialog(BudgetView parentView,
                              BudgetFacadeServiceApi service,
                              BudgetMinDto budget,
                              Runnable onSuccess) {
        super(I18n.t("budget.dialog.delete.title"),
                I18n.t("budget.dialog.delete.confirmation", budget.getName()),
                onSuccess, true);
        this.parentView = parentView;
        this.service = service;
        this.budget = budget;

        setOkButtonText(I18n.t("budget.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("budget.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.delete(budget.getId());
            append(I18n.t("budget.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur suppression budget {}", budget.getId(), e);
            append(I18n.t("budget.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}