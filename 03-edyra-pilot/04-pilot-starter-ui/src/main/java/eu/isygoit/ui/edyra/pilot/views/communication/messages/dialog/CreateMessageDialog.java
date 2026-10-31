package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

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
 * {@link AbstractMessageFormDialog}; this class only creates the message.
 */
public class CreateMessageDialog extends AbstractMessageFormDialog {

    public CreateMessageDialog(MessageView parentView,
                               MessageServiceApi service,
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
    boolean persist(MessageDto dto) {
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("message.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}