package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.riskassessment.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.RiskAssessmentServiceApi;                 // ✅ was ComplianceServiceApi
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteRiskAssessmentDialog extends PilotPinActionDialog {

    private final RiskAssessmentServiceApi service;              // ✅
    private final RiskAssessmentDto dto;

    public DeleteRiskAssessmentDialog(RiskAssessmentServiceApi service,   // ✅
                                      RiskAssessmentDto dto,
                                      Runnable onSuccess) {
        super(I18n.t("risk.dialog.delete.title"),
                I18n.t("risk.dialog.delete.confirmation", dto.getName()),
                onSuccess, true);
        this.service = service;
        this.dto = dto;

        setOkButtonText(I18n.t("risk.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("risk.dialog.delete.invalid.code"));
            return false;
        }
        try {
            service.delete(dto.getId());        // ✅ now resolves
            append(I18n.t("risk.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Error deleting risk assessment {}", dto.getId(), e);
            append(I18n.t("risk.dialog.delete.error", e.getMessage()));
            return false;
        }
    }
}