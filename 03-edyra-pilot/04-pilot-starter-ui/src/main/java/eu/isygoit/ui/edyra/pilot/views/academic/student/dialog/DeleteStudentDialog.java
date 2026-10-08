package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.student.StudentView;
import eu.isygoit.ui.edyra.pilot.views.common.PilotPinActionDialog;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteStudentDialog extends PilotPinActionDialog {

    private final StudentView parentView;
    private final StudentFacadeServiceApi service;
    private final StudentMinDto student;

    public DeleteStudentDialog(StudentView parentView,
                               StudentFacadeServiceApi service,
                               StudentMinDto student,
                               Runnable onSuccess) {
        super(
                I18n.t("student.dialog.delete.title"),
                I18n.t("student.dialog.delete.confirmation",
                        student.getFirstName() + " " + student.getLastName()),
                onSuccess,
                true
        );
        this.parentView = parentView;
        this.service = service;
        this.student = student;

        setOkButtonText(I18n.t("student.dialog.delete.button"));
        addThemeVariantsOkButton(ButtonVariant.LUMO_ERROR);
        setWidth("500px");
    }

    @Override
    protected boolean onOk() {
        if (!validatePin()) {
            append(I18n.t("student.dialog.delete.invalid.code"));
            parentView.showLoading(false);
            return false;
        }

        parentView.showLoading(true);
        try {
            service.delete(student.getId());
            append(I18n.t("student.dialog.delete.success"));
            return true;
        } catch (Exception e) {
            log.error("Erreur lors de la suppression de l'étudiant {}", student.getId(), e);
            append(I18n.t("student.dialog.delete.error", e.getMessage()));
            return false;
        } finally {
            parentView.showLoading(false);
        }
    }
}