package eu.isygoit.ui.edyra.studio.views.analysis.kpi.dialog;

import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.enums.IEnumKpiFrequency;
import eu.isygoit.enums.IEnumKpiWidgetType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.kpi.KpiView;

/**
 * Create dialog for {@link KpiDto}. The form itself lives in
 * {@link AbstractKpiFormDialog}; this class only creates the KPI.
 */
public class CreateKpiDialog extends AbstractKpiFormDialog {

    public CreateKpiDialog(KpiView parentView, KpiServiceApi service, Runnable onSuccess) {
        super(I18n.t("kpi.dialog.create.title"), onSuccess, "kpi.dialog.create", parentView, service);
        setOkButtonText(I18n.t("kpi.dialog.create.button"));

        buildForm();
        currentValueField.setValue(50.0);
        targetValueField.setValue(80.0);
        alertThresholdField.setValue(60.0);
        frequencyCombo.setValue(IEnumKpiFrequency.Types.MONTHLY);
        widgetCombo.setValue(IEnumKpiWidgetType.Types.GAUGE);
        activeCheckbox.setValue(true);
    }

    @Override
    KpiDto target() {
        return new KpiDto();
    }

    @Override
    boolean persist(KpiDto dto) {
        // IMappedCrudApi.create(KpiDto) -> ResponseEntity<KpiDto>
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("kpi.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
