package eu.isygoit.ui.edyra.pilot.views.schoollife.attendance.dialog;

import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.dto.data.StudentAttendanceDto;
import eu.isygoit.ui.edyra.pilot.views.schoollife.attendance.AttendanceView;

public final class UpdateStudentAttendanceDialog extends AbstractStudentAttendanceFormDialog {

    public UpdateStudentAttendanceDialog(AttendanceView parent,
                                         StudentAttendanceServiceApi service,
                                         StudentAttendanceDto original,
                                         Runnable onSuccess) {
        super(parent, service, original, onSuccess);
    }
}
