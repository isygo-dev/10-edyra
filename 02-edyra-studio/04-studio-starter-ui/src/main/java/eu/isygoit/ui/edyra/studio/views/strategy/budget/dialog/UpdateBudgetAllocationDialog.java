package eu.isygoit.ui.edyra.studio.views.strategy.budget.dialog;

import eu.isygoit.api.BudgetAllocationFacadeServiceApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

/**
 * Update dialog for {@link BudgetAllocationDto}. The form itself lives in
 * {@link AbstractBudgetAllocationFormDialog}; this class only updates the allocation.
 */
public class UpdateBudgetAllocationDialog extends AbstractBudgetAllocationFormDialog {

    private final BudgetAllocationDto original;

    public UpdateBudgetAllocationDialog(BudgetAllocationFacadeServiceApi allocationService,
                                        BudgetAllocationDto original,
                                        Runnable onSuccess) {
        super(I18n.t("budget.allocation.dialog.update.title", targetNameForTitle(original)), onSuccess,
                "budget.allocation.dialog.update", false, allocationService);
        this.original = original;
        setOkButtonText(I18n.t("budget.allocation.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    private static String targetNameForTitle(BudgetAllocationDto dto) {
        if (dto == null) return "-";
        String name = dto.getTargetName();
        return name != null && !name.isBlank() ? name : "-";
    }

    @Override
    AdditionalFilesManager<BudgetAllocationLinkedFileDto> customizeFiles(
            AdditionalFilesManager<BudgetAllocationLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> allocationService.download(original.getId(), fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = allocationService.updateAdditionalFileCategory(original.getId(), fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response =
                            allocationService.deleteAdditionalFile(original.getId(), fileId);
                    return response.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }

    @Override
    BudgetAllocationDto target() {
        return original;
    }

    @Override
    Long persist(BudgetAllocationDto dto) {
        if (dto.getAdditionalFiles() == null) {
            dto.setAdditionalFiles(new ArrayList<>(additionalFilesManager.getFiles()));
        }
        ResponseEntity<BudgetAllocationDto> response = allocationService.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("budget.allocation.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }
}
