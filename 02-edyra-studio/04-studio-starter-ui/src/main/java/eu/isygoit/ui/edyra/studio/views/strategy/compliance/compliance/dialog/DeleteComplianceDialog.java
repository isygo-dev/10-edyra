package eu.isygoit.ui.edyra.studio.views.strategy.compliance.compliance.dialog;

import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;

public class DeleteComplianceDialog extends DeleteActionDialog {

    public DeleteComplianceDialog(ComplianceServiceApi service, ComplianceDto dto, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("compliance.dialog.delete.title"),
                        I18n.t("compliance.dialog.delete.confirmation", dto.getName()),
                        I18n.t("compliance.dialog.delete.button"),
                        I18n.t("compliance.dialog.delete.invalid.code"),
                        I18n.t("compliance.dialog.delete.success"),
                        detail -> I18n.t("compliance.dialog.delete.error", detail)),
                () -> service.delete(dto.getId()),
                onSuccess,
                null,
                null);
    }
}
