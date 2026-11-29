package eu.isygoit.ui.edyra.studio.views.analysis.reports.dialog;

import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.dto.data.ReportDto;
import eu.isygoit.enums.IEnumReportType;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.reports.ReportView;

/**
 * Create dialog for {@link ReportDto}. The form itself lives in
 * {@link AbstractReportFormDialog}; this class only creates the report.
 */
public class CreateReportDialog extends AbstractReportFormDialog {

    public CreateReportDialog(ReportView parentView, ReportServiceApi service, Runnable onSuccess) {
        super(I18n.t("report.dialog.create.title"), onSuccess, "report.dialog.create", parentView, service);
        setOkButtonText(I18n.t("report.dialog.create.button"));

        buildForm();
        typeCombo.setValue(IEnumReportType.Types.ACADEMIC);
        scheduleCombo.setValue("NONE");
        formatCombo.setValue("PDF");
        activeCheckbox.setValue(true);
    }

    @Override
    ReportDto target() {
        return new ReportDto();
    }

    @Override
    boolean persist(ReportDto dto) {
        // IMappedCrudApi.create(ReportDto) -> ResponseEntity<ReportDto>
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("report.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
