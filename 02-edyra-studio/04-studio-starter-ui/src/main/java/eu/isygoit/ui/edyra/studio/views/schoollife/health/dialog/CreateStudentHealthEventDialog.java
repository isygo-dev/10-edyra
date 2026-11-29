package eu.isygoit.ui.edyra.studio.views.schoollife.health.dialog;

import eu.isygoit.api.StudentHealthEventServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.ui.edyra.studio.views.schoollife.health.HealthView;

public final class CreateStudentHealthEventDialog extends AbstractStudentHealthEventFormDialog {

    public CreateStudentHealthEventDialog(HealthView parent,
                                          StudentHealthEventServiceApi service,
                                          StudentServiceApi studentService,
                                          Runnable onSuccess) {
        super(parent, service, studentService, null, onSuccess);
    }
}
