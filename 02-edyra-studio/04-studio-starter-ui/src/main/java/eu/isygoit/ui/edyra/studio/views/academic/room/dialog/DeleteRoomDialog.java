package eu.isygoit.ui.edyra.studio.views.academic.room.dialog;

import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.academic.room.RoomView;

public class DeleteRoomDialog extends DeleteActionDialog {

    public DeleteRoomDialog(RoomView parentView, RoomServiceApi service, RoomMinDto room, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("room.dialog.delete.title"),
                        I18n.t("room.dialog.delete.confirmation", room.getName()),
                        I18n.t("room.dialog.delete.button"),
                        I18n.t("room.dialog.delete.invalid.code"),
                        I18n.t("room.dialog.delete.success"),
                        detail -> I18n.t("room.dialog.delete.error", detail)),
                () -> service.delete(room.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
