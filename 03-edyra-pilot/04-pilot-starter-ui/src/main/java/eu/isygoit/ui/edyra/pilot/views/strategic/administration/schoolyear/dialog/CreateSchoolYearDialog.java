package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoolyear.dialog;

import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolYearsPanel;
import org.springframework.http.ResponseEntity;

/**
 * Create dialog for {@link SchoolYearDto}. The form itself lives in
 * {@link AbstractSchoolYearFormDialog}; this class only creates the school year.
 */
public class CreateSchoolYearDialog extends AbstractSchoolYearFormDialog {

    public CreateSchoolYearDialog(SchoolYearsPanel parentView,
                                  SchoolYearFacadeServiceApi service,
                                  Runnable onSuccess) {
        super(I18n.t("school.year.dialog.create.title"), onSuccess,
                "school.year.dialog.create", true, parentView, service);
        setOkButtonText(I18n.t("school.year.dialog.create.button"));

        buildForm();
        activeCheckbox.setValue(false);
    }

    @Override
    SchoolYearDto target() {
        return new SchoolYearDto();
    }

    @Override
    Long persist(SchoolYearDto dto) {
        ResponseEntity<SchoolYearDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("school.year.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}
