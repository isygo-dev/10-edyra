package eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog;

import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.StatusTransitionOptionDto;
import eu.isygoit.dto.data.StatusTransitionRequestDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.enrollment.EnrollmentView;
import eu.isygoit.ui.edyra.studio.views.common.StatusTransitionDialog;

import java.util.List;

/**
 * Moves an enrollment to another status through the server workflow: the statuses offered, their blockers (school
 * year closed, competing registration, no class assigned...) and the reason required for exits all come from the
 * server, which also checks the change again when it is submitted.
 */
public class ChangeEnrollmentStatusDialog extends StatusTransitionDialog {

    private static final java.util.Set<String> ENDS_ATTENDANCE =
            java.util.Set.of("COMPLETED", "TRANSFERRED", "WITHDRAWN", "EXPELLED", "CANCELLED");
    private static final java.util.Set<String> IRREVERSIBLE =
            java.util.Set.of("EXPELLED", "CANCELLED", "WITHDRAWN", "TRANSFERRED");
    private final EnrollmentView parentView;
    private final EnrollmentServiceApi enrollmentService;
    private final EnrollmentDto enrollment;

    public ChangeEnrollmentStatusDialog(EnrollmentView parentView,
                                        EnrollmentServiceApi enrollmentService,
                                        EnrollmentDto enrollment,
                                        Runnable onSuccess) {
        this(parentView, enrollmentService, enrollment, onSuccess, null);
    }

    /**
     * @param initialStatus status to select when the dialog opens (e.g. from a board drop), or {@code null}
     */
    public ChangeEnrollmentStatusDialog(EnrollmentView parentView,
                                        EnrollmentServiceApi enrollmentService,
                                        EnrollmentDto enrollment,
                                        Runnable onSuccess,
                                        String initialStatus) {
        super(I18n.t("enrollment.dialog.change.status.title",
                        enrollment.getStudentName() != null ? enrollment.getStudentName() : ""),
                "enrollment.status.", loadOptions(enrollmentService, enrollment), onSuccess);
        this.parentView = parentView;
        this.enrollmentService = enrollmentService;
        this.enrollment = enrollment;
        preselect(initialStatus);
    }

    private static List<StatusTransitionOptionDto> loadOptions(EnrollmentServiceApi service, EnrollmentDto enrollment) {
        try {
            List<StatusTransitionOptionDto> options = service.transitions(enrollment.getId());
            return options == null ? List.of() : options;
        } catch (Exception failure) {
            return List.of();
        }
    }

    @Override
    protected String impactKey(String status) {
        if (ENDS_ATTENDANCE.contains(status)) {
            return "status.impact.enrollment.endsAttendance";
        }
        return "ACTIVE".equals(status) ? "status.impact.enrollment.active" : null;
    }

    @Override
    protected Runnable blockerAction(String code) {
        return "assignment.missing".equals(code) ? () -> parentView.openAssignClassDialog(enrollment) : null;
    }

    @Override
    protected boolean irreversible(String status) {
        return IRREVERSIBLE.contains(status);
    }

    @Override
    protected void submit(StatusTransitionRequestDto request) {
        parentView.showLoading(true);
        try {
            enrollmentService.transition(enrollment.getId(), request);
        } finally {
            parentView.showLoading(false);
        }
    }
}
