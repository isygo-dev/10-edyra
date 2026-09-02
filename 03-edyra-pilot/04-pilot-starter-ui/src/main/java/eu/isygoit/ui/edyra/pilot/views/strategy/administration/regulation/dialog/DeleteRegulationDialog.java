package eu.isygoit.ui.edyra.pilot.views.strategy.administration.regulation.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.service.edyra.RegulationService;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.AdministrationView;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.RegulationsPanel;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteRegulationDialog extends PinBaseActionDialog {
    private final RegulationsPanel parentView;
    private final RegulationService service;
    private final RegulationDto regulation;

    public DeleteRegulationDialog(RegulationsPanel parentView, RegulationService service,
                                  RegulationDto regulation, Runnable onSuccess) {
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
            service.deleteById(regulation.getId());
            append(I18n.t("regulation.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur suppression règle {}", regulation.getId(), e);
            append(I18n.t("regulation.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}