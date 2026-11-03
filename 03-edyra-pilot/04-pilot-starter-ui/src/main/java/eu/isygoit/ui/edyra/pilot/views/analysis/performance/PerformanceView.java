package eu.isygoit.ui.edyra.pilot.views.analysis.performance;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.dto.data.ImprovementActionDto;
import eu.isygoit.dto.data.ImprovementActionCreateDto;
import eu.isygoit.dto.data.PedagogicalReviewDto;
import eu.isygoit.edyra.feign.pilot.PedagogicalFeignService;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@RouteScope
@Route(value = "edyra-pilot/performance", layout = EdyraPilotMainLayout.class)
@RolesAllowed({"DIRECTOR", "ADMIN", "PEDAGOGICAL_MANAGER"})
public class PerformanceView extends VerticalLayout implements HasDynamicTitle {

    private final PedagogicalFeignService service;
    private final TextField period = field("Academic period code");
    private final TextField level = field("School level code");
    private final TextField schoolClass = field("Class code");
    private final TextField subject = field("Subject code");
    private final TextField comparedPeriod = field("Comparison period code (optional)");
    private final TextField responsibleStaff = field("Responsible staff code");
    private final TextArea actionText = new TextArea("Improvement action");
    private final VerticalLayout results = new VerticalLayout();

    @Autowired
    public PerformanceView(PedagogicalFeignService service) {
        this.service = service;
        setSizeFull();
        setPadding(true);
        add(new H2("Pedagogical review"),
                new Paragraph("Aggregate assessment review. No student-level results are displayed."));
        Button review = new Button("Review", event -> loadReview());
        Button createAction = new Button("Create improvement action", event -> createAction());
        actionText.setWidthFull();
        results.setPadding(false);
        add(period, level, schoolClass, subject, comparedPeriod, review,
                new H3("Plan an improvement action"), responsibleStaff, actionText, createAction, results);
    }

    @Override
    public String getPageTitle() {
        return "Pedagogical review";
    }

    private void loadReview() {
        results.removeAll();
        try {
            PedagogicalReviewDto review = service.review(period.getValue(), level.getValue(), schoolClass.getValue(),
                    subject.getValue(), blankToNull(comparedPeriod.getValue()));
            results.add(new H3("Aggregate results"));
            results.add(new Paragraph("Students: " + review.getStudentCount()
                    + " · Average: " + review.getAverage() + " · Pass rate: " + review.getPassRate() + "%"));
            results.add(new Paragraph("Approved grading policy: " + review.getGradingPolicy()));
            if (review.getComparedPeriodCode() != null) {
                results.add(new Paragraph(review.isComparable()
                        ? "Comparable; change from " + review.getComparedPeriodCode() + ": " + review.getAverageChange()
                        : "Not comparable: " + review.getComparisonReason()));
            }
            review.getExternalBenchmarks().forEach(benchmark -> results.add(new Paragraph(
                    "External benchmark · " + benchmark.getEvaluationKey() + ": " + benchmark.getScore()
                            + " (" + benchmark.getSource() + ", " + benchmark.getSourceUrl() + ")")));
            review.getImprovementActions().forEach(action -> results.add(actionSummary(action)));
        } catch (RuntimeException exception) {
            log.error("Failed to load pedagogical review", exception);
            Notification.show("The pedagogical review could not be loaded. Check the service logs for details.",
                    5000, Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void createAction() {
        if (blankToNull(comparedPeriod.getValue()) == null
                || blankToNull(responsibleStaff.getValue()) == null
                || blankToNull(actionText.getValue()) == null) {
            Notification.show("Provide a reevaluation period, responsible staff member, and action.",
                    4000, Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }
        try {
            service.createAction(ImprovementActionCreateDto.builder()
                    .baselinePeriodCode(period.getValue())
                    .reevaluationPeriodCode(comparedPeriod.getValue())
                    .schoolLevelCode(level.getValue())
                    .classCode(schoolClass.getValue())
                    .subjectCode(subject.getValue())
                    .responsibleStaffCode(responsibleStaff.getValue())
                    .actionText(actionText.getValue())
                    .build());
            Notification.show("Improvement action created.", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            loadReview();
        } catch (RuntimeException exception) {
            log.error("Failed to create pedagogical improvement action", exception);
            Notification.show("The improvement action could not be saved. Check the service logs for details.",
                    5000, Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private Paragraph actionSummary(ImprovementActionDto action) {
        return new Paragraph("Improvement action: " + action.getActionText() + " · baseline "
                + action.getBaselinePeriodCode() + " " + action.getBaselineAverage() + " · reevaluation "
                + action.getReevaluationPeriodCode() + " "
                + (action.getReevaluationAverage() == null ? "pending" : action.getReevaluationAverage()));
    }

    private static TextField field(String label) {
        TextField field = new TextField(label);
        field.setWidthFull();
        return field;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
