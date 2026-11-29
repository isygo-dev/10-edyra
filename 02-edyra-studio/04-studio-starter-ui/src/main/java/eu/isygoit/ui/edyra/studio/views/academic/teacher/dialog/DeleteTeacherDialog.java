package eu.isygoit.ui.edyra.studio.views.academic.teacher.dialog;

import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.academic.teacher.TeacherView;

/**
 * Dialog for deleting a teacher with PIN confirmation.
 * <p>
 * Only the teacher entity is deleted — the backing staff record is kept.
 *
 * <p>Following the DTO refactoring, {@link TeacherMinDto} no longer carries
 * {@code firstName} / {@code lastName}. The display name used in the
 * confirmation message is resolved from the linked {@link StaffDto}
 * ({@link TeacherMinDto#getStaffRef()}); the teacher {@code code} is used as
 * a fallback when the staff reference is not populated.
 */
public class DeleteTeacherDialog extends DeleteActionDialog {

    public DeleteTeacherDialog(TeacherView parentView, TeacherServiceApi service, TeacherMinDto teacher, Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("teacher.dialog.delete.title"),
                        I18n.t("teacher.dialog.delete.confirmation", displayName(teacher)),
                        I18n.t("teacher.dialog.delete.button"),
                        I18n.t("teacher.dialog.delete.invalid.code"),
                        I18n.t("teacher.dialog.delete.success"),
                        detail -> I18n.t("teacher.dialog.delete.error", detail)),
                () -> service.delete(teacher.getId()),
                onSuccess,
                parentView::showLoading,
                null);
    }

    /**
     * Display name for the confirmation message. Reads the linked staff's
     * first/last name; falls back to the teacher code when the staff
     * reference is missing or carries no name.
     */
    private static String displayName(TeacherMinDto teacher) {
        if (teacher == null) return "";
        StaffDto ref = teacher.getStaffRef();
        if (ref != null) {
            String first = ref.getFirstName() != null ? ref.getFirstName() : "";
            String last = ref.getLastName() != null ? ref.getLastName() : "";
            String name = (first + " " + last).trim();
            if (!name.isEmpty()) return name;
        }
        return teacher.getCode() != null ? teacher.getCode() : "";
    }
}