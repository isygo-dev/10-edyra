package eu.isygoit.ui.edyra.pilot.views.analysis.kpi.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.edyra.mock.mock.KpiMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.kpi.KpiView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteKpiDialog extends PinBaseActionDialog {

    private final KpiView parentView;
    private final KpiMockService service;
    private final KpiDto kpi;

    public DeleteKpiDialog(KpiView parentView, KpiMockService service, KpiDto kpi, Runnable onSuccess) {
        super(
                I18n.t("kpi.dialog.delete.title"),
                buildMessage(kpi),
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

    private static String buildMessage(KpiDto dto) {
        return I18n.t("kpi.dialog.delete.confirmation", dto.getName());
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
            service.deleteById(kpi.getId());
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