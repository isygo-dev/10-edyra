package eu.isygoit.ui.edyra.pilot.views.academic.student.dialog;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.QueryParameters;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.edyra.pilot.views.academic.enrollment.dialog.PaymentList;
import eu.isygoit.ui.edyra.pilot.views.common.PilotEnumTag;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * The schooling of a student: every enrollment, most recent registration first, each as a row of tags
 * (registration number, school year, status, current class) with its payments listed underneath, most recent first.
 *
 * <p>"Add enrollment" and the edit button of a row open the enrollment screen (new enrollment for this student, or
 * the edit form of that enrollment); the host dialog is closed first through {@code beforeNavigate}. The list is
 * read from the server when the component is built. UI thread only.
 */
public class StudentEnrollmentList extends Div {

    private static final String ENROLLMENTS_ROUTE = "edyra-pilot/enrollments";

    private final String studentCode;
    private final Runnable beforeNavigate;

    public StudentEnrollmentList(StudentFacadeServiceApi service, Long studentId, String studentCode,
                                 Runnable beforeNavigate) {
        this.studentCode = studentCode;
        this.beforeNavigate = beforeNavigate;
        addClassName("student-enrollments");
        setWidthFull();

        Button add = new Button(I18n.t("student.enrollments.add"), VaadinIcon.PLUS.create(),
                event -> go(Map.of("student", studentCode)));
        add.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        add.setEnabled(studentCode != null && !studentCode.isBlank());
        add(add);

        List<EnrollmentDto> enrollments = load(service, studentId);
        if (enrollments.isEmpty()) {
            Span empty = new Span(I18n.t("student.enrollments.empty"));
            empty.addClassName("payment-list__empty");
            add(empty);
        }
        enrollments.forEach(enrollment -> add(block(enrollment)));
    }

    private static List<EnrollmentDto> load(StudentFacadeServiceApi service, Long studentId) {
        if (service == null || studentId == null) {
            return List.of();
        }
        try {
            List<EnrollmentDto> list = service.enrollments(studentId);
            if (list == null) {
                return List.of();
            }
            // the server already sorts; keep the order if a caller or mock does not
            return list.stream()
                    .sorted(Comparator.comparing(EnrollmentDto::getRegistrationDate,
                            Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList();
        } catch (Exception failure) {
            return List.of();
        }
    }

    private Div block(EnrollmentDto enrollment) {
        Div block = new Div();
        block.addClassName("student-enrollments__block");

        Div head = new Div();
        head.addClassName("payment-list__row");
        if (enrollment.getCode() != null) {
            head.add(PilotEnumTag.ofLabel(enrollment.getCode(), "UNKNOWN"));
        }
        if (enrollment.getSchoolYear() != null) {
            head.add(PilotEnumTag.ofLabel(enrollment.getSchoolYear(), "UNKNOWN"));
        }
        if (enrollment.getStatus() != null) {
            head.add(PilotEnumTag.of(enrollment.getStatus(), "enrollment.status"));
        }
        String className = currentClass(enrollment);
        if (className != null) {
            head.add(PilotEnumTag.ofLabel(className, "UNKNOWN"));
        }
        if (enrollment.getRegistrationDate() != null) {
            head.add(new Span(BidiLtr.wrap(LocaleAwareDateFormat.format(enrollment.getRegistrationDate()))));
        }
        Button edit = new Button(VaadinIcon.EDIT.create(), event -> go(Map.of("edit", String.valueOf(enrollment.getId()))));
        edit.setTooltipText(I18n.t("student.enrollments.edit"));
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON, ButtonVariant.LUMO_SMALL);
        Div actions = new Div(edit);
        actions.addClassName("payment-list__actions");
        head.add(actions);
        block.add(head);

        if (enrollment.getPayments() != null && !enrollment.getPayments().isEmpty()) {
            PaymentList payments = new PaymentList(false);
            payments.setPayments(enrollment.getPayments());
            block.add(payments);
        }
        return block;
    }

    /** "name (code)" of the class the student currently attends under this enrollment, or {@code null}. */
    private static String currentClass(EnrollmentDto enrollment) {
        if (enrollment.getAssignments() == null) {
            return null;
        }
        return enrollment.getAssignments().stream()
                .filter(a -> a.getEndDate() == null && a.getSchoolClass() != null
                        && (a.getStatus() == IEnumAssignmentStatus.Types.PROVISIONAL
                        || a.getStatus() == IEnumAssignmentStatus.Types.DEFINITIVE))
                .max(Comparator.comparing(AssignmentDto::getAssignmentDate,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(a -> (a.getSchoolClassName() == null ? "" : a.getSchoolClassName() + " ")
                        + "(" + a.getSchoolClass() + ")")
                .orElse(null);
    }

    private void go(Map<String, String> parameters) {
        beforeNavigate.run();
        UI.getCurrent().navigate(ENROLLMENTS_ROUTE, QueryParameters.simple(parameters));
    }
}
