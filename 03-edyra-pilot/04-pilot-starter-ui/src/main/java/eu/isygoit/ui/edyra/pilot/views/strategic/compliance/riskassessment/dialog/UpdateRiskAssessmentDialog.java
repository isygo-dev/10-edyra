package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.riskassessment.dialog;

import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.i18n.I18n;

/**
 * Update dialog for {@link RiskAssessmentDto}. The form itself lives in
 * {@link AbstractRiskAssessmentFormDialog}; this class only updates the assessment.
 */
public class UpdateRiskAssessmentDialog extends AbstractRiskAssessmentFormDialog {

    private final RiskAssessmentDto original;

    public UpdateRiskAssessmentDialog(RiskAssessmentServiceApi service,
                                      RiskAssessmentDto original,
                                      Runnable onSuccess) {
        super(I18n.t("risk.dialog.update.title", original.getName()), onSuccess,
                "risk.dialog.update", service);
        this.original = original;
        setOkButtonText(I18n.t("risk.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    RiskAssessmentDto target() {
        return original;
    }

    @Override
    void persist(RiskAssessmentDto dto) {
        // Bug fix: this dialog used to call service.create(...) instead of update.
        service.update(dto.getId(), dto);
    }
}
