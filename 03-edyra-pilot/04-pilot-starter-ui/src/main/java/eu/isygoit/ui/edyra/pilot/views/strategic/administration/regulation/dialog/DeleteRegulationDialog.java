package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.RegulationsPanel;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteRegulationDialog extends PilotPinActionDialog {

    private final RegulationsPanel parentView;
    private final RegulationServiceApi service;
    private final RegulationMinDto regulation;

    public DeleteRegulationDialog(RegulationsPanel parentView,
                                  RegulationServiceApi service,
                                  RegulationMinDto regulation,
                                  Runnable onSuccess) {
        super(I18n.t("regulation.dialog.delete.title"),
                I18n.t("regulation.dialog.delete.confirmation", regulation.getKey()),
                onSuccess, true);
        this.parentView = parentView;
        this.service = service;
        this.regulation = regulation;

        setOkButtonText(I18n.t("regulation.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("regulation.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }
        parentView.showLoading(true);
        try {
            service.delete(regulation.getId());
            append(I18n.t("regulation.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Failed to delete regulation id={}", regulation.getId(), e);
            append(I18n.t("regulation.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}