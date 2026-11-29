package eu.isygoit.ui.edyra.studio.views.strategy.administration.service.dialog;

import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceLinkedFileDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.files.AdditionalFilesManager;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.ServicesPanel;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

public class UpdateServiceDialog extends AbstractServiceFormDialog {

    private final ServiceDto original;

    public UpdateServiceDialog(ServicesPanel parentView,
                               ServiceFacadeServiceApi service,
                               DepartmentFacadeServiceApi departmentService,
                               ServiceDto original,
                               Runnable onSuccess) {
        super(I18n.t("service.dialog.update.title", original.getName()), onSuccess,
                "service.dialog.update", false, parentView, service, departmentService);
        this.original = original;
        setOkButtonText(I18n.t("service.dialog.update.button"));

        buildForm();
        fillFrom(original);
        additionalFilesManager.setFiles(original.getAdditionalFiles() != null
                ? new ArrayList<>(original.getAdditionalFiles())
                : new ArrayList<>());
    }

    @Override
    AdditionalFilesManager<ServiceLinkedFileDto> customizeFiles(
            AdditionalFilesManager<ServiceLinkedFileDto> manager) {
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
    ServiceDto target() {
        return original;
    }

    @Override
    Long persist(ServiceDto dto) {
        if (dto.getAdditionalFiles() == null) {
            dto.setAdditionalFiles(new ArrayList<>(additionalFilesManager.getFiles()));
        }
        ResponseEntity<ServiceDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("service.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }
}