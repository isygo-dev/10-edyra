package eu.isygoit.ui.edyra.pilot.views.strategic.administration.academicperiod.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.AcademicPeriodsPanel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

@Slf4j
public class DeleteAcademicPeriodDialog extends PilotPinActionDialog {

    private final AcademicPeriodsPanel parentView;
    private final AcademicPeriodFacadeServiceApi service;
    private final AcademicPeriodMinDto period;

    public DeleteAcademicPeriodDialog(AcademicPeriodsPanel parentView,
                                      AcademicPeriodFacadeServiceApi service,
                                      AcademicPeriodMinDto period,
                                      Runnable onSuccess) {
        super(I18n.t("period.dialog.delete.title"),
                I18n.t("period.dialog.delete.confirmation", period.getName()),
                onSuccess, true);
        this.parentView = parentView;
        this.service = service;
        this.period = period;

        setOkButtonText(I18n.t("period.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("period.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            ResponseEntity<?> response = service.delete(period.getId());
            if (response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("period.dialog.delete.success"));
                return true;
            } else {
                append(I18n.t("period.dialog.delete.error", "HTTP " + response.getStatusCode()));
                return false;
            }
        } catch (Exception e) {
            log.error("Error deleting academic period {}", period.getId(), e);
            append(I18n.t("period.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}