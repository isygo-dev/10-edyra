package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.button.ButtonVariant;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.edyra.mock.mock.StudentMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.PinBaseActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.student.StudentView;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DeleteStudentDialog extends PinBaseActionDialog {

    private final StudentView parentView;
    private final StudentMockService service;
    private final StudentDto student;

    public DeleteStudentDialog(StudentView parentView,
                               StudentMockService service,
                               StudentDto student,
                               Runnable onSuccess) {
        super(
                I18n.t("student.dialog.delete.title"),
                buildMessage(student),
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

    private static String buildMessage(StudentDto dto) {
        return I18n.t("student.dialog.delete.confirmation", dto.getFirstName() + " " + dto.getLastName());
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