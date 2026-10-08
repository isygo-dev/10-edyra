package eu.isygoit.ui.edyra.pilot.views.analysis.reports.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.dto.data.ReportMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.analysis.reports.ReportView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteReportDialog extends PilotPinActionDialog {

    private final ReportView parentView;
    private final ReportServiceApi service;
    private final ReportMinDto report;

    public DeleteReportDialog(ReportView parentView, ReportServiceApi service,
                              ReportMinDto report, Runnable onSuccess) {
        super(
                I18n.t("report.dialog.delete.title"),
                buildMessage(report),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.report = report;

        setOkButtonText(I18n.t("report.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    private static String buildMessage(ReportMinDto dto) {
        return I18n.t("report.dialog.delete.confirmation", dto.getName());
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("report.dialog.delete.invalid.code"));
            return false;
        }

        try {
            service.delete(report.getId());
            append(I18n.t("report.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du rapport {}", report.getId(), e);
            append(I18n.t("report.dialog.delete.error", e.getMessage()));
            return false;
        }
    }
}