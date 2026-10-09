package eu.isygoit.ui.edyra.pilot.views.strategic.resources.dialog;

import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.resources.ResourcesView;

public class DeleteResourceDialog extends DeleteActionDialog {

    public DeleteResourceDialog(ResourcesView parentView, ResourceServiceApi service, ResourceMinDto resource, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("resource.dialog.delete.title"),
                        I18n.t("resource.dialog.delete.confirmation", resource.getName()),
                        I18n.t("resource.dialog.delete.button"),
                        I18n.t("resource.dialog.delete.invalid.code"),
                        I18n.t("resource.dialog.delete.success"),
                        detail -> I18n.t("resource.dialog.delete.error", detail)),
                () -> service.delete(resource.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
