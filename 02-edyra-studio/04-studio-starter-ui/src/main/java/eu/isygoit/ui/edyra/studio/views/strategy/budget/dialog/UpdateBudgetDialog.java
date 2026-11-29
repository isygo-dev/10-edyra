package eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog;

import eu.isygoit.api.BudgetFacadeServiceApi;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.strategy.budget.BudgetView;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

/**
 * Update dialog for {@link BudgetDto}. The form itself lives in
 * {@link AbstractBudgetFormDialog}; this class only updates the budget.
 * Existing attachments are downloaded / deleted immediately, new ones are
 * staged and uploaded once the budget is saved. Category and year of an
 * existing budget are immutable.
 */
public class UpdateBudgetDialog extends AbstractBudgetFormDialog {

    private final BudgetDto original;

    public UpdateBudgetDialog(BudgetView parentView,
                              BudgetFacadeServiceApi service,
                              BudgetDto original,
                              Runnable onSuccess) {
        super(I18n.t("budget.dialog.update.title", original.getCode() + " - " + original.getName()),
                onSuccess, "budget.dialog.update", false, parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("budget.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    boolean identityEditable() {
        return false;
    }

    @Override
    AdditionalFilesManager<BudgetLinkedFileDto> customizeFiles(AdditionalFilesManager<BudgetLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> service.download(original.getId(), fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateAdditionalFileCategory(original.getId(), fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response = service.deleteAdditionalFile(original.getId(), fileId);
                    return response.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }

    @Override
    BudgetDto target() {
        return original;
    }

    @Override
    Long persist(BudgetDto dto) {
        if (dto.getAdditionalFiles() == null) {
            dto.setAdditionalFiles(new ArrayList<>(additionalFilesManager.getFiles()));
        }
        ResponseEntity<BudgetDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("budget.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }
}
