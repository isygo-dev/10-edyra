package eu.isygoit.ui.edyra.pilot.views.strategic.compliance.compliance.dialog;

import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.i18n.I18n;

/**
 * Update dialog for {@link ComplianceDto}. The form itself lives in
 * {@link AbstractComplianceFormDialog}; this class only updates the item.
 */
public class UpdateComplianceDialog extends AbstractComplianceFormDialog {

    private final ComplianceDto original;

    public UpdateComplianceDialog(ComplianceServiceApi service, ComplianceDto original, Runnable onSuccess) {
        super(I18n.t("compliance.dialog.update.title", original.getCode() + " - " + original.getName()),
                onSuccess, "compliance.dialog.update", service);
        this.original = original;
        setOkButtonText(I18n.t("compliance.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    ComplianceDto target() {
        return original;
    }

    @Override
    void persist(ComplianceDto dto) {
        // Bug fix: this dialog used to call service.create(...) instead of update.
        service.update(dto.getId(), dto);
    }
}
