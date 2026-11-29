package eu.isygoit.ui.edyra.studio.views.strategy.compliance.incident.dialog;

import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.i18n.I18n;

/**
 * Update dialog for {@link IncidentDto}. The form itself lives in
 * {@link AbstractIncidentFormDialog}; this class only updates the incident.
 */
public class UpdateIncidentDialog extends AbstractIncidentFormDialog {

    private final IncidentDto original;

    public UpdateIncidentDialog(IncidentServiceApi service,
                                AnnexServiceApi annexService,
                                IncidentDto original,
                                Runnable onSuccess) {
        super(I18n.t("incident.dialog.update.title", original.getCode() + " - " + original.getTitle()),
                onSuccess, "incident.dialog.update", service, annexService);
        this.original = original;
        setOkButtonText(I18n.t("incident.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    IncidentDto target() {
        return original;
    }

    @Override
    boolean persist(IncidentDto dto) {
        // Bug fix: this dialog used to call service.create(...) instead of update.
        var response = service.update(dto.getId(), dto);
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("incident.dialog.update.error",
                    response == null ? "No response from incident service"
                            : "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
