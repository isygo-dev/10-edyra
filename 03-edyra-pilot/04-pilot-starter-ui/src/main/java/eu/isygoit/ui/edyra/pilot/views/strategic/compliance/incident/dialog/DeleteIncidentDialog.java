package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.incident.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.edyra.mock.mock.ComplianceMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteIncidentDialog extends PinBaseActionDialog {

    private final ComplianceMockService service;
    private final IncidentDto dto;

    public DeleteIncidentDialog(ComplianceMockService service, IncidentDto dto, Runnable onSuccess) {
        super(I18n.t("incident.dialog.delete.title"),
                I18n.t("incident.dialog.delete.confirmation", dto.getTitle()),
                onSuccess, true);
        this.service = service;
        this.dto = dto;

        setOkButtonText(I18n.t("incident.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("incident.dialog.delete.invalid.code"));
            return false;
        }
        try {
            service.deleteIncidentById(dto.getId());
            append(I18n.t("incident.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Error deleting incident {}", dto.getId(), e);
            append(I18n.t("incident.dialog.delete.error", e.getMessage()));
            return false;
        }
    }
}