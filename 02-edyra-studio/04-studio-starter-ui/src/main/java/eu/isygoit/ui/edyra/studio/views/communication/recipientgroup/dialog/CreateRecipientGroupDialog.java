package eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.dialog;

import eu.isygoit.api.RecipientGroupServiceApi;
import eu.isygoit.api.SchoolClassServiceApi;
import eu.isygoit.api.SchoolLevelServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.enums.IEnumAudienceScope;
import eu.isygoit.enums.IEnumRecipientKind;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.communication.recipientgroup.RecipientGroupView;
import org.springframework.http.ResponseEntity;

public class CreateRecipientGroupDialog extends AbstractRecipientGroupFormDialog {

    public CreateRecipientGroupDialog(RecipientGroupView parentView,
                                      RecipientGroupServiceApi service,
                                      SchoolLevelServiceApi levelService,
                                      SchoolClassServiceApi classService,
                                      SchoolYearServiceApi schoolYearService,
                                      Runnable onSuccess) {
        super(I18n.t("recipient.group.dialog.create.title"), onSuccess,
                "recipient.group.dialog.create",
                parentView, service, levelService, classService, schoolYearService);
        setOkButtonText(I18n.t("recipient.group.dialog.create.button"));

        buildForm();
        kindCombo.setValue(IEnumRecipientKind.Types.ALL);
        scopeCombo.setValue(IEnumAudienceScope.Types.ALL);
    }

    @Override
    RecipientGroupDto target() {
        return new RecipientGroupDto();
    }

    @Override
    Long persist(RecipientGroupDto dto) {
        ResponseEntity<RecipientGroupDto> response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()
                || response.getBody() == null
                || response.getBody().getId() == null) {
            append(I18n.t("recipient.group.dialog.create.error", "HTTP " + response.getStatusCode()));
            return null;
        }
        return response.getBody().getId();
    }
}