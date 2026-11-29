package eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog;

import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.SchoolYearServiceApi;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.enrollment.EnrollmentView;

/**
 * Update dialog for {@link EnrollmentDto}. The form itself lives in
 * {@link AbstractEnrollmentFormDialog}; this class only updates the enrollment.
 */
public class UpdateEnrollmentDialog extends AbstractEnrollmentFormDialog {

    private final EnrollmentDto original;

    public UpdateEnrollmentDialog(EnrollmentView parentView,
                                  EnrollmentServiceApi enrollmentService,
                                  StudentServiceApi studentService,
                                  SchoolYearServiceApi schoolYearService,
                                  EnrollmentDto original,
                                  Runnable onSuccess) {
        super(I18n.t("enrollment.dialog.update.title",
                        original.getStudentName() != null ? original.getStudentName() : ""),
                onSuccess, "enrollment.dialog.update",
                parentView, enrollmentService, studentService, schoolYearService);
        this.original = original;
        setOkButtonText(I18n.t("enrollment.dialog.update.button"));

        buildForm();
        fillFrom(original);
    }

    @Override
    EnrollmentDto target() {
        return original;
    }

    @Override
    boolean persist(EnrollmentDto dto) {
        // IMappedCrudApi.update(Long, EnrollmentDto) -> ResponseEntity<EnrollmentDto>
        var response = enrollmentService.update(dto.getId(), dto);
        if (!response.getStatusCode().is2xxSuccessful()) {
            append(I18n.t("enrollment.dialog.update.error", "HTTP " + response.getStatusCode().value()));
            return false;
        }
        return true;
    }
}
