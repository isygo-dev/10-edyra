package eu.isygoit.ui.edyra.pilot.views.strategic.administration.regulation.dialog;

import eu.isygoit.api.RegulationServiceApi;
import eu.isygoit.dto.data.RegulationMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.RegulationsPanel;

public class DeleteRegulationDialog extends DeleteActionDialog {

    public DeleteRegulationDialog(RegulationsPanel parentView, RegulationServiceApi service, RegulationMinDto regulation, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("regulation.dialog.delete.title"),
                        I18n.t("regulation.dialog.delete.confirmation", regulation.getKey()),
                        I18n.t("regulation.dialog.delete.button"),
                        I18n.t("regulation.dialog.delete.invalid.code"),
                        I18n.t("regulation.dialog.delete.success"),
                        detail -> I18n.t("regulation.dialog.delete.error", detail)),
                () -> service.delete(regulation.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
