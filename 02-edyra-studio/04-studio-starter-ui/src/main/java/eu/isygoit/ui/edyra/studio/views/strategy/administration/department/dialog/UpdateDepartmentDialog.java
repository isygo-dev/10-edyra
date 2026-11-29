package eu.isygoit.ui.edyra.studio.views.strategy.administration.department.dialog;

import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.DepartmentsPanel;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

public class UpdateDepartmentDialog extends AbstractDepartmentFormDialog {

    private final DepartmentDto original;

    public UpdateDepartmentDialog(DepartmentsPanel parentView,
                                  DepartmentFacadeServiceApi service,
                                  ServiceFacadeServiceApi serviceService,
                                  SchoolSiteServiceApi schoolSiteService,
                                  DepartmentDto original,
                                  Runnable onSuccess) {
        super(I18n.t("department.dialog.update.title", original.getName()), onSuccess,
                "department.dialog.update", false, parentView, service, serviceService, schoolSiteService);
        this.original = original;
        setOkButtonText(I18n.t("department.dialog.update.button"));

        buildForm();
        fillFrom(original);
        additionalFilesManager.setFiles(original.getAdditionalFiles() != null
                ? new ArrayList<>(original.getAdditionalFiles())
                : new ArrayList<>());
    }

    @Override
    AdditionalFilesManager<DepartmentLinkedFileDto> customizeFiles(
            AdditionalFilesManager<DepartmentLinkedFileDto> manager) {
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
    DepartmentDto target() {
        return original;
    }

    @Override
    Long persist(DepartmentDto dto) {
        if (dto.getAdditionalFiles() == null) {
            dto.setAdditionalFiles(new ArrayList<>(additionalFilesManager.getFiles()));
        }
        ResponseEntity<DepartmentDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("department.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }
}