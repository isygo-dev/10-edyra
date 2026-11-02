package eu.isygoit.ui.edyra.pilot.views.schoollife.health.dialog;

import eu.isygoit.api.StudentHealthEventServiceApi;
import eu.isygoit.ui.edyra.pilot.views.schoollife.health.HealthView;

public final class CreateStudentHealthEventDialog extends AbstractStudentHealthEventFormDialog {

    public CreateStudentHealthEventDialog(HealthView parent,
                                          StudentHealthEventServiceApi service,
                                          Runnable onSuccess) {
        super(parent, service, null, onSuccess);
    }
}
