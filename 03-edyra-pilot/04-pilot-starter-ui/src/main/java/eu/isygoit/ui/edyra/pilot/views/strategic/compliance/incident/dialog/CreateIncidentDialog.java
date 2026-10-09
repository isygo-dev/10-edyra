package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.incident.dialog;

import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.i18n.I18n;

import java.time.LocalDateTime;

/**
 * Create dialog for {@link IncidentDto} (a new security incident). The form
 * itself lives in {@link AbstractIncidentFormDialog}; this class only creates
 * the incident.
 */
public class CreateIncidentDialog extends AbstractIncidentFormDialog {

    public CreateIncidentDialog(IncidentServiceApi service, Runnable onSuccess) {
        super(I18n.t("incident.dialog.create.title"), onSuccess, "incident.dialog.create", service);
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
    void persist(IncidentDto dto) {
        service.create(dto);
    }
}
