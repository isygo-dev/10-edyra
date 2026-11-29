package eu.isygoit.ui.edyra.studio.views.schoollife.attendance.dialog;

import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.ui.edyra.studio.views.schoollife.attendance.AttendanceView;

public final class CreateStudentAttendanceDialog extends AbstractStudentAttendanceFormDialog {

    public CreateStudentAttendanceDialog(AttendanceView parent,
                                         StudentAttendanceServiceApi service,
                                         StudentServiceApi studentService,
                                         Runnable onSuccess) {
        super(parent, service, studentService, null, onSuccess);
    }
}
