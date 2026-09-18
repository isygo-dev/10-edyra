package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.edyra.mock.mock.RoomMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.room.RoomView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteRoomDialog extends PinBaseActionDialog {

    private final RoomView parentView;
    private final RoomMockService service;
    private final RoomDto room;

    public DeleteRoomDialog(RoomView parentView, RoomMockService service, RoomDto room, Runnable onSuccess) {
        super(
                I18n.t("room.dialog.delete.title"),
                buildMessage(room),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.room = room;

        setOkButtonText(I18n.t("room.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    private static String buildMessage(RoomDto dto) {
        return I18n.t("room.dialog.delete.confirmation", dto.getName());
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("room.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.deleteById(room.getId());
            append(I18n.t("room.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de la salle {}", room.getName(), e);
            append(I18n.t("room.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}