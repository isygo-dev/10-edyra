package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteBudgetAllocationDialog extends PilotPinActionDialog {

    private final BudgetAllocationFacadeServiceApi allocationService;
    private final BudgetAllocationDto allocation;

    public DeleteBudgetAllocationDialog(BudgetAllocationFacadeServiceApi allocationService,
                                        BudgetAllocationDto allocation,
                                        Runnable onSuccess) {
        super(I18n.t("budget.allocation.dialog.delete.title"),
                I18n.t("budget.allocation.dialog.delete.confirmation", allocation.getTargetName()),
                onSuccess,
                true);
        this.allocationService = allocationService;
        this.allocation = allocation;

        setOkButtonText(I18n.t("budget.allocation.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("budget.allocation.dialog.delete.invalid.code"));
            return false;
        }
        try {
            var response = allocationService.delete(allocation.getId());
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.allocation.dialog.delete.error", "HTTP " + response.getStatusCode()));
                return false;
            }
            append(I18n.t("budget.allocation.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur suppression allocation {}", allocation.getId(), e);
            append(I18n.t("budget.allocation.dialog.delete.error", e.getMessage()));
            return false;
        }
    }
}