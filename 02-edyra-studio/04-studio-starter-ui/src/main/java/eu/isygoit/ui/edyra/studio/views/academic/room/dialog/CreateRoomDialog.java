package eu.isygoit.ui.edyra.studio.views.academic.room.dialog;

import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.room.RoomView;

/**
 * Create dialog for {@link RoomDto}. The form itself lives in
 * {@link AbstractRoomFormDialog}; this class only creates the room.
 */
public class CreateRoomDialog extends AbstractRoomFormDialog {

    public CreateRoomDialog(RoomView parentView,
                            RoomServiceApi service,
                            Runnable onSuccess) {
        super(I18n.t("room.dialog.create.title"), onSuccess, "room.dialog.create", parentView, service);
        setOkButtonText(I18n.t("room.dialog.create.button"));

        buildForm();
        typeCombo.setValue(IEnumRoomType.Types.CLASSROOM);
        capacityField.setValue(30);
        statusCombo.setValue(IEnumRoomStatus.Types.AVAILABLE);
    }

    @Override
    RoomDto target() {
        return new RoomDto();
    }

    @Override
    boolean persist(RoomDto dto) {
        // IMappedCrudApi.create(RoomDto) -> ResponseEntity<RoomDto>
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("room.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
