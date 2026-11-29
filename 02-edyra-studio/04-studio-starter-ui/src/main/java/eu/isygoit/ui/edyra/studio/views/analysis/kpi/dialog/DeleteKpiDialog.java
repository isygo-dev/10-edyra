package eu.isygoit.ui.edyra.studio.views.analysis.kpi.dialog;

import eu.isygoit.api.KpiServiceApi;
import eu.isygoit.dto.data.KpiMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.kpi.KpiView;

public class DeleteKpiDialog extends DeleteActionDialog {

    public DeleteKpiDialog(KpiView parentView, KpiServiceApi service, KpiMinDto kpi, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("kpi.dialog.delete.title"),
                        I18n.t("kpi.dialog.delete.confirmation", kpi.getName()),
                        I18n.t("kpi.dialog.delete.button"),
                        I18n.t("kpi.dialog.delete.invalid.code"),
                        I18n.t("kpi.dialog.delete.success"),
                        detail -> I18n.t("kpi.dialog.delete.error", detail)),
                () -> service.delete(kpi.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
