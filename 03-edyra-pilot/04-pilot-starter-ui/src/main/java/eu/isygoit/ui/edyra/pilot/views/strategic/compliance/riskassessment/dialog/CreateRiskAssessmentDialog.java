package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.riskassessment.dialog;

import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.enums.IEnumRiskAssessmentStatus;
import eu.isygoit.enums.IEnumRiskLevel;
import eu.isygoit.i18n.I18n;

import java.time.LocalDate;

/**
 * Create dialog for {@link RiskAssessmentDto}. The form itself lives in
 * {@link AbstractRiskAssessmentFormDialog}; this class only creates the assessment.
 */
public class CreateRiskAssessmentDialog extends AbstractRiskAssessmentFormDialog {

    public CreateRiskAssessmentDialog(RiskAssessmentServiceApi service, Runnable onSuccess) {
        super(I18n.t("risk.dialog.create.title"), onSuccess, "risk.dialog.create", service);
        setOkButtonText(I18n.t("risk.dialog.create.button"));

        buildForm();
        riskLevelCombo.setValue(IEnumRiskLevel.Types.MEDIUM);
        assessmentDatePicker.setValue(LocalDate.now());
        statusCombo.setValue(IEnumRiskAssessmentStatus.Types.OPEN);
    }

    @Override
    RiskAssessmentDto target() {
        return new RiskAssessmentDto();
    }

    @Override
    void persist(RiskAssessmentDto dto) {
        service.create(dto);
    }
}
