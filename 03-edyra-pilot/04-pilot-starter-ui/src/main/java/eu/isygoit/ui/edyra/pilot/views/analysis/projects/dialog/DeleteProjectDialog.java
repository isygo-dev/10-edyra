package eu.isygoit.ui.edyra.pilot.views.analysis.projects.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.edyra.mock.mock.ProjectMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.analysis.projects.ProjectView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteProjectDialog extends PinBaseActionDialog {

    private final ProjectView parentView;
    private final ProjectMockService service;
    private final ProjectDto project;

    public DeleteProjectDialog(ProjectView parentView,
                               ProjectMockService service,
                               ProjectDto project,
                               Runnable onSuccess) {
        super(
                I18n.t("project.dialog.delete.title"),
                buildMessage(project),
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

    private static String buildMessage(ProjectDto dto) {
        return I18n.t("project.dialog.delete.confirmation", dto.getName());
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
            service.deleteById(project.getId());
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