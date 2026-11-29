package eu.isygoit.ui.edyra.studio.views.strategy.compliance.incident.dialog;

import eu.isygoit.api.AnnexServiceApi;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.enums.IncidentOwnerType;
import eu.isygoit.i18n.I18n;

import java.time.LocalDateTime;

/**
 * Create dialog for {@link IncidentDto} (a new security incident). The form
 * itself lives in {@link AbstractIncidentFormDialog}; this class only creates
 * the incident.
 */
public class CreateIncidentDialog extends AbstractIncidentFormDialog {

    private final IncidentOwnerType.Types ownerType;
    private final Long ownerId;

    public CreateIncidentDialog(IncidentServiceApi service,
                                AnnexServiceApi annexService,
                                Runnable onSuccess) {
        this(service, annexService, onSuccess, null, null);
    }

    public CreateIncidentDialog(IncidentServiceApi service,
                                AnnexServiceApi annexService,
                                Runnable onSuccess,
                                IncidentOwnerType.Types ownerType,
                                Long ownerId) {
        super(I18n.t("incident.dialog.create.title"), onSuccess, "incident.dialog.create",
                service, annexService);
        if ((ownerType == null) != (ownerId == null)) {
            throw new IllegalArgumentException("Incident owner type and ID must be provided together");
        }
        this.ownerType = ownerType;
        this.ownerId = ownerId;
        setOkButtonText(I18n.t("incident.dialog.create.button"));

        buildForm();
        severityCombo.setValue(IEnumIncidentSeverity.Types.MEDIUM);
        statusCombo.setValue(IEnumIncidentStatus.Types.REPORTED);
        reportedDatePicker.setValue(LocalDateTime.now());
    }

    @Override
    IncidentDto target() {
        return new IncidentDto();
    }

    @Override
    boolean persist(IncidentDto dto) {
        var response = ownerType == null
                ? service.create(dto)
                : service.createRelated(ownerType, ownerId, dto);
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("incident.dialog.create.error",
                    response == null ? "No response from incident service"
                            : "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
