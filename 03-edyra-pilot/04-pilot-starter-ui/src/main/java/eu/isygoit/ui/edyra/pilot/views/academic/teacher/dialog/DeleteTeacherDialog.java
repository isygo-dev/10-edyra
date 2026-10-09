package eu.isygoit.ui.edyra.pilot.views.academic.teacher.dialog;

import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.pilot.views.academic.teacher.TeacherView;

/**
 * Dialog for deleting a teacher with PIN confirmation.
 * <p>
 * Only the teacher entity is deleted - the backing staff record is kept.
 */
public class DeleteTeacherDialog extends DeleteActionDialog {

    public DeleteTeacherDialog(TeacherView parentView, TeacherServiceApi service, TeacherMinDto teacher, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("teacher.dialog.delete.title"),
                        I18n.t("teacher.dialog.delete.confirmation", teacher.getFullName()),
                        I18n.t("teacher.dialog.delete.button"),
                        I18n.t("teacher.dialog.delete.invalid.code"),
                        I18n.t("teacher.dialog.delete.success"),
                        detail -> I18n.t("teacher.dialog.delete.error", detail)),
                () -> service.delete(teacher.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }
}
