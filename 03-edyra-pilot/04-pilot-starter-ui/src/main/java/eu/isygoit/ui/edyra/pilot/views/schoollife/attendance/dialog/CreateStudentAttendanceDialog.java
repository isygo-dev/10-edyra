package eu.isygoit.ui.edyra.pilot.views.schoollife.attendance.dialog;

import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.ui.edyra.pilot.views.schoollife.attendance.AttendanceView;

public final class CreateStudentAttendanceDialog extends AbstractStudentAttendanceFormDialog {

    public CreateStudentAttendanceDialog(AttendanceView parent,
                                         StudentAttendanceServiceApi service,
                                         Runnable onSuccess) {
        super(parent, service, null, onSuccess);
    }
}
