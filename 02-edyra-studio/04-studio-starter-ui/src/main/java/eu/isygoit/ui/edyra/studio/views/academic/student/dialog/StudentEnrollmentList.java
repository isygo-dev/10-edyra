package eu.isygoit.ui.edyra.studio.views.academic.student.dialog;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.QueryParameters;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.BidiLtr;
import eu.isygoit.ui.common.component.LocaleAwareDateFormat;
import eu.isygoit.ui.common.notification.AppNotifications;
import eu.isygoit.ui.common.spring.SpringContextUtil;
import eu.isygoit.ui.edyra.studio.views.academic.enrollment.dialog.PaymentList;
import eu.isygoit.ui.edyra.studio.views.common.ServiceErrors;
import eu.isygoit.ui.edyra.studio.views.common.StudioEnumTag;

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

    private static final String ENROLLMENTS_ROUTE = "edyra-studio/enrollments";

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

    /**
     * "name (code)" of the class the student currently attends under this enrollment, or {@code null}.
     */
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
                .map(a -> eu.isygoit.ui.edyra.studio.views.common.ClassLabel.of(
                        a.getSchoolLevelName(), a.getSchoolClassName(), a.getSchoolClass()))
                .orElse(null);
    }

    private Div block(EnrollmentDto enrollment) {
        Div block = new Div();
        block.addClassName("student-enrollments__block");

        Div head = new Div();
        head.addClassName("payment-list__row");
        if (enrollment.getCode() != null) {
            head.add(StudioEnumTag.ofLabel(enrollment.getCode(), "UNKNOWN"));
        }
        if (enrollment.getSchoolYear() != null) {
            head.add(StudioEnumTag.ofLabel(enrollment.getSchoolYear(), "UNKNOWN"));
        }
        if (enrollment.getStatus() != null) {
            head.add(StudioEnumTag.of(enrollment.getStatus(), "enrollment.status"));
        }
        String className = currentClass(enrollment);
        if (className != null) {
            head.add(StudioEnumTag.ofLabel(className, "UNKNOWN"));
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

        // the payments of this enrollment, right under it and indented, most recent first
        Div paymentsBox = new Div();
        paymentsBox.addClassName("student-enrollments__payments");
        Span paymentsTitle = new Span(I18n.t("enrollment.dialog.details.section.payments"));
        paymentsTitle.addClassName("student-enrollments__payments-title");
        // editable: each change is saved with the enrollment right away
        PaymentList payments = new PaymentList(true);
        payments.setPayments(enrollment.getPayments());
        payments.onChange(changed -> savePayments(enrollment, payments, changed));
        paymentsBox.add(paymentsTitle, payments);
        block.add(paymentsBox);
        return block;
    }

    /**
     * Saves the payments of the enrollment (the server creates, updates and removes them to match the list). On
     * failure the list goes back to what is stored and the reason is shown; on success it shows what was saved, with
     * the codes the server assigned.
     */
    private void savePayments(EnrollmentDto enrollment, PaymentList list, List<PaymentDto> changed) {
        List<PaymentDto> previous = enrollment.getPayments();
        try {
            enrollment.setPayments(changed);
            var response = SpringContextUtil.getBean(EnrollmentServiceApi.class).update(enrollment.getId(), enrollment);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("HTTP " + response.getStatusCode().value());
            }
            enrollment.setPayments(response.getBody().getPayments());
            list.setPayments(enrollment.getPayments());
            AppNotifications.success(I18n.t("enrollment.dialog.add.payment.success"));
        } catch (Exception failure) {
            enrollment.setPayments(previous);
            list.setPayments(previous);
            AppNotifications.error(I18n.t("enrollment.dialog.add.payment.error",
                    ServiceErrors.detail(failure).orElse(String.valueOf(failure.getMessage()))));
        }
    }

    private void go(Map<String, String> parameters) {
        beforeNavigate.run();
        UI.getCurrent().navigate(ENROLLMENTS_ROUTE, QueryParameters.simple(parameters));
    }
}
