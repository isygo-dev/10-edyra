package eu.isygoit.ui.edyra.studio.views.strategy.administration.department.dialog;

import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.api.SchoolSiteServiceApi;
import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.DepartmentsPanel;
import org.springframework.http.ResponseEntity;

public class CreateDepartmentDialog extends AbstractDepartmentFormDialog {

    public CreateDepartmentDialog(DepartmentsPanel parentView,
                                  DepartmentFacadeServiceApi service,
                                  ServiceFacadeServiceApi serviceService,
                                  SchoolSiteServiceApi schoolSiteService,
                                  Runnable onSuccess) {
        super(I18n.t("department.dialog.create.title"), onSuccess,
                "department.dialog.create", true, parentView, service, serviceService, schoolSiteService);
        setOkButtonText(I18n.t("department.dialog.create.button"));
        buildForm();
        activeCheckbox.setValue(false);
    }

    @Override
    DepartmentDto target() {
        return new DepartmentDto();
    }

    @Override
    Long persist(DepartmentDto dto) {
        ResponseEntity<DepartmentDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("department.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}