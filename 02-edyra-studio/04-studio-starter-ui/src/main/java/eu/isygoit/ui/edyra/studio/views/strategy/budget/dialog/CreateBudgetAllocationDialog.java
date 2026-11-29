package eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog;

import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.enums.IEnumAllocationType;
import eu.isygoit.i18n.I18n;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Create dialog for {@link BudgetAllocationDto}. The form itself lives in
 * {@link AbstractBudgetAllocationFormDialog}; this class only creates the
 * allocation under the given budget.
 */
public class CreateBudgetAllocationDialog extends AbstractBudgetAllocationFormDialog {

    private final String budgetCode;

    public CreateBudgetAllocationDialog(BudgetAllocationFacadeServiceApi allocationService,
                                        String budgetCode,
                                        Runnable onSuccess) {
        super(I18n.t("budget.allocation.dialog.create.title"), onSuccess,
                "budget.allocation.dialog.create", true, allocationService);
        this.budgetCode = budgetCode;
        setOkButtonText(I18n.t("budget.allocation.dialog.create.button"));

        buildForm();
        budgetField.setValue(safe(budgetCode));
        allocationTypeCombo.setValue(IEnumAllocationType.Types.CLASS);
        allocatedAtPicker.setValue(LocalDate.now());
    }

    @Override
    BudgetAllocationDto target() {
        BudgetAllocationDto dto = new BudgetAllocationDto();
        dto.setBudget(budgetCode);
        dto.setAdditionalFiles(new ArrayList<>());
        return dto;
    }

    @Override
    Long persist(BudgetAllocationDto dto) {
        ResponseEntity<BudgetAllocationDto> response = allocationService.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("budget.allocation.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}
