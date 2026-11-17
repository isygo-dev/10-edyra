package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import eu.isygoit.api.MessageFacadeServiceApi;
import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.enums.IEnumMessagePriority;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.MessageView;

import java.time.LocalDateTime;

/**
 * Create dialog for {@link MessageDto}. The form itself lives in
 * {@link AbstractMessageFormDialog}; this class only creates the message
 * and returns its id so the parent can upload the staged attachments.
 */
public class CreateMessageDialog extends AbstractMessageFormDialog {

    public CreateMessageDialog(MessageView parentView,
                               MessageFacadeServiceApi service,
                               RecipientGroupServiceApi recipientGroupService,
                               StaffFacadeServiceApi staffService,
                               Runnable onSuccess) {
        super(I18n.t("message.dialog.create.title"), onSuccess, "message.dialog.create",
                parentView, service, recipientGroupService, staffService);
        setOkButtonText(I18n.t("message.dialog.create.button"));

        buildForm();
        sendDatePicker.setValue(LocalDateTime.now());
        expiryDatePicker.setValue(LocalDateTime.now().plusDays(7));
        priorityCombo.setValue(IEnumMessagePriority.Types.MEDIUM);
        typeCombo.setValue(IEnumMessageType.Types.INFO);
        statusCombo.setValue(IEnumMessageStatus.Types.DRAFT);
    }

    @Override
    MessageDto target() {
        return new MessageDto();
    }

    @Override
    Long persist(MessageDto dto) {
        var response = service.create(dto);
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            String reason = response == null
                    ? "no response"
                    : "HTTP " + response.getStatusCode().value();
            append(I18n.t("message.dialog.create.error", reason));
            return null;
        }
        if (response.getBody() == null || response.getBody().getId() == null) {
            append(I18n.t("message.dialog.create.error", "no id returned"));
            return null;
        }
        return response.getBody().getId();
    }
}