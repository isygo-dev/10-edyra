package eu.isygoit.ui.edyra.studio.views.strategy.compliance.compliance.dialog;

import eu.isygoit.api.ComplianceServiceApi;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.enums.IEnumComplianceStatus;
import eu.isygoit.i18n.I18n;

/**
 * Create dialog for {@link ComplianceDto}. The form itself lives in
 * {@link AbstractComplianceFormDialog}; this class only creates the item.
 */
public class CreateComplianceDialog extends AbstractComplianceFormDialog {

    public CreateComplianceDialog(ComplianceServiceApi service, Runnable onSuccess) {
        super(I18n.t("compliance.dialog.create.title"), onSuccess, "compliance.dialog.create", service);
        setOkButtonText(I18n.t("compliance.dialog.create.button"));

        buildForm();
        statusCombo.setValue(IEnumComplianceStatus.Types.IN_PROGRESS);
    }

    @Override
    ComplianceDto target() {
        return new ComplianceDto();
    }

    @Override
    void persist(ComplianceDto dto) {
        service.create(dto);
    }
}
