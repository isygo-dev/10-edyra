package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.riskassessment.dialog;

import eu.isygoit.api.RiskAssessmentServiceApi;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;

public class DeleteRiskAssessmentDialog extends DeleteActionDialog {

    public DeleteRiskAssessmentDialog(RiskAssessmentServiceApi service, RiskAssessmentDto dto, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("risk.dialog.delete.title"),
                        I18n.t("risk.dialog.delete.confirmation", dto.getName()),
                        I18n.t("risk.dialog.delete.button"),
                        I18n.t("risk.dialog.delete.invalid.code"),
                        I18n.t("risk.dialog.delete.success"),
                        detail -> I18n.t("risk.dialog.delete.error", detail)),
                () -> service.delete(dto.getId()),
                onSuccess,
                null,
                null);
    }
}
