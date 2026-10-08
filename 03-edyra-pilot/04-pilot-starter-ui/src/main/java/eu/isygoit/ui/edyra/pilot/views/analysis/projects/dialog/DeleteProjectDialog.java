package eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.dto.data.ProjectMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.ProjectView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteProjectDialog extends PilotPinActionDialog {

    private final ProjectView parentView;
    private final ProjectServiceApi service;
    private final ProjectMinDto project;

    public DeleteProjectDialog(ProjectView parentView,
                               ProjectServiceApi service,
                               ProjectMinDto project,
                               Runnable onSuccess) {
        super(
                I18n.t("project.dialog.delete.title"),
                I18n.t("project.dialog.delete.confirmation", project.getName()),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.project = project;
        setOkButtonText(I18n.t("project.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("project.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            var response = service.delete(project.getId());
            if (!response.getStatusCode().is2xxSuccessful()) {
                append(I18n.t("project.dialog.delete.error",
                        "HTTP " + response.getStatusCode().value()));
                return false;
            }
            append(I18n.t("project.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Error deleting project {}", project.getId(), e);
            append(I18n.t("project.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}