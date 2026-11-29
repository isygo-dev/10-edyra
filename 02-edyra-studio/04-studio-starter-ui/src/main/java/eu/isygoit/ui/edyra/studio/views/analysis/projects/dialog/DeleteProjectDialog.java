package eu.isygoit.ui.edyra.studio.views.analysis.projects.dialog;

import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.dto.data.ProjectMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.analysis.projects.ProjectView;

public class DeleteProjectDialog extends DeleteActionDialog {

    public DeleteProjectDialog(ProjectView parentView, ProjectServiceApi service, ProjectMinDto project, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("project.dialog.delete.title"),
                        I18n.t("project.dialog.delete.confirmation", project.getName()),
                        I18n.t("project.dialog.delete.button"),
                        I18n.t("project.dialog.delete.invalid.code"),
                        I18n.t("project.dialog.delete.success"),
                        detail -> I18n.t("project.dialog.delete.error", detail)),
                () -> service.delete(project.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
