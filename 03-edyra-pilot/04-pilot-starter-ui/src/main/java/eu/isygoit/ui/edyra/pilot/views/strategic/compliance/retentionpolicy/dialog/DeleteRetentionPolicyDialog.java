package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.retentionpolicy.dialog;

import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;

public class DeleteRetentionPolicyDialog extends DeleteActionDialog {

    public DeleteRetentionPolicyDialog(RetentionPolicyServiceApi service, RetentionPolicyDto dto, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("retention.dialog.delete.title"),
                        I18n.t("retention.dialog.delete.confirmation", dto.getName()),
                        I18n.t("retention.dialog.delete.button"),
                        I18n.t("retention.dialog.delete.invalid.code"),
                        I18n.t("retention.dialog.delete.success"),
                        detail -> I18n.t("retention.dialog.delete.error", detail)),
                () -> service.delete(dto.getId()),
                onSuccess,
                null,
                null);
    }
}
