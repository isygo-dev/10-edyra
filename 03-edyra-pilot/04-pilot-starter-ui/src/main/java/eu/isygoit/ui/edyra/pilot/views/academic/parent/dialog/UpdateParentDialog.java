package eu.isygoit.ui.edyra.pilot.views.academic.parent.dialog;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.academic.parent.ParentView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

/**
 * Update dialog for {@link ParentDto}. The form itself lives in
 * {@link AbstractParentFormDialog}; this class only loads and updates the parent.
 */
@Slf4j
public class UpdateParentDialog extends AbstractParentFormDialog {

    private final ParentDto original;

    public UpdateParentDialog(ParentView parentView,
                              ParentFacadeServiceApi service,
                              ParentDto original,
                              Runnable onSuccess) {
        super(I18n.t("parent.dialog.update.title", original.getFirstName() + " " + original.getLastName()),
                onSuccess, "parent.dialog.update", parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("parent.dialog.update.button"));

        buildForm();
        fillFrom(original);
        if (original.getOriginalFileName() != null && !original.getOriginalFileName().isBlank()) {
            singleFileManager.setFile(original.getOriginalFileName(), original.getType(), original.getId());
        }
        loadExistingFiles();
    }

    @Override
    String photoButtonKey() {
        return "parent.field.change.image";
    }

    @Override
    String singleFileDropKey() {
        return "parent.upload.drop.single.replace";
    }

    @Override
    OneFilesManager customizeSingleFile(OneFilesManager manager) {
        return manager.downloader((fileId, version) -> service.downloadFile(original.getId(), null));
    }

    @Override
    AdditionalFilesManager<ParentLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<ParentLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> service.download(original.getId(), fileId, version))
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response = service.deleteAdditionalFile(original.getId(), fileId);
                    return response.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }

    @Override
    ParentDto target() {
        return original;
    }

    @Override
    Long persist(ParentDto dto) {
        ResponseEntity<ParentDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("parent.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }

    /** Attachments are not always part of the list payload: reload them when missing. */
    private void loadExistingFiles() {
        ParentDto source = original;
        boolean needsReload = original.getId() != null
                && (original.getAdditionalFiles() == null || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                var response = service.findById(original.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full parent {}", original.getId(), ex);
            }
        }

        filesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }
}
