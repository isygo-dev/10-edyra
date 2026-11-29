package eu.isygoit.ui.edyra.studio.views.strategy.staff.dialog;

import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.DepartmentServiceApi;
import eu.isygoit.api.ServiceServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.studio.views.strategy.staff.StaffView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * Update dialog for {@link StaffDto}. The form itself lives in
 * {@link AbstractStaffFormDialog}; this class loads and updates the staff member.
 *
 * <p>The existing profile photo is <b>downloaded</b> through
 * {@link StaffFacadeServiceApi} (see
 * {@link AbstractStaffFormDialog#downloadProfileImage(Long)}); the DTO's
 * static {@code imagePath} is only used as a fallback.
 *
 * <p>The current staff is excluded from the manager picker through
 * {@link #excludedStaffId()} — a staff member can never manage themselves.
 */
@Slf4j
public class UpdateStaffDialog extends AbstractStaffFormDialog {

    private final StaffDto original;

    public UpdateStaffDialog(StaffView parentView,
                             StaffFacadeServiceApi service,
                             ServiceServiceApi serviceLookupApi,
                             DepartmentServiceApi departmentLookupApi,
                             AnnexServiceApi annexService,
                             StaffDto original,
                             Runnable onSuccess) {
        this(service, serviceLookupApi, departmentLookupApi,
                annexService, original, onSuccess,
                parentView == null ? null : parentView::showLoading);
    }

    public UpdateStaffDialog(StaffFacadeServiceApi service,
                             ServiceServiceApi serviceLookupApi,
                             DepartmentServiceApi departmentLookupApi,
                             AnnexServiceApi annexService,
                             StaffDto original,
                             Runnable onSuccess,
                             Consumer<Boolean> loadingHandler) {
        super(I18n.t("staff.dialog.update.title", original.getFirstName() + " " + original.getLastName()),
                onSuccess, "staff.dialog.update", loadingHandler,
                service,
                serviceLookupApi, departmentLookupApi, annexService);
        this.original = original;
        setOkButtonText(I18n.t("staff.dialog.update.button"));

        buildForm();
        fillFrom(original);
        if (original.getOriginalFileName() != null && !original.getOriginalFileName().isBlank()) {
            singleFileManager.setFile(original);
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
    Long excludedStaffId() {
        return original == null ? null : original.getId();
    }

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
            log.warn("Failed to download avatar for staff {}", id, e);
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
    AdditionalFilesManager<StaffLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<StaffLinkedFileDto> manager) {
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
    StaffDto target() {
        return original;
    }

    @Override
    Long persist(StaffDto dto) {
        ResponseEntity<StaffDto> response;
        try {
            response = service.update(dto.getId(), dto);
        } catch (Exception e) {
            log.error("Failed to update staff {}", dto.getId(), e);
            append(I18n.t("staff.dialog.update.error", "—"));
            return null;
        }

        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            String reason = response == null
                    ? "no response"
                    : "HTTP " + response.getStatusCode();
            append(I18n.t("staff.dialog.update.error", reason));
            return null;
        }
        return dto.getId();
    }

    private void loadExistingFiles() {
        StaffDto source = original;
        boolean needsReload = original.getId() != null
                && (original.getAdditionalFiles() == null || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                ResponseEntity<StaffDto> response = service.findById(original.getId());
                if (response != null
                        && response.getStatusCode().is2xxSuccessful()
                        && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full staff {}", original.getId(), ex);
            }
        }

        additionalFilesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }
}