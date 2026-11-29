package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoollevel.dialog;

import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.SchoolLevelsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

/**
 * Update dialog for {@link SchoolLevelDto}. The form itself lives in
 * {@link AbstractSchoolLevelFormDialog}; this class loads the existing files
 * and updates the level.
 *
 * <ul>
 *   <li>Existing files: download via {@code service.download}, delete via
 *       {@code service.deleteAdditionalFile}.</li>
 *   <li>New files: queued locally and flushed after {@code service.update(...)}.</li>
 * </ul>
 */
@Slf4j
public class UpdateSchoolLevelDialog extends AbstractSchoolLevelFormDialog {

    private final SchoolLevelDto original;

    public UpdateSchoolLevelDialog(SchoolLevelsPanel parentView,
                                   SchoolLevelFacadeServiceApi service,
                                   SchoolLevelDto original,
                                   Runnable onSuccess) {
        super(I18n.t("school.level.dialog.update.title", original.getName()), onSuccess,
                "school.level.dialog.update", false, parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("school.level.dialog.update.button"));

        buildForm();
        fillFrom(original);
        loadExistingFiles();
    }

    @Override
    AdditionalFilesManager<SchoolLevelLinkedFileDto> customizeFiles(
            AdditionalFilesManager<SchoolLevelLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> service.download(original.getId(), fileId, version))
                .categoryUpdater((fileId, category) -> {
                    var response = service.updateAdditionalFileCategory(original.getId(), fileId, category);
                    return response != null && response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response =
                            service.deleteAdditionalFile(original.getId(), fileId);
                    return response.getStatusCode().is2xxSuccessful()
                            && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }

    @Override
    SchoolLevelDto target() {
        return original;
    }

    @Override
    Long persist(SchoolLevelDto dto) {
        // Keep the DTO in sync with the committed list even if onFilesChanged did not fire.
        if (dto.getAdditionalFiles() == null) {
            dto.setAdditionalFiles(new ArrayList<>(additionalFilesManager.getFiles()));
        }

        ResponseEntity<SchoolLevelDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("school.level.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }

    /**
     * The list endpoint returns min DTOs without {@code additionalFiles}: when the
     * DTO has none, re-fetch the full DTO by id so the file list can be rendered.
     */
    private void loadExistingFiles() {
        SchoolLevelDto source = original;

        boolean needsReload = original.getId() != null
                && (original.getAdditionalFiles() == null || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                var response = service.findById(original.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full school level {}", original.getId(), ex);
            }
        }

        additionalFilesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }
}
