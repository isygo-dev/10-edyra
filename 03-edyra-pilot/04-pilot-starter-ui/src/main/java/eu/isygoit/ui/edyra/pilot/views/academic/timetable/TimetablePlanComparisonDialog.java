package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.TimetablePlanComparisonDto;
import eu.isygoit.dto.response.Assignment;
import eu.isygoit.dto.response.ResourceAssignment;
import eu.isygoit.dto.response.ScenarioComparison;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
final class TimetablePlanComparisonDialog extends Dialog {

    private final TimeTableServiceApi timetableService;
    private final Long leftRunId;
    private final TextField rightRunId = new TextField(I18n.t("timetable.plan.compare.rightRun"));
    private final Paragraph status = new Paragraph();
    private final VerticalLayout result = new VerticalLayout();
    private final Button compareButton = new Button(I18n.t("timetable.plan.compare.action"));

    TimetablePlanComparisonDialog(TimeTableServiceApi timetableService, Long leftRunId) {
        this.timetableService = timetableService;
        this.leftRunId = leftRunId;
        setHeaderTitle(I18n.t("timetable.plan.compare.title"));
        setWidth("min(900px, 95vw)");
        rightRunId.setRequired(true);
        rightRunId.setAllowedCharPattern("[0-9]");
        rightRunId.setHelperText(I18n.t("timetable.plan.compare.leftRun", leftRunId));
        result.setPadding(false);
        result.setSpacing(true);
        result.setWidthFull();
        compareButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        compareButton.addClickListener(event -> compare());
        Button close = new Button(I18n.t("timetable.plan.compare.close"), event -> close());
        add(new VerticalLayout(rightRunId, status, result));
        getFooter().add(new HorizontalLayout(close, compareButton));
    }

    private static String taskLabel(Map<String, String> labels, String taskId) {
        return labels.getOrDefault(taskId, Objects.toString(taskId, ""));
    }

    private static String assignmentLabel(Assignment assignment, Map<String, String> labels) {
        if (assignment == null) {
            return I18n.t("timetable.plan.compare.none");
        }
        String resources = assignment.resources().stream()
                .map(ResourceAssignment::resourceId)
                .map(id -> labels.getOrDefault(id, id))
                .filter(StringUtils::hasText)
                .reduce((left, right) -> left + ", " + right)
                .orElse(I18n.t("timetable.plan.compare.noResources"));
        return Objects.toString(assignment.start(), "—") + " · " + resources;
    }

    private void compare() {
        Long rightId;
        try {
            rightId = Long.valueOf(rightRunId.getValue().trim());
        } catch (RuntimeException exception) {
            status.setText(I18n.t("timetable.plan.compare.invalidRun"));
            return;
        }
        if (rightId <= 0 || Objects.equals(leftRunId, rightId)) {
            status.setText(I18n.t("timetable.plan.compare.invalidRun"));
            return;
        }
        UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        compareButton.setEnabled(false);
        status.setText(I18n.t("timetable.plan.compare.loading"));
        result.removeAll();
        ContextAwareAsync.supplyAsync(() -> timetableService.comparePlanRuns(leftRunId, rightId))
                .whenComplete((comparison, failure) -> ui.access(() -> {
                    compareButton.setEnabled(true);
                    if (!isAttached()) {
                        return;
                    }
                    if (failure != null) {
                        log.error("Failed to compare timetable plan runs {} and {}", leftRunId, rightId, failure);
                        status.setText(I18n.t("timetable.plan.compare.error"));
                        return;
                    }
                    render(comparison);
                }));
    }

    private void render(TimetablePlanComparisonDto response) {
        if (response == null || response.comparison() == null) {
            status.setText(I18n.t("timetable.plan.compare.error"));
            return;
        }
        ScenarioComparison comparison = response.comparison();
        status.setText(I18n.t("timetable.plan.compare.summary",
                comparison.added().size(), comparison.removed().size(), comparison.moved().size(),
                comparison.unplannedTaskDelta(), comparison.constraintViolationDelta()));
        List<ComparisonRow> rows = new ArrayList<>();
        Map<String, String> taskLabels = response.taskLabels() == null ? Map.of() : response.taskLabels();
        Map<String, String> resourceLabels = response.resourceLabels() == null ? Map.of() : response.resourceLabels();
        comparison.added().forEach(assignment -> rows.add(new ComparisonRow(
                I18n.t("timetable.plan.compare.added"), taskLabel(taskLabels, assignment.taskId()),
                I18n.t("timetable.plan.compare.none"), assignmentLabel(assignment, resourceLabels))));
        comparison.removed().forEach(assignment -> rows.add(new ComparisonRow(
                I18n.t("timetable.plan.compare.removed"), taskLabel(taskLabels, assignment.taskId()),
                assignmentLabel(assignment, resourceLabels), I18n.t("timetable.plan.compare.none"))));
        comparison.moved().forEach(change -> rows.add(new ComparisonRow(
                I18n.t("timetable.plan.compare.moved"), taskLabel(taskLabels, change.taskId()),
                assignmentLabel(change.before(), resourceLabels), assignmentLabel(change.after(), resourceLabels))));

        result.removeAll();
        result.add(new H4(I18n.t("timetable.plan.compare.objectives")));
        comparison.tierDeltas().forEach(delta -> result.add(new Paragraph(I18n.t(
                "timetable.plan.compare.objective", delta.tier(),
                Objects.toString(delta.leftValue(), "—"), Objects.toString(delta.rightValue(), "—"),
                Objects.toString(delta.delta(), "—")))));
        if (rows.isEmpty()) {
            result.add(new Paragraph(I18n.t("timetable.plan.compare.noChanges")));
            return;
        }
        Grid<ComparisonRow> grid = new Grid<>();
        grid.addColumn(ComparisonRow::change).setHeader(I18n.t("timetable.plan.compare.change"));
        grid.addColumn(ComparisonRow::task).setHeader(I18n.t("timetable.plan.compare.task"));
        grid.addColumn(ComparisonRow::left).setHeader(I18n.t("timetable.plan.compare.left"));
        grid.addColumn(ComparisonRow::right).setHeader(I18n.t("timetable.plan.compare.right"));
        grid.setItems(rows);
        grid.setAllRowsVisible(true);
        result.add(grid);
    }

    private record ComparisonRow(String change, String task, String left, String right) {
    }
}
