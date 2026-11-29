package eu.isygoit.ui.edyra.studio.views.academic.room.dialog;

import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.room.RoomView;

import java.util.function.Consumer;

/**
 * Update dialog for {@link RoomDto}. The form itself lives in
 * {@link AbstractRoomFormDialog}; this class only updates the room.
 */
public class UpdateRoomDialog extends AbstractRoomFormDialog {

    private final RoomDto original;

    public UpdateRoomDialog(RoomView parentView,
                            RoomServiceApi service,
                            RoomDto original,
                            Runnable onSuccess) {
        this(parentView::showLoading, service, original, onSuccess);
    }

    public UpdateRoomDialog(RoomServiceApi service, RoomDto original, Runnable onSuccess) {
        this(ignored -> {
        }, service, original, onSuccess);
    }

    private UpdateRoomDialog(Consumer<Boolean> loadingHandler,
                             RoomServiceApi service,
                             RoomDto original,
                             Runnable onSuccess) {
        super(I18n.t("room.dialog.update.title", original.getName()), onSuccess,
                "room.dialog.update", loadingHandler, service);
        this.original = original;
        setOkButtonText(I18n.t("room.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    RoomDto target() {
        return original;
    }

    @Override
    boolean persist(RoomDto dto) {
        // IMappedCrudApi.update(Long, RoomDto) -> ResponseEntity<RoomDto>
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("room.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
