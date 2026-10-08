package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.MessageView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteMessageDialog extends PilotPinActionDialog {

    private final MessageView parentView;
    private final MessageServiceApi service;
    private final MessageMinDto message;

    public DeleteMessageDialog(MessageView parentView,
                               MessageServiceApi service,
                               MessageMinDto message,
                               Runnable onSuccess) {
        super(
                I18n.t("message.dialog.delete.title"),
                I18n.t("message.dialog.delete.confirmation", message.getTitle()),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.message = message;
        setOkButtonText(I18n.t("message.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("message.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.delete(message.getId());
            append(I18n.t("message.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Error deleting message {}", message.getId(), e);
            append(I18n.t("message.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}