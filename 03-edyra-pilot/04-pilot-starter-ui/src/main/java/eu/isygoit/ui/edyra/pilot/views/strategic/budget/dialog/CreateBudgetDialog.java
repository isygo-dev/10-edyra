package eu.isygoit.ui.edyra.pilot.views.strategic.budget.dialog;

import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.budget.BudgetView;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Create dialog for {@link BudgetDto}. The form itself lives in
 * {@link AbstractBudgetFormDialog}; this class only creates the budget.
 */
public class CreateBudgetDialog extends AbstractBudgetFormDialog {

    private static final String DEFAULT_CURRENCY = "EUR";

    public CreateBudgetDialog(BudgetView parentView,
                              BudgetFacadeServiceApi service,
                              Runnable onSuccess) {
        super(I18n.t("budget.dialog.create.title"), onSuccess, "budget.dialog.create", true,
                parentView, service);
        setOkButtonText(I18n.t("budget.dialog.create.button"));

        buildForm();
        statusCombo.setValue(IEnumBudgetStatus.Types.DRAFT);
        yearField.setValue((double) LocalDate.now().getYear());
        currencyField.setValue(DEFAULT_CURRENCY);
    }

    @Override
    BudgetDto target() {
        BudgetDto dto = new BudgetDto();
        dto.setLineItems(new ArrayList<>());
        dto.setAllocations(new ArrayList<>());
        dto.setAdditionalFiles(new ArrayList<>());
        return dto;
    }

    @Override
    Long persist(BudgetDto dto) {
        ResponseEntity<BudgetDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("budget.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}
