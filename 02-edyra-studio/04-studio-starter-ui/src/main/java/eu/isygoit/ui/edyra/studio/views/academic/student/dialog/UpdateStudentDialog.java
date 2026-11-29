package eu.isygoit.ui.edyra.studio.views.academic.student.dialog;

import eu.isygoit.api.ParentFacadeServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.common.files.OneFilesManager;
import eu.isygoit.ui.edyra.studio.views.academic.student.StudentView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

/**
 * Update dialog for {@link StudentDto}. The form itself lives in
 * {@link AbstractStudentFormDialog}; this class loads and updates the student.
 *
 * <p>The existing profile photo is <b>downloaded</b> through
 * {@link StudentFacadeServiceApi} (see
 * {@link AbstractStudentFormDialog#downloadProfileImage(Long)}); the DTO's
 * static {@code imagePath} is only used as a fallback.
 */
@Slf4j
public class UpdateStudentDialog extends AbstractStudentFormDialog {

    private final StudentDto original;

    public UpdateStudentDialog(StudentView parentView,
                               StudentFacadeServiceApi service,
                               ParentFacadeServiceApi parentService,
                               SchoolLevelServiceApi levelService,
                               SchoolClassServiceApi classService,
                               StudentDto original,
                               Runnable onSuccess) {
        super(I18n.t("student.dialog.update.title", original.getFirstName() + " " + original.getLastName()),
                onSuccess, "student.dialog.update",
                parentView, service, parentService, levelService, classService);
        this.original = original;
        setOkButtonText(I18n.t("student.dialog.update.button"));

        buildForm();
        fillFrom(original);
        if (original.getOriginalFileName() != null && !original.getOriginalFileName().isBlank()) {
            singleFileManager.setFile(original);
        }
        loadExistingFiles();
    }

    @Override
    String photoButtonKey() {
        return "student.field.change.image";
    }

    @Override
    String singleFileDropKey() {
        return "student.upload.drop.single.replace";
    }

    /**
     * Downloads the student avatar for {@code fillFrom(...)}.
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
            log.warn("Failed to download avatar for student {}", id, e);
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
    AdditionalFilesManager<StudentLinkedFileDto> customizeMultiFile(
            AdditionalFilesManager<StudentLinkedFileDto> manager) {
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
    StudentDto target() {
        return original;
    }

    @Override
    Long persist(StudentDto dto) {
        ResponseEntity<StudentDto> response;
        try {
            response = service.update(dto.getId(), dto);
        } catch (Exception e) {
            log.error("Failed to update student {}", dto.getId(), e);
            append(I18n.t("student.dialog.update.error", "—"));
            return null;
        }

        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            String reason = response == null
                    ? "no response"
                    : "HTTP " + response.getStatusCode();
            append(I18n.t("student.dialog.update.error", reason));
            return null;
        }
        return dto.getId();
    }

    /**
     * Attachments are not always part of the list payload: reload them when missing.
     */
    private void loadExistingFiles() {
        StudentDto source = original;
        boolean needsReload = original.getId() != null
                && (original.getAdditionalFiles() == null || original.getAdditionalFiles().isEmpty());

        if (needsReload) {
            try {
                ResponseEntity<StudentDto> response = service.findById(original.getId());
                if (response != null
                        && response.getStatusCode().is2xxSuccessful()
                        && response.getBody() != null) {
                    source = response.getBody();
                }
            } catch (Exception ex) {
                log.warn("Failed to reload full student {}", original.getId(), ex);
            }
        }

        additionalFilesManager.setFiles(source.getAdditionalFiles() != null
                ? new ArrayList<>(source.getAdditionalFiles())
                : new ArrayList<>());
    }
}