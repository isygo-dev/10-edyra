package eu.isygoit.ui.edyra.studio.views.schoollife.attendance.dialog;

import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.dto.data.StudentAttendanceMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.dialog.DeleteActionDialog;
import eu.isygoit.ui.edyra.studio.views.schoollife.attendance.AttendanceView;

public final class DeleteStudentAttendanceDialog extends DeleteActionDialog {

    public DeleteStudentAttendanceDialog(AttendanceView parent,
                                         StudentAttendanceServiceApi service,
                                         StudentAttendanceMinDto dto,
                                         Runnable onSuccess) {
        super(new DeleteActionDialog.Texts(
                        I18n.t("attendance.delete.title"),
                        I18n.t("attendance.delete.confirmation", dto.getStudentCode(), dto.getAttendanceDate()),
                        I18n.t("attendance.delete.confirm"),
                        I18n.t("attendance.delete.invalid.code"),
                        I18n.t("attendance.delete.success"),
                        detail -> I18n.t("attendance.delete.error", detail)),
                () -> service.delete(dto.getId()),
                onSuccess,
                parent::showLoading,
                null);
    }
}
