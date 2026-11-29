package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolyear.dialog;

import eu.isygoit.api.InstitutionProfileServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.api.TimeTableConfigurationServiceApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.enums.IEnumSchoolYearStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.SchoolYearsPanel;
import org.springframework.http.ResponseEntity;

/**
 * Create dialog for {@link SchoolYearDto}. The form itself lives in
 * {@link AbstractSchoolYearFormDialog}; this class only creates the school year.
 */
public class CreateSchoolYearDialog extends AbstractSchoolYearFormDialog {

    private SchoolYearDto createdSchoolYear;

    public CreateSchoolYearDialog(SchoolYearsPanel parentView,
                                  SchoolYearFacadeServiceApi service,
                                  TimeTableConfigurationServiceApi configurationService,
                                  InstitutionProfileServiceApi institutionProfileService,
                                  Runnable onSuccess) {
        super(I18n.t("school.year.dialog.create.title"), onSuccess,
                "school.year.dialog.create", true, parentView, service,
                configurationService, institutionProfileService, null);
        setOkButtonText(I18n.t("school.year.dialog.create.button"));

        buildForm();
        statusCombo.setValue(IEnumSchoolYearStatus.Type.PLANNED);
    }

    @Override
    SchoolYearDto target() {
        return createdSchoolYear == null ? new SchoolYearDto() : createdSchoolYear;
    }

    @Override
    Long persist(SchoolYearDto dto) {
        ResponseEntity<SchoolYearDto> response = dto.getId() == null
                ? service.create(dto) : service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("school.year.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        dto.setId(response.getBody().getId());
        dto.setCode(response.getBody().getCode());
        createdSchoolYear = dto;
        if (dto.getCode() == null || dto.getCode().isBlank()) {
            append(I18n.t("school.year.timetable.configuration.save.error", "missing school year code"));
            return null;
        }
        return dto.getId();
    }
}
