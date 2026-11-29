package eu.isygoit.ui.edyra.studio.views.analysis.projects.dialog;

import eu.isygoit.api.ProjectServiceApi;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.analysis.projects.ProjectView;

import java.time.LocalDate;
import java.util.List;

/**
 * Create dialog for {@link ProjectDto}. The form itself lives in
 * {@link AbstractProjectFormDialog}; this class only creates the project.
 */
public class CreateProjectDialog extends AbstractProjectFormDialog {

    public CreateProjectDialog(ProjectView parentView,
                               ProjectServiceApi service,
                               Runnable onSuccess) {
        super(I18n.t("project.dialog.create.title"), onSuccess, "project.dialog.create", parentView, service);
        setOkButtonText(I18n.t("project.dialog.create.button"));

        buildForm(List.of());
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now().plusMonths(6));
        budgetField.setValue(10000.0);
        statusCombo.setValue(IEnumProjectStatus.Types.PLANNED);
    }

    @Override
    ProjectDto target() {
        return new ProjectDto();
    }

    @Override
    boolean persist(ProjectDto dto) {
        // IMappedCrudApi.create(ProjectDto) -> ResponseEntity<ProjectDto>
        var response = service.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("project.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
