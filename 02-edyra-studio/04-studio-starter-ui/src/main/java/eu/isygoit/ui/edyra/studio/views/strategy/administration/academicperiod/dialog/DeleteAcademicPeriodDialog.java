package eu.isygoit.ui.edyra.studio.views.strategy.administration.academicperiod.dialog;

import eu.isygoit.api.AcademicPeriodFacadeServiceApi;
import eu.isygoit.dto.data.AcademicPeriodMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.AcademicPeriodsPanel;

public class DeleteAcademicPeriodDialog extends DeleteActionDialog {

    public DeleteAcademicPeriodDialog(AcademicPeriodsPanel parentView, AcademicPeriodFacadeServiceApi service, AcademicPeriodMinDto period, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("period.dialog.delete.title"),
                        I18n.t("period.dialog.delete.confirmation", period.getName()),
                        I18n.t("period.dialog.delete.button"),
                        I18n.t("period.dialog.delete.invalid.code"),
                        I18n.t("period.dialog.delete.success"),
                        detail -> I18n.t("period.dialog.delete.error", detail)),
                () -> service.delete(period.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
