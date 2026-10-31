package eu.isygoit.ui.edyra.pilot.views.communication.messages.dialog;

import eu.isygoit.api.MessageServiceApi;
import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.StaffFacadeServiceApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.communication.messages.MessageView;

/**
 * Update dialog for {@link MessageDto}. The form itself lives in
 * {@link AbstractMessageFormDialog}; this class only updates the message.
 */
public class UpdateMessageDialog extends AbstractMessageFormDialog {

    private final MessageDto original;

    public UpdateMessageDialog(MessageView parentView,
                               MessageServiceApi service,
                               RecipientGroupServiceApi recipientGroupService,
                               StaffFacadeServiceApi staffService,
                               MessageDto original,
                               Runnable onSuccess) {
        super(I18n.t("message.dialog.update.title", original.getTitle()), onSuccess,
                "message.dialog.update", parentView, service, recipientGroupService, staffService);
        this.original = original;
        setOkButtonText(I18n.t("message.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    MessageDto target() {
        return original;
    }

    @Override
    boolean persist(MessageDto dto) {
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("message.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}