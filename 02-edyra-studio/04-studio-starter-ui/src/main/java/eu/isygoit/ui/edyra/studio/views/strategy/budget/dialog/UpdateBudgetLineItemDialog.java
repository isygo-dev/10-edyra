package eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog;

import eu.isygoit.api.BudgetLineFacadeServiceApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

/**
 * Update dialog for {@link BudgetLineItemDto}. The form itself lives in
 * {@link AbstractBudgetLineItemFormDialog}; this class only updates the line.
 */
public class UpdateBudgetLineItemDialog extends AbstractBudgetLineItemFormDialog {

    private final BudgetLineItemDto original;

    public UpdateBudgetLineItemDialog(BudgetLineFacadeServiceApi lineService,
                                      BudgetLineItemDto original,
                                      Runnable onSuccess) {
        super(I18n.t("budget.line.dialog.update.title", original.getName()), onSuccess,
                "budget.line.dialog.update", false, lineService);
        this.original = original;
        setOkButtonText(I18n.t("budget.line.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    AdditionalFilesManager<BudgetLineLinkedFileDto> customizeFiles(
            AdditionalFilesManager<BudgetLineLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> lineService.download(original.getId(), fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = lineService.updateAdditionalFileCategory(original.getId(), fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response = lineService.deleteAdditionalFile(original.getId(), fileId);
                    return response.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }

    @Override
    BudgetLineItemDto target() {
        return original;
    }

    @Override
    Long persist(BudgetLineItemDto dto) {
        if (dto.getAdditionalFiles() == null) {
            dto.setAdditionalFiles(new ArrayList<>(additionalFilesManager.getFiles()));
        }
        ResponseEntity<BudgetLineItemDto> response = lineService.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("budget.line.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }
}
