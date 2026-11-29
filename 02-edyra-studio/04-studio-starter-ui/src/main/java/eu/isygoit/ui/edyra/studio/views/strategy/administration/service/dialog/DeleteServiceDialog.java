package eu.isygoit.ui.edyra.studio.views.strategy.administration.service.dialog;

import eu.isygoit.api.ServiceFacadeServiceApi;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.ServicesPanel;

public class DeleteServiceDialog extends DeleteActionDialog {

    public DeleteServiceDialog(ServicesPanel parentView,
                               ServiceFacadeServiceApi service,
                               ServiceMinDto dto,
                               Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("service.dialog.delete.title"),
                        I18n.t("service.dialog.delete.confirmation", dto.getName()),
                        I18n.t("service.dialog.delete.button"),
                        I18n.t("service.dialog.delete.invalid.code"),
                        I18n.t("service.dialog.delete.success"),
                        detail -> I18n.t("service.dialog.delete.error", detail)),
                () -> service.delete(dto.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}