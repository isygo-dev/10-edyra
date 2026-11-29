package eu.isygoit.ui.edyra.studio.views.strategy.administration.schoolyear.dialog;

import eu.isygoit.api.SchoolYearFacadeServiceApi;
import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.strategy.administration.panels.SchoolYearsPanel;

public class DeleteSchoolYearDialog extends DeleteActionDialog {

    public DeleteSchoolYearDialog(SchoolYearsPanel parentView, SchoolYearFacadeServiceApi service, SchoolYearMinDto year, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("school.year.dialog.delete.title"),
                        I18n.t("school.year.dialog.delete.confirmation", year.getName()),
                        I18n.t("school.year.dialog.delete.button"),
                        I18n.t("school.year.dialog.delete.invalid.code"),
                        I18n.t("school.year.dialog.delete.success"),
                        detail -> I18n.t("school.year.dialog.delete.error", detail)),
                () -> service.delete(year.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
