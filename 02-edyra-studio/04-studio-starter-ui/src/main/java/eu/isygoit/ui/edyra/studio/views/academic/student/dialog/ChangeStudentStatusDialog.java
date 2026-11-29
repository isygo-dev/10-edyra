package eu.isygoit.ui.edyra.studio.views.academic.student.dialog;

import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.StatusTransitionOptionDto;
import eu.isygoit.dto.data.StatusTransitionRequestDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.studio.views.academic.student.StudentView;
import eu.isygoit.ui.edyra.studio.views.common.StatusTransitionDialog;

import java.util.List;

/**
 * Moves a student to another status through the server workflow (leave, suspension, administrative hold, exit...).
 * A leaving status also closes the student's open enrollments on the server; the dialog warns about it.
 */
public class ChangeStudentStatusDialog extends StatusTransitionDialog {

    private static final java.util.Set<String> LEAVES_SCHOOL =
            java.util.Set.of("WITHDRAWN", "TRANSFERRED_OUT", "EXPELLED", "DECEASED");
    private static final java.util.Set<String> IRREVERSIBLE = java.util.Set.of("EXPELLED", "DECEASED");
    private final StudentView parentView;
    private final StudentFacadeServiceApi studentService;
    private final StudentMinDto student;

    public ChangeStudentStatusDialog(StudentView parentView,
                                     StudentFacadeServiceApi studentService,
                                     StudentMinDto student,
                                     Runnable onSuccess) {
        super(I18n.t("student.dialog.change.status.title",
                        ((student.getFirstName() == null ? "" : student.getFirstName()) + " "
                                + (student.getLastName() == null ? "" : student.getLastName())).trim()),
                "student.status.", loadOptions(studentService, student), onSuccess);
        this.parentView = parentView;
        this.studentService = studentService;
        this.student = student;
    }

    private static List<StatusTransitionOptionDto> loadOptions(StudentFacadeServiceApi service, StudentMinDto student) {
        try {
            List<StatusTransitionOptionDto> options = service.transitions(student.getId());
            return options == null ? List.of() : options;
        } catch (Exception failure) {
            return List.of();
        }
    }

    @Override
    protected String impactKey(String status) {
        if (LEAVES_SCHOOL.contains(status)) {
            return "status.impact.student.leaves";
        }
        return switch (status) {
            case "ON_LEAVE", "SUSPENDED", "BLOCKED" -> "status.impact.student.hold";
            case "ENROLLED" -> "status.impact.student.resume";
            default -> null;
        };
    }

    @Override
    protected boolean irreversible(String status) {
        return IRREVERSIBLE.contains(status);
    }

    @Override
    protected void submit(StatusTransitionRequestDto request) {
        parentView.showLoading(true);
        try {
            studentService.transition(student.getId(), request);
        } finally {
            parentView.showLoading(false);
        }
    }
}
