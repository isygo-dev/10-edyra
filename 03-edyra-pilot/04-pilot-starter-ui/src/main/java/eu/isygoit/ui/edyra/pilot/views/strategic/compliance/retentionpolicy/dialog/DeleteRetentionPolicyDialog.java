package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.retentionpolicy.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteRetentionPolicyDialog extends PilotPinActionDialog {

    private final RetentionPolicyServiceApi service;
    private final RetentionPolicyDto dto;

    public DeleteRetentionPolicyDialog(RetentionPolicyServiceApi service,
                                       RetentionPolicyDto dto,
                                       Runnable onSuccess) {
        super(I18n.t("retention.dialog.delete.title"),
                I18n.t("retention.dialog.delete.confirmation", dto.getName()),
                onSuccess, true);
        this.service = service;
        this.dto = dto;

        setOkButtonText(I18n.t("retention.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("retention.dialog.delete.invalid.code"));
            return false;
        }
        try {
            service.delete(dto.getId());
            append(I18n.t("retention.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Error deleting retention policy {}", dto.getId(), e);
            append(I18n.t("retention.dialog.delete.error", e.getMessage()));
            return false;
        }
    }
}