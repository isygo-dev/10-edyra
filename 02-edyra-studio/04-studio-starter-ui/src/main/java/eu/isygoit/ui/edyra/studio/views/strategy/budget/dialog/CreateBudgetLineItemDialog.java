package eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog;

import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.i18n.I18n;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

/**
 * Create dialog for {@link BudgetLineItemDto}. The form itself lives in
 * {@link AbstractBudgetLineItemFormDialog}; this class only creates the line
 * under the given budget.
 */
public class CreateBudgetLineItemDialog extends AbstractBudgetLineItemFormDialog {

    private final String budgetCode;

    public CreateBudgetLineItemDialog(BudgetLineFacadeServiceApi lineService,
                                      String budgetCode,
                                      Runnable onSuccess) {
        super(I18n.t("budget.line.dialog.create.title"), onSuccess, "budget.line.dialog.create", true,
                lineService);
        this.budgetCode = budgetCode;
        setOkButtonText(I18n.t("budget.line.dialog.create.button"));

        buildForm();
        budgetField.setValue(safe(budgetCode));
    }

    @Override
    BudgetLineItemDto target() {
        BudgetLineItemDto dto = new BudgetLineItemDto();
        dto.setBudget(budgetCode);
        dto.setAdditionalFiles(new ArrayList<>());
        return dto;
    }

    @Override
    Long persist(BudgetLineItemDto dto) {
        ResponseEntity<BudgetLineItemDto> response = lineService.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("budget.line.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}
