package eu.isygoit.ui.edyra.pilot.views.strategy.administration.service.dialog;

import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.ServicesPanel;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.ServicesPanel;
import org.springframework.http.ResponseEntity;

public class CreateServiceDialog extends AbstractServiceFormDialog {

    public CreateServiceDialog(ServicesPanel parentView,
                               ServiceFacadeServiceApi service,
                               DepartmentFacadeServiceApi departmentService,
                               Runnable onSuccess) {
        super(I18n.t("service.dialog.create.title"), onSuccess,
                "service.dialog.create", true, parentView, service, departmentService);
        setOkButtonText(I18n.t("service.dialog.create.button"));
        buildForm();
        activeCheckbox.setValue(false);
    }

    @Override
    ServiceDto target() {
        return new ServiceDto();
    }

    @Override
    Long persist(ServiceDto dto) {
        ResponseEntity<ServiceDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("service.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}