package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog;

import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolLevelsPanel;
import org.springframework.http.ResponseEntity;

/**
 * Create dialog for {@link SchoolLevelDto}. The form itself lives in
 * {@link AbstractSchoolLevelFormDialog}; this class only creates the level.
 */
public class CreateSchoolLevelDialog extends AbstractSchoolLevelFormDialog {

    public CreateSchoolLevelDialog(SchoolLevelsPanel parentView,
                                   SchoolLevelFacadeServiceApi service,
                                   Runnable onSuccess) {
        super(I18n.t("school.level.dialog.create.title"), onSuccess,
                "school.level.dialog.create", true, parentView, service);
        setOkButtonText(I18n.t("school.level.dialog.create.button"));

        buildForm();
        activeCheckbox.setValue(true);
    }

    @Override
    SchoolLevelDto target() {
        return new SchoolLevelDto();
    }

    @Override
    Long persist(SchoolLevelDto dto) {
        ResponseEntity<SchoolLevelDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("school.level.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}
