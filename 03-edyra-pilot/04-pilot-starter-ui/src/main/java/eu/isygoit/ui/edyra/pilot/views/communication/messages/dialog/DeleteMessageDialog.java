package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.edyra.mock.mock.MessageMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.MessageView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteMessageDialog extends PinBaseActionDialog {

    private final MessageView parentView;
    private final MessageMockService service;
    private final MessageDto message;

    public DeleteMessageDialog(MessageView parentView, MessageMockService service, MessageDto message, Runnable onSuccess) {
        super(
                I18n.t("message.dialog.delete.title"),
                buildMessage(message),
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

    private static String buildMessage(MessageDto dto) {
        return I18n.t("message.dialog.delete.confirmation", dto.getTitle());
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
            service.deleteById(message.getId());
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