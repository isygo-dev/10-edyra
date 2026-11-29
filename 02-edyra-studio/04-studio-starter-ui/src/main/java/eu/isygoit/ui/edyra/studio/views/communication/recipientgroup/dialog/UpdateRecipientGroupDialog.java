package eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.dialog;

import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.RecipientGroupView;
import org.springframework.http.ResponseEntity;

public class UpdateRecipientGroupDialog extends AbstractRecipientGroupFormDialog {

    private final RecipientGroupDto original;

    public UpdateRecipientGroupDialog(RecipientGroupView parentView,
                                      RecipientGroupServiceApi service,
                                      SchoolLevelServiceApi levelService,
                                      SchoolClassServiceApi classService,
                                      SchoolYearServiceApi schoolYearService,
                                      RecipientGroupDto original,
                                      Runnable onSuccess) {
        super(I18n.t("recipient.group.dialog.update.title",
                        original.getName() != null ? original.getName() : ""),
                onSuccess, "recipient.group.dialog.update",
                parentView, service, levelService, classService, schoolYearService);
        this.original = original;
        setOkButtonText(I18n.t("recipient.group.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    RecipientGroupDto target() {
        return original;
    }

    @Override
    Long persist(RecipientGroupDto dto) {
        ResponseEntity<RecipientGroupDto> response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("recipient.group.dialog.update.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return dto.getId();
    }
}