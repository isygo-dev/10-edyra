package eu.isygoit.ui.edyra.pilot.views.academic.room.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.room.RoomView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteRoomDialog extends PilotPinActionDialog {

    private final RoomView parentView;
    private final RoomServiceApi service;
    private final RoomMinDto room;

    public DeleteRoomDialog(RoomView parentView,
                            RoomServiceApi service,
                            RoomMinDto room,
                            Runnable onSuccess) {
        super(
                I18n.t("room.dialog.delete.title"),
                I18n.t("room.dialog.delete.confirmation", room.getName()),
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

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("room.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            // IMappedCrudApi.delete(Long) → ResponseEntity<?>
            var response = service.delete(room.getId());
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("room.dialog.delete.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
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