package eu.isygoit.ui.edyra.studio.views.academic.student.dialog;

import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.academic.student.StudentView;

public class DeleteStudentDialog extends DeleteActionDialog {

    public DeleteStudentDialog(StudentView parentView, StudentFacadeServiceApi service, StudentMinDto student, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("student.dialog.delete.title"),
                        I18n.t("student.dialog.delete.confirmation", student.getFirstName() + " " + student.getLastName()),
                        I18n.t("student.dialog.delete.button"),
                        I18n.t("student.dialog.delete.invalid.code"),
                        I18n.t("student.dialog.delete.success"),
                        detail -> I18n.t("student.dialog.delete.error", detail)),
                () -> service.delete(student.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
