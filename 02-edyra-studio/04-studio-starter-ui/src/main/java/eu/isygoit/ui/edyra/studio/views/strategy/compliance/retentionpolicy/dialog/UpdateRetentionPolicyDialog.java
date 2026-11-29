package eu.isygoit.ui.edyra.studio.views.strategy.compliance.retentionpolicy.dialog;

import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.i18n.I18n;

/**
 * Update dialog for {@link RetentionPolicyDto}. The form itself lives in
 * {@link AbstractRetentionPolicyFormDialog}; this class only updates the policy.
 */
public class UpdateRetentionPolicyDialog extends AbstractRetentionPolicyFormDialog {

    private final RetentionPolicyDto original;

    public UpdateRetentionPolicyDialog(RetentionPolicyServiceApi service,
                                       RetentionPolicyDto original,
                                       Runnable onSuccess) {
        super(I18n.t("retention.dialog.update.title", original.getCode() + " - " + original.getName()),
                onSuccess, "retention.dialog.update", service);
        this.original = original;
        setOkButtonText(I18n.t("retention.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    RetentionPolicyDto target() {
        return original;
    }

    @Override
    void persist(RetentionPolicyDto dto) {
        // Bug fix: this dialog used to call service.create(...) instead of update.
        service.update(dto.getId(), dto);
    }
}
