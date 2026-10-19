package eu.isygoit.ui.edyra.pilot.views.strategy.administration.department.dialog;

import eu.isygoit.api.DepartmentFacadeServiceApi;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.DepartmentsPanel;
import eu.isygoit.ui.edyra.pilot.views.strategy.administration.panels.DepartmentsPanel;

public class DeleteDepartmentDialog extends DeleteActionDialog {

    public DeleteDepartmentDialog(DepartmentsPanel parentView,
                                  DepartmentFacadeServiceApi service,
                                  DepartmentMinDto department,
                                  Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("department.dialog.delete.title"),
                        I18n.t("department.dialog.delete.confirmation", department.getName()),
                        I18n.t("department.dialog.delete.button"),
                        I18n.t("department.dialog.delete.invalid.code"),
                        I18n.t("department.dialog.delete.success"),
                        detail -> I18n.t("department.dialog.delete.error", detail)),
                () -> service.delete(department.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}