package eu.isygoit.ui.edyra.studio.views.schoollife.health.dialog;

import eu.isygoit.api.StudentHealthEventServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.StudentHealthEventDto;
import eu.isygoit.ui.edyra.studio.views.schoollife.health.HealthView;

public final class UpdateStudentHealthEventDialog extends AbstractStudentHealthEventFormDialog {

    public UpdateStudentHealthEventDialog(HealthView parent,
                                          StudentHealthEventServiceApi service,
                                          StudentServiceApi studentService,
                                          StudentHealthEventDto original,
                                          Runnable onSuccess) {
        super(parent, service, studentService, original, onSuccess);
    }
}
