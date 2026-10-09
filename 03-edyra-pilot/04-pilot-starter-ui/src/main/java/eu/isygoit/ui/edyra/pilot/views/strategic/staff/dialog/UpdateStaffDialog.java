package eu.isygoit.ui.edyra.pilot.views.strategic.staff.dialog;

import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.api.SubjectServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.pilot.views.strategic.staff.StaffView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * Update dialog for {@link StaffDto}. The form itself lives in
 * {@link AbstractStaffFormDialog}; this class only loads and updates the staff member.
 */
@Slf4j
public class UpdateStaffDialog extends AbstractStaffFormDialog {

    private final StaffDto original;

    public UpdateStaffDialog(StaffView parentView,
                             StaffFacadeServiceApi service,
                             SchoolLevelServiceApi levelService,
                             SubjectServiceApi subjectService,
                             StaffDto original,
                             Runnable onSuccess) {
        this(service, levelService, subjectService, original, onSuccess,
                parentView == null ? null : parentView::showLoading);
    }

    public UpdateStaffDialog(StaffFacadeServiceApi service,
                             SchoolLevelServiceApi levelService,
                             SubjectServiceApi subjectService,
                             StaffDto original,
                             Runnable onSuccess,
                             Consumer<Boolean> loadingHandler) {
        super(I18n.t("staff.dialog.update.title", original.getFirstName() + " " + original.getLastName()),
                onSuccess, "staff.dialog.update", loadingHandler, service, levelService, subjectService);
        this.original = original;
        setOkButtonText(I18n.t("staff.dialog.update.button"));

        buildForm();
        fillFrom(original);
        if (original.getOriginalFileName() != null && !original.getOriginalFileName().isBlank()) {
            singleFileManager.setFile(original.getOriginalFileName(), original.getType(), original.getId());
        }
        loadExistingFiles();
    }

    @Override
    String photoButtonKey() {
        return "staff.field.change.image";
    }

    @Override
    String singleFileDropKey() {
        return "staff.upload.drop.single.replace";
    }

    @Override
    int emptyLeaveDays() {
        return 0;
    }

    @Override
    OneFilesManager customizeSingleFile(OneFilesManager manager) {
        return manager.downloader((fileId, version) -> service.downloadFile(original.getId(), null));
    }

    @Override
    AdditionalFilesManager<StaffLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<StaffLinkedFileDto> manager) {
        return manager
                .downloader((fileId, version) -> service.download(original.getId(), fileId, version))
                .deleter(fileId -> {
                    ResponseEntity<Boolean> response = service.deleteAdditionalFile(original.getId(), fileId);
                    return response.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(response.getBody());
                })
                .onFilesChanged(original::setAdditionalFiles);
    }

    @Override
    StaffDto target() {
        return original;
    }

    @Override
    Long persist(StaffDto dto) {
        ResponseEntity<StaffDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("staff.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }

    /** Attachments are not always part of the list payload: reload them when missing. */
    private void loadExistingFiles() {
        StaffDto source = original;
        boolean needsReload = original.getId() != null
                && (original.getAdditionalFiles() == null || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                var response = service.findById(original.getId());
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full staff {}", original.getId(), ex);
            }
        }

        filesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }
}
