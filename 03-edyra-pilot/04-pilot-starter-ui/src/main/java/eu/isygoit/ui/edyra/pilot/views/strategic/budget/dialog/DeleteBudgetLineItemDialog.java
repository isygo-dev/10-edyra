package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

/**
 * Suppression d'une ligne budgétaire.
 *
 * <p>Passe par {@link BudgetLineFacadeServiceApi#delete} — le mock met à jour
 * les totaux du budget parent côté service.</p>
 */
@Slf4j
public class DeleteBudgetLineItemDialog extends PilotPinActionDialog {

    private final BudgetLineFacadeServiceApi lineService;
    private final BudgetLineItemDto lineItem;

    public DeleteBudgetLineItemDialog(BudgetLineFacadeServiceApi lineService,
                                      BudgetLineItemDto lineItem,
                                      Runnable onSuccess) {
        super(I18n.t("budget.line.dialog.delete.title"),
                I18n.t("budget.line.dialog.delete.confirmation", lineItem.getName()),
                onSuccess,
                true);
        this.lineService = lineService;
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
            var response = lineService.delete(lineItem.getId());
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("budget.line.dialog.delete.error", "HTTP " + response.getStatusCode()));
                return false;
            }
            append(I18n.t("budget.line.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur suppression ligne budgétaire {}", lineItem.getId(), e);
            append(I18n.t("budget.line.dialog.delete.error", e.getMessage()));
            return false;
        }
    }
}