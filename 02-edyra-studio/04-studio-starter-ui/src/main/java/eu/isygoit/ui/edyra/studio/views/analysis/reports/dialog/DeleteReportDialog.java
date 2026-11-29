package eu.isygoit.ui.edyra.studio.views.analysis.reports.dialog;

import eu.isygoit.api.ReportServiceApi;
import eu.isygoit.dto.data.ReportMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.reports.ReportView;

public class DeleteReportDialog extends DeleteActionDialog {

    public DeleteReportDialog(ReportView parentView, ReportServiceApi service, ReportMinDto report, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("report.dialog.delete.title"),
                        I18n.t("report.dialog.delete.confirmation", report.getName()),
                        I18n.t("report.dialog.delete.button"),
                        I18n.t("report.dialog.delete.invalid.code"),
                        I18n.t("report.dialog.delete.success"),
                        detail -> I18n.t("report.dialog.delete.error", detail)),
                () -> service.delete(report.getId()),
                onSuccess,
                null,
                null);
    }
}
