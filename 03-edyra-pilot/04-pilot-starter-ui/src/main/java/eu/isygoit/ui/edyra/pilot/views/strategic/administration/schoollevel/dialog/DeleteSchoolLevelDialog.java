package eu.isygoit.ui.edyra.pilot.views.strategic.administration.schoollevel.dialog;

import eu.isygoit.api.SchoolLevelFacadeServiceApi;
import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategic.administration.panels.SchoolLevelsPanel;

public class DeleteSchoolLevelDialog extends DeleteActionDialog {

    public DeleteSchoolLevelDialog(SchoolLevelsPanel parentView, SchoolLevelFacadeServiceApi service, SchoolLevelMinDto level, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("school.level.dialog.delete.title"),
                        I18n.t("school.level.dialog.delete.confirmation", level.getName()),
                        I18n.t("school.level.dialog.delete.button"),
                        I18n.t("school.level.dialog.delete.invalid.code"),
                        I18n.t("school.level.dialog.delete.success"),
                        detail -> I18n.t("school.level.dialog.delete.error", detail)),
                () -> service.delete(level.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
