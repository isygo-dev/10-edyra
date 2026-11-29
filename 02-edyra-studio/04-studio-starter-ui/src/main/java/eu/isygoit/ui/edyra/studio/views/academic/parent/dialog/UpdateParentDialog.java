package eu.isygoit.ui.edyra.studio.views.academic.parent.dialog;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.studio.views.academic.parent.ParentView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

/**
 * Update dialog for {@link ParentDto}. The form itself lives in
 * {@link AbstractParentFormDialog}; this class loads and updates the parent.
 *
 * <p>The existing profile photo is <b>downloaded</b> through
 * {@link ParentFacadeServiceApi} (see
 * {@link AbstractParentFormDialog#downloadProfileImage(Long)}); the DTO's
 * static {@code imagePath} is only used as a fallback.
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
            singleFileManager.setFile(original);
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

    /**
     * Downloads the parent avatar for {@code fillFrom(...)}.
     */
    @Override
    protected byte[] downloadProfileImage(Long id) {
        if (service == null || id == null) return null;
        try {
            ResponseEntity<Resource> response = service.downloadImage(id);
            if (response != null
                    && response.getStatusCode().is2xxSuccessful()
                    && response.getBody() != null) {
                return response.getBody().getContentAsByteArray();
            }
        } catch (Exception e) {
            log.warn("Failed to download avatar for parent {}", id, e);
        }
        return null;
    }

    @Override
    OneFilesManager customizeSingleFile(OneFilesManager manager) {
        return manager
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateFileCategory(original.getId(), category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .downloader((fileId, version) -> service.downloadFile(original.getId(), null));
    }

    @Override
    AdditionalFilesManager<ParentLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<ParentLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> service.download(original.getId(), fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateAdditionalFileCategory(original.getId(), fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response = service.deleteAdditionalFile(original.getId(), fileId);
                    return response != null
                            && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }

    @Override
    ParentDto target() {
        return original;
    }

    @Override
    Long persist(ParentDto dto) {
        ResponseEntity<ParentDto> response;
        try {
            response = service.update(dto.getId(), dto);
        } catch (Exception e) {
            log.error("Failed to update parent {}", dto.getId(), e);
            append(I18n.t("parent.dialog.update.error", "—"));
            return null;
        }

        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            String reason = response == null
                    ? "no response"
                    : "HTTP " + response.getStatusCode();
            append(I18n.t("parent.dialog.update.error", reason));
            return null;
        }
        return dto.getId();
    }

    /**
     * Attachments are not always part of the list payload: reload them when missing.
     */
    private void loadExistingFiles() {
        ParentDto source = original;
        boolean needsReload = original.getId() != null
                && (original.getAdditionalFiles() == null || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                ResponseEntity<ParentDto> response = service.findById(original.getId());
                if (response != null
                        && response.getStatusCode().is2xxSuccessful()
                        && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full parent {}", original.getId(), ex);
            }
        }

        additionalFilesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }
}