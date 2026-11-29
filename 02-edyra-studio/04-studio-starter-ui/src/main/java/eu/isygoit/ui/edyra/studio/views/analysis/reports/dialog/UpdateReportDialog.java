package eu.isygoit.ui.edyra.studio.views.analysis.reports.dialog;

import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.reports.ReportView;

/**
 * Update dialog for {@link ReportDto}. The form itself lives in
 * {@link AbstractReportFormDialog}; this class only updates the report.
 */
public class UpdateReportDialog extends AbstractReportFormDialog {

    private final ReportDto original;

    public UpdateReportDialog(ReportView parentView, ReportServiceApi service,
                              ReportDto original, Runnable onSuccess) {
        super(I18n.t("report.dialog.update.title", original.getName()), onSuccess,
                "report.dialog.update", parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("report.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    ReportDto target() {
        return original;
    }

    @Override
    boolean persist(ReportDto dto) {
        // Bug fix: this dialog used to call service.create(original).
        // IMappedCrudApi.update(Long, ReportDto) -> ResponseEntity<ReportDto>
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("report.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
