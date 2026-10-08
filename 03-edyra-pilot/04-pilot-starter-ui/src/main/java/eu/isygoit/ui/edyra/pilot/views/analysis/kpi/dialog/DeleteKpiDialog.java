package eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.dto.data.KpiMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.KpiView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteKpiDialog extends PilotPinActionDialog {

    private final KpiView parentView;
    private final KpiServiceApi service;
    private final KpiMinDto kpi;

    public DeleteKpiDialog(KpiView parentView, KpiServiceApi service,
                           KpiMinDto kpi, Runnable onSuccess) {
        super(
                I18n.t("kpi.dialog.delete.title"),
                I18n.t("kpi.dialog.delete.confirmation", kpi.getName()),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.kpi = kpi;
        setOkButtonText(I18n.t("kpi.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("kpi.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            // IMappedCrudApi.delete(Long) → ResponseEntity<?>
            var response = service.delete(kpi.getId());
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("kpi.dialog.delete.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("kpi.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Error deleting KPI {}", kpi.getId(), e);
            append(I18n.t("kpi.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}