package eu.isygoit.ui.edyra.studio.views.strategy.compliance.retentionpolicy.dialog;

import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.i18n.I18n;

import java.time.LocalDate;

/**
 * Create dialog for {@link RetentionPolicyDto}. The form itself lives in
 * {@link AbstractRetentionPolicyFormDialog}; this class only creates the policy.
 */
public class CreateRetentionPolicyDialog extends AbstractRetentionPolicyFormDialog {

    public CreateRetentionPolicyDialog(RetentionPolicyServiceApi service, Runnable onSuccess) {
        super(I18n.t("retention.dialog.create.title"), onSuccess, "retention.dialog.create", service);
        setOkButtonText(I18n.t("retention.dialog.create.button"));

        buildForm();
        retentionYearsField.setValue(5.0);
        autoPurgeCheckbox.setValue(true);
        effectiveDatePicker.setValue(LocalDate.now());
        activeCheckbox.setValue(true);
    }

    @Override
    RetentionPolicyDto target() {
        return new RetentionPolicyDto();
    }

    @Override
    void persist(RetentionPolicyDto dto) {
        service.create(dto);
    }
}
