package eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog;

import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.EnrollmentView;

/**
 * Create dialog for {@link EnrollmentDto}. The form itself lives in
 * {@link AbstractEnrollmentFormDialog}; this class only creates the enrollment.
 */
public class CreateEnrollmentDialog extends AbstractEnrollmentFormDialog {

    public CreateEnrollmentDialog(EnrollmentView parentView,
                                  EnrollmentServiceApi enrollmentService,
                                  StudentServiceApi studentService,
                                  SchoolYearServiceApi schoolYearService,
                                  Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.create.title"), onSuccess, "enrollment.dialog.create",
                parentView, enrollmentService, studentService, schoolYearService);
        setOkButtonText(I18n.t("enrollment.dialog.create.button"));

        buildForm();
        applyCreateDefaults();
    }

    @Override
    EnrollmentDto target() {
        return new EnrollmentDto();
    }

    @Override
    boolean persist(EnrollmentDto dto) {
        // IMappedCrudApi.create(EnrollmentDto) -> ResponseEntity<EnrollmentDto>
        var response = enrollmentService.create(dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("enrollment.dialog.create.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
