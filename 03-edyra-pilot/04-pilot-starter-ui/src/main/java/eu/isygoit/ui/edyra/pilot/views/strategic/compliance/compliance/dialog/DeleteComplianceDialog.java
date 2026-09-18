package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.compliance.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.edyra.mock.mock.ComplianceMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteComplianceDialog extends PinBaseActionDialog {

    private final ComplianceMockService service;
    private final ComplianceDto dto;

    public DeleteComplianceDialog(ComplianceMockService service, ComplianceDto dto, Runnable onSuccess) {
        super(I18n.t("compliance.dialog.delete.title"),
                I18n.t("compliance.dialog.delete.confirmation", dto.getName()),
                onSuccess, true);
        this.service = service;
        this.dto = dto;

        setOkButtonText(I18n.t("compliance.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("compliance.dialog.delete.invalid.code"));
            return false;
        }
        try {
            service.deleteComplianceById(dto.getId());
            append(I18n.t("compliance.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Error deleting compliance {}", dto.getId(), e);
            append(I18n.t("compliance.dialog.delete.error", e.getMessage()));
            return false;
        }
    }
}