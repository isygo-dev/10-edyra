package eu.isygoit.ui.edyra.studio.views.schoollife.attendance.dialog;

import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.StudentAttendanceDto;
import eu.isygoit.ui.edyra.studio.views.schoollife.attendance.AttendanceView;

public final class UpdateStudentAttendanceDialog extends AbstractStudentAttendanceFormDialog {

    public UpdateStudentAttendanceDialog(AttendanceView parent,
                                         StudentAttendanceServiceApi service,
                                         StudentServiceApi studentService,
                                         StudentAttendanceDto original,
                                         Runnable onSuccess) {
        super(parent, service, studentService, original, onSuccess);
    }
}
