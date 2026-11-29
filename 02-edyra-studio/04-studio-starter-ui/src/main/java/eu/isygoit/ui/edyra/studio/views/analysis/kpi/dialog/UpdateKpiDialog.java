package eu.isygoit.ui.edyra.studio.views.analysis.kpi.dialog;

import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.kpi.KpiView;

/**
 * Update dialog for {@link KpiDto}. The form itself lives in
 * {@link AbstractKpiFormDialog}; this class only updates the KPI.
 */
public class UpdateKpiDialog extends AbstractKpiFormDialog {

    private final KpiDto original;

    public UpdateKpiDialog(KpiView parentView, KpiServiceApi service,
                           KpiDto original, Runnable onSuccess) {
        super(I18n.t("kpi.dialog.update.title", original.getName()), onSuccess,
                "kpi.dialog.update", parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("kpi.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    KpiDto target() {
        return original;
    }

    @Override
    boolean persist(KpiDto dto) {
        // IMappedCrudApi.update(Long, KpiDto) -> ResponseEntity<KpiDto>
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("kpi.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
