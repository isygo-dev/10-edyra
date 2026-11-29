package eu.isygoit.ui.edyra.studio.views.strategy.compliance.incident.dialog;

import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;

public class DeleteIncidentDialog extends DeleteActionDialog {

    public DeleteIncidentDialog(IncidentServiceApi service, IncidentDto dto, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("incident.dialog.delete.title"),
                        I18n.t("incident.dialog.delete.confirmation", dto.getTitle()),
                        I18n.t("incident.dialog.delete.button"),
                        I18n.t("incident.dialog.delete.invalid.code"),
                        I18n.t("incident.dialog.delete.success"),
                        detail -> I18n.t("incident.dialog.delete.error", detail)),
                () -> service.delete(dto.getId()),
                onSuccess,
                null,
                null);
    }
}
