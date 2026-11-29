package eu.isygoit.ui.edyra.studio.views.analysis.projects.dialog;

import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.projects.ProjectView;

/**
 * Update dialog for {@link ProjectDto}. The form itself lives in
 * {@link AbstractProjectFormDialog}; this class only updates the project.
 */
public class UpdateProjectDialog extends AbstractProjectFormDialog {

    private final ProjectDto original;

    public UpdateProjectDialog(ProjectView parentView,
                               ProjectServiceApi service,
                               ProjectDto original,
                               Runnable onSuccess) {
        super(I18n.t("project.dialog.update.title", original.getName()), onSuccess,
                "project.dialog.update", parentView, service);
        this.original = original;
        setOkButtonText(I18n.t("project.dialog.update.button"));

        buildForm(original.getMilestones());
        fillFrom(original);
    }

    @Override
    ProjectDto target() {
        return original;
    }

    @Override
    boolean persist(ProjectDto dto) {
        // IMappedCrudApi.update(Long, ProjectDto) -> ResponseEntity<ProjectDto>
        var response = service.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("project.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
