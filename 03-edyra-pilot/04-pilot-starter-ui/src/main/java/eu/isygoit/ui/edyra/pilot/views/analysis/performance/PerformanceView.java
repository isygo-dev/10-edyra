package eu.isygoit.ui.edyra.pilot.views.analysis.performance;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.dto.data.AcademicAssessmentResultCreateDto;
import eu.isygoit.dto.data.AcademicGradingPolicyCreateDto;
import eu.isygoit.dto.data.AcademicGradingPolicyDto;
import eu.isygoit.dto.data.ImprovementActionCreateDto;
import eu.isygoit.dto.data.ImprovementActionDto;
import eu.isygoit.dto.data.ImprovementActionStatusUpdateDto;
import eu.isygoit.dto.data.PedagogicalAssessmentCreateDto;
import eu.isygoit.dto.data.PedagogicalAssessmentDto;
import eu.isygoit.dto.data.PedagogicalReviewDto;
import eu.isygoit.enums.IEnumGradingAggregationMethod;
import eu.isygoit.enums.IEnumGradingPolicyState;
import eu.isygoit.enums.IEnumImprovementActionStatus;
import eu.isygoit.edyra.feign.pilot.PedagogicalFeignService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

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
    private final TextField comparedPeriod = field("Comparison / reevaluation period code");

    private final TextField policyName = field("Policy name");
    private final TextField policyScale = field("Scale maximum");
    private final TextField policyThreshold = field("Pass threshold");
    private final ComboBox<IEnumGradingAggregationMethod.Types> aggregationMethod =
            new ComboBox<>("Aggregation method");
    private final VerticalLayout policyRows = new VerticalLayout();
    private final ComboBox<AcademicGradingPolicyDto> approvedPolicy = new ComboBox<>("Approved grading policy");

    private final TextField evaluationKey = field("Evaluation comparison key");
    private final TextField assessmentName = field("Assessment name");
    private final TextField maximumScore = field("Maximum score");
    private final TextField assessmentWeight = field("Weight");
    private final TextField benchmarkScore = field("External benchmark score (optional)");
    private final TextField benchmarkSource = field("Benchmark source (optional)");
    private final TextField benchmarkUrl = field("Benchmark URL (optional)");
    private final DatePicker benchmarkDate = new DatePicker("Benchmark reference date (optional)");
    private final ComboBox<PedagogicalAssessmentDto> assessmentPicker =
            new ComboBox<>("Assessment for result entry");
    private final TextArea resultRows = new TextArea("Student code, score (one result per line)");

    private final TextField responsibleStaff = field("Responsible staff code");
    private final TextArea actionText = new TextArea("Improvement action");
    private final VerticalLayout results = new VerticalLayout();
    private PedagogicalReviewDto currentReview;

    @Autowired
    public PerformanceView(PedagogicalFeignService service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("performance-view");

        VerticalLayout header = new VerticalLayout();
        header.setPadding(false);
        header.setSpacing(false);
        header.addClassName("performance-header");
        H2 title = new H2(I18n.t("performance.view.title"));
        Paragraph subtitle = new Paragraph(I18n.t("performance.view.subtitle"));
        subtitle.addClassName("performance-subtitle");
        header.add(title, subtitle);
        add(header);

        add(new H3("Review scope"), period, level, schoolClass, subject, comparedPeriod,
                new Button("Review", event -> loadReview()), results);

        aggregationMethod.setItems(IEnumGradingAggregationMethod.Types.values());
        aggregationMethod.setValue(IEnumGradingAggregationMethod.Types.MEAN);
        add(new H3("Grading policies"), policyName, policyScale, policyThreshold, aggregationMethod,
                new Button("Create draft policy", event -> createPolicy()), policyRows);

        approvedPolicy.setWidthFull();
        approvedPolicy.setItemLabelGenerator(policy -> policy.getName() + " · revision " + policy.getRevision()
                + " · " + policy.getState());
        add(new H3("Assessment setup"), evaluationKey, assessmentName, maximumScore, assessmentWeight,
                approvedPolicy, benchmarkScore, benchmarkSource, benchmarkUrl, benchmarkDate,
                new Button("Create assessment", event -> createAssessment()),
                new Button("Load assessments for scope", event -> loadAssessments()), assessmentPicker);

        resultRows.setWidthFull();
        resultRows.setMinHeight("10em");
        assessmentPicker.setWidthFull();
        add(new H3("Record results"), resultRows,
                new Button("Record result batch", event -> recordResults()));

        actionText.setWidthFull();
        actionText.setMinHeight("6em");
        add(new H3("Plan an improvement action"), responsibleStaff, actionText,
                new Button("Create improvement action", event -> createAction()));

        results.setPadding(false);
        results.setWidthFull();
        policyRows.setPadding(false);
        policyRows.setWidthFull();
        reloadPolicies();
    }

    @Override
    public String getPageTitle() {
        return I18n.t("performance.view.title");
    }

    private void reloadPolicies() {
        try {
            List<AcademicGradingPolicyDto> policies = service.listPolicies();
            policyRows.removeAll();
            List<AcademicGradingPolicyDto> approved = new ArrayList<>();
            for (AcademicGradingPolicyDto policy : policies) {
                HorizontalLayout row = new HorizontalLayout();
                row.setAlignItems(FlexComponent.Alignment.CENTER);
                row.add(new Paragraph(policy.getName() + " · revision " + policy.getRevision() + " · scale "
                        + policy.getScaleMaximum() + " · pass " + policy.getPassThreshold() + " · "
                        + policy.getAggregationMethod() + " · " + policy.getState()));
                if (policy.getState() == IEnumGradingPolicyState.Types.DRAFT) {
                    row.add(new Button("Submit", event -> runPolicyTransition(
                            () -> service.submitPolicy(policy.getId()))));
                } else if (policy.getState() == IEnumGradingPolicyState.Types.PENDING_APPROVAL) {
                    row.add(new Button("Approve", event -> runPolicyTransition(
                            () -> service.approvePolicy(policy.getId()))));
                }
                policyRows.add(row);
                if (policy.getState() == IEnumGradingPolicyState.Types.APPROVED) {
                    approved.add(policy);
                }
            }
            approvedPolicy.setItems(approved);
        } catch (RuntimeException exception) {
            reportFailure("Grading policies could not be loaded", exception);
        }
    }

    private void runPolicyTransition(Runnable transition) {
        try {
            transition.run();
            reloadPolicies();
            success("Grading policy updated.");
        } catch (RuntimeException exception) {
            reportFailure("The grading-policy transition failed", exception);
        }
    }

    private void createPolicy() {
        try {
            service.createPolicy(AcademicGradingPolicyCreateDto.builder()
                    .name(required(policyName.getValue(), "Policy name"))
                    .scaleMaximum(decimal(policyScale.getValue(), "Scale maximum"))
                    .passThreshold(decimal(policyThreshold.getValue(), "Pass threshold"))
                    .aggregationMethod(aggregationMethod.getValue())
                    .build());
            reloadPolicies();
            success("Draft grading policy created.");
        } catch (RuntimeException exception) {
            reportFailure("The grading policy could not be created", exception);
        }
    }

    private void createAssessment() {
        try {
            if (approvedPolicy.getValue() == null) {
                throw new IllegalArgumentException("Select an approved grading policy.");
            }
            Long id = service.createAssessment(PedagogicalAssessmentCreateDto.builder()
                    .periodCode(required(period.getValue(), "Academic period"))
                    .schoolLevelCode(required(level.getValue(), "School level"))
                    .classCode(required(schoolClass.getValue(), "Class"))
                    .subjectCode(required(subject.getValue(), "Subject"))
                    .comparisonKey(required(evaluationKey.getValue(), "Evaluation comparison key"))
                    .name(required(assessmentName.getValue(), "Assessment name"))
                    .maximumScore(decimal(maximumScore.getValue(), "Maximum score"))
                    .weight(decimal(assessmentWeight.getValue(), "Weight"))
                    .gradingPolicyId(approvedPolicy.getValue().getId())
                    .benchmarkScore(optionalDecimal(benchmarkScore.getValue(), "Benchmark score"))
                    .benchmarkSource(blankToNull(benchmarkSource.getValue()))
                    .benchmarkSourceUrl(blankToNull(benchmarkUrl.getValue()))
                    .benchmarkReferenceDate(benchmarkDate.getValue())
                    .build());
            success("Assessment created with ID " + id + ".");
            loadAssessments();
            assessmentPicker.getListDataView().getItems()
                    .filter(assessment -> id.equals(assessment.getId()))
                    .findFirst().ifPresent(assessmentPicker::setValue);
        } catch (RuntimeException exception) {
            reportFailure("The assessment could not be created", exception);
        }
    }

    private void loadAssessments() {
        if (!hasScope()) {
            error("Enter the period, level, class, and subject before loading assessments.");
            return;
        }
        try {
            assessmentPicker.setItems(service.listAssessments(period.getValue().trim(), level.getValue().trim(),
                    schoolClass.getValue().trim(), subject.getValue().trim()));
            assessmentPicker.setItemLabelGenerator(assessment ->
                    assessment.getId() + " · " + assessment.getComparisonKey() + " · "
                            + assessment.getRecordedResultCount() + "/" + assessment.getExpectedStudentCount()
                            + " results");
        } catch (RuntimeException exception) {
            reportFailure("Assessments could not be loaded", exception);
        }
    }

    private void recordResults() {
        try {
            if (assessmentPicker.getValue() == null) {
                throw new IllegalArgumentException("Select an assessment.");
            }
            List<AcademicAssessmentResultCreateDto.Result> parsed = parseResults(resultRows.getValue());
            int count = service.recordResults(assessmentPicker.getValue().getId(),
                    new AcademicAssessmentResultCreateDto(parsed));
            success(count + " result(s) recorded.");
            resultRows.clear();
            loadAssessments();
        } catch (RuntimeException exception) {
            reportFailure("The results could not be recorded", exception);
        }
    }

    private List<AcademicAssessmentResultCreateDto.Result> parseResults(String input) {
        List<AcademicAssessmentResultCreateDto.Result> parsed = new ArrayList<>();
        String[] lines = input == null ? new String[0] : input.split("\\R");
        for (int index = 0; index < lines.length; index++) {
            String line = lines[index].trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] columns = line.split("[,;\\t]", -1);
            if (columns.length != 2 || columns[0].isBlank() || columns[1].isBlank()) {
                throw new IllegalArgumentException("Line " + (index + 1)
                        + " must contain a student code and score separated by a comma, semicolon, or tab.");
            }
            try {
                parsed.add(new AcademicAssessmentResultCreateDto.Result(
                        columns[0].trim(), new BigDecimal(columns[1].trim())));
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Line " + (index + 1) + " has an invalid score.", exception);
            }
        }
        if (parsed.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one result.");
        }
        return parsed;
    }

    private void loadReview() {
        currentReview = null;
        results.removeAll();
        if (!hasScope()) {
            error("Enter the period, level, class, and subject before reviewing.");
            return;
        }
        try {
            currentReview = service.review(period.getValue().trim(), level.getValue().trim(),
                    schoolClass.getValue().trim(), subject.getValue().trim(),
                    blankToNull(comparedPeriod.getValue()));
            results.add(new H3("Aggregate results"));
            results.add(new Paragraph("Recorded students: " + currentReview.getStudentCount() + "/"
                    + currentReview.getExpectedStudentCount() + " · Average: " + currentReview.getAverage()
                    + " · Pass rate: " + currentReview.getPassRate() + "% · Grading policy: "
                    + currentReview.getGradingPolicy()));
            if (!currentReview.isResultsComplete()) {
                results.add(new Paragraph("Provisional results — " + currentReview.getCompletenessReason()));
            }
            if (currentReview.getComparedPeriodCode() != null) {
                results.add(new Paragraph(currentReview.isComparable()
                        ? "Comparable with " + currentReview.getComparedPeriodCode() + ": "
                        + currentReview.getComparedAverage() + " · change " + currentReview.getAverageChange()
                        : "Not comparable with " + currentReview.getComparedPeriodCode() + ": "
                        + currentReview.getComparisonReason()));
            }
            if (currentReview.getExternalBenchmarks() != null) {
                currentReview.getExternalBenchmarks().forEach(benchmark -> results.add(new Paragraph(
                        "External benchmark · " + benchmark.getEvaluationKey() + ": " + benchmark.getScore()
                                + " (" + benchmark.getSource() + ", " + benchmark.getSourceUrl()
                                + (benchmark.getReferenceDate() == null ? "" : ", " + benchmark.getReferenceDate())
                                + ")")));
            }
            if (currentReview.getImprovementActions() != null) {
                currentReview.getImprovementActions().forEach(action -> results.add(actionSummary(action)));
            }
        } catch (RuntimeException exception) {
            reportFailure("The pedagogical review could not be loaded", exception);
        }
    }

    private void createAction() {
        if (currentReview == null || !currentReview.isResultsComplete()) {
            error("Load a complete baseline review before creating an improvement action.");
            return;
        }
        if (blankToNull(comparedPeriod.getValue()) == null
                || blankToNull(responsibleStaff.getValue()) == null
                || blankToNull(actionText.getValue()) == null) {
            error("Provide a reevaluation period, responsible staff member, and action.");
            return;
        }
        try {
            service.createAction(ImprovementActionCreateDto.builder()
                    .baselinePeriodCode(period.getValue().trim())
                    .reevaluationPeriodCode(comparedPeriod.getValue().trim())
                    .schoolLevelCode(level.getValue().trim())
                    .classCode(schoolClass.getValue().trim())
                    .subjectCode(subject.getValue().trim())
                    .responsibleStaffCode(responsibleStaff.getValue().trim())
                    .actionText(actionText.getValue().trim())
                    .build());
            success("Improvement action created.");
            loadReview();
        } catch (RuntimeException exception) {
            reportFailure("The improvement action could not be saved", exception);
        }
    }

    private VerticalLayout actionSummary(ImprovementActionDto action) {
        VerticalLayout row = new VerticalLayout();
        row.setPadding(false);
        row.setSpacing(false);
        row.add(new Paragraph("Improvement action · " + action.getActionText() + " · owner "
                + action.getResponsibleStaffCode() + " · status " + action.getStatus() + " · baseline "
                + action.getBaselinePeriodCode() + " " + action.getBaselineAverage()));
        if (action.getReevaluationAverage() != null) {
            row.add(new Paragraph("Reevaluation " + action.getReevaluationPeriodCode() + ": "
                    + action.getReevaluationAverage() + " · change " + action.getReevaluationChange()));
        } else {
            row.add(new Paragraph("Reevaluation " + action.getReevaluationPeriodCode() + ": "
                    + action.getReevaluationComparisonReason()));
        }
        if (action.getStatus() != IEnumImprovementActionStatus.Types.COMPLETED) {
            ComboBox<IEnumImprovementActionStatus.Types> status = new ComboBox<>("Update status");
            status.setItems(nextStatuses(action.getStatus(),
                    action.getReevaluationAverage() != null));
            status.setValue(action.getStatus());
            Button update = new Button("Save status", event -> {
                if (status.getValue() == null) {
                    error("Select an action status.");
                    return;
                }
                try {
                    service.updateActionStatus(action.getId(),
                            ImprovementActionStatusUpdateDto.builder().status(status.getValue()).build());
                    success("Improvement action status updated.");
                    loadReview();
                } catch (RuntimeException exception) {
                    reportFailure("The improvement action status could not be updated", exception);
                }
            });
            row.add(new HorizontalLayout(status, update));
        }
        return row;
    }

    private List<IEnumImprovementActionStatus.Types> nextStatuses(IEnumImprovementActionStatus.Types current,
                                                                  boolean reevaluationComparable) {
        List<IEnumImprovementActionStatus.Types> statuses = new ArrayList<>();
        statuses.add(current);
        switch (current) {
            case ASSIGNED -> statuses.add(IEnumImprovementActionStatus.Types.OPEN);
            case OPEN -> statuses.add(IEnumImprovementActionStatus.Types.IN_PROGRESS);
            case IN_PROGRESS -> {
                if (reevaluationComparable) {
                    statuses.add(IEnumImprovementActionStatus.Types.COMPLETED);
                }
            }
            case COMPLETED -> {
            }
        }
        return statuses;
    }

    private boolean hasScope() {
        return blankToNull(period.getValue()) != null && blankToNull(level.getValue()) != null
                && blankToNull(schoolClass.getValue()) != null && blankToNull(subject.getValue()) != null;
    }

    private static BigDecimal decimal(String value, String label) {
        String normalized = required(value, label);
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " must be a valid number.", exception);
        }
    }

    private static BigDecimal optionalDecimal(String value, String label) {
        return blankToNull(value) == null ? null : decimal(value, label);
    }

    private static String required(String value, String label) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return normalized;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static TextField field(String label) {
        TextField field = new TextField(label);
        field.setWidthFull();
        return field;
    }

    private void success(String message) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void error(String message) {
        Notification.show(message, 4000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private void reportFailure(String message, RuntimeException exception) {
        log.error(message, exception);
        error(message + ". Check the service logs for details.");
    }
}
