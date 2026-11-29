package eu.isygoit.ui.edyra.studio.views.communication.messages.dialog;

import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.communication.messages.MessageView;

public class DeleteMessageDialog extends DeleteActionDialog {

    public DeleteMessageDialog(MessageView parentView,
                               MessageServiceApi service,
                               MessageMinDto message,
                               Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("message.dialog.delete.title"),
                        I18n.t("message.dialog.delete.confirmation", message.getTitle()),
                        I18n.t("message.dialog.delete.button"),
                        I18n.t("message.dialog.delete.invalid.code"),
                        I18n.t("message.dialog.delete.success"),
                        detail -> I18n.t("message.dialog.delete.error", detail)),
                () -> service.delete(message.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}