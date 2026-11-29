package eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.dialog;

import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.RecipientGroupView;

public class DeleteRecipientGroupDialog extends DeleteActionDialog {

    public DeleteRecipientGroupDialog(RecipientGroupView parentView,
                                      RecipientGroupServiceApi service,
                                      RecipientGroupMinDto group,
                                      Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("recipient.group.dialog.delete.title"),
                        I18n.t("recipient.group.dialog.delete.confirmation", group.getName()),
                        I18n.t("recipient.group.dialog.delete.button"),
                        I18n.t("recipient.group.dialog.delete.invalid.code"),
                        I18n.t("recipient.group.dialog.delete.success"),
                        detail -> I18n.t("recipient.group.dialog.delete.error", detail)),
                () -> service.delete(group.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}