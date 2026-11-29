package eu.isygoit.ui.edyra.studio.views.strategy.administration.academicperiod.dialog;

import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.enums.IEnumAcademicPeriodStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.AcademicPeriodsPanel;
import org.springframework.http.ResponseEntity;

/**
 * Create dialog for {@link AcademicPeriodDto}. The form itself lives in
 * {@link AbstractAcademicPeriodFormDialog}; this class only creates the period.
 */
public class CreateAcademicPeriodDialog extends AbstractAcademicPeriodFormDialog {

    public CreateAcademicPeriodDialog(AcademicPeriodsPanel parentView,
                                      AcademicPeriodFacadeServiceApi service,
                                      SchoolYearFacadeServiceApi schoolYearService,
                                      Runnable onSuccess) {
        super(I18n.t("period.dialog.create.title"), onSuccess, "period.dialog.create", true,
                parentView, service, schoolYearService);
        setOkButtonText(I18n.t("period.dialog.create.button"));

        buildForm();
        statusCombo.setValue(IEnumAcademicPeriodStatus.Types.OPEN);
    }

    @Override
    AcademicPeriodDto target() {
        return new AcademicPeriodDto();
    }

    @Override
    Long persist(AcademicPeriodDto dto) {
        ResponseEntity<AcademicPeriodDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("period.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}
