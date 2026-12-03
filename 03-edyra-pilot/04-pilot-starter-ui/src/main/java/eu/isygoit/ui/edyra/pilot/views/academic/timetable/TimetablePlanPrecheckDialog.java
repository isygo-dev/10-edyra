package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.*;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.util.StringUtils;

import java.text.NumberFormat;
import java.util.*;

@Slf4j
final class TimetablePlanPrecheckDialog extends Dialog {

    private final TimeTableServiceApi timetableService;
    private final String schoolYear;
    private final Integer maxTimeSeconds;
    private final boolean unlimitedTime;
    private final Paragraph status = new Paragraph();
    private final ProgressBar progressBar = new ProgressBar();
    private final Paragraph counts = new Paragraph();
    private final Checkbox problemsOnly = new Checkbox(I18n.t("timetable.plan.precheck.problemsOnly"));
    private final VerticalLayout issues = new VerticalLayout();
    private final VerticalLayout checks = new VerticalLayout();
    private final Div requestSummarySection = new Div();
    private final Div requestSummary = new Div();
    private final H4 checksTitle = new H4(I18n.t("timetable.plan.precheck.checks.title"));
    private final H4 requestSummaryTitle = new H4(I18n.t("timetable.plan.precheck.summary.title"));
    private final Button checkButton = new Button(I18n.t("timetable.plan.precheck.action"));
    private List<TimetablePlanPrecheckCheckDto> allChecks = List.of();

    TimetablePlanPrecheckDialog(TimeTableServiceApi timetableService, String schoolYear) {
        this(timetableService, schoolYear, null, false);
    }

    /**
     * @param maxTimeSeconds search time typed by the school (null: the level default)
     * @param unlimitedTime  no time limit chosen: the checked request carries the maximum of Plan
     */
    TimetablePlanPrecheckDialog(TimeTableServiceApi timetableService, String schoolYear, Integer maxTimeSeconds,
                                boolean unlimitedTime) {
        this.maxTimeSeconds = maxTimeSeconds;
        this.unlimitedTime = unlimitedTime;
        this.timetableService = timetableService;
        this.schoolYear = schoolYear;
        setHeaderTitle(I18n.t("timetable.plan.precheck.title"));
        setWidth("min(1100px, 96vw)");
        status.addClassName("timetable-precheck__status");
        progressBar.setIndeterminate(true);
        progressBar.setWidthFull();
        progressBar.setVisible(false);
        progressBar.addClassName("timetable-precheck__progress");
        progressBar.getElement().setAttribute("aria-label", I18n.t("timetable.plan.precheck.loading"));
        checks.setPadding(false);
        checks.setSpacing(true);
        checks.setWidthFull();
        checks.addClassName("timetable-precheck__checks");
        issues.setPadding(false);
        issues.setSpacing(true);
        checks.setVisible(false);
        counts.setVisible(false);
        problemsOnly.setVisible(false);
        problemsOnly.addValueChangeListener(event -> applyCheckFilter());
        requestSummarySection.setWidthFull();
        requestSummarySection.setVisible(false);
        requestSummarySection.addClassName("timetable-precheck__summary-section");
        requestSummaryTitle.addClassName("timetable-precheck__summary-title");
        requestSummary.setWidthFull();
        requestSummary.addClassName("timetable-precheck__summary");
        requestSummarySection.add(requestSummaryTitle, requestSummary);
        checkButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        checkButton.addClickListener(event -> check());
        Button close = new Button(I18n.t("timetable.plan.compare.close"), event -> close());
        VerticalLayout content = new VerticalLayout(
                new Paragraph(I18n.t("timetable.plan.precheck.description")),
                status,
                progressBar,
                counts,
                checksTitle,
                problemsOnly,
                checks,
                requestSummarySection,
                new Paragraph(I18n.t("timetable.plan.precheck.availability.default")),
                new Paragraph(I18n.t("timetable.plan.precheck.capacity.disclaimer")),
                issues);
        content.setWidthFull();
        content.setPadding(false);
        content.addClassName("timetable-precheck__content");
        add(content);
        getFooter().add(new HorizontalLayout(close, checkButton));
    }

    private static List<SummaryRow> summaryRows(TimetablePlanRequestSummaryDto summary) {
        List<SummaryRow> rows = new ArrayList<>();
        rows.add(row("schoolYear", Objects.toString(summary.schoolYear(), "—")));
        rows.add(row("timezone", Objects.toString(summary.timezone(), "—")));
        rows.add(row("horizon", summary.horizonStart() + " → " + summary.horizonEnd()));
        rows.add(row("tickSeconds", I18n.t("timetable.plan.precheck.summary.seconds", summary.tickSeconds())));
        rows.add(row("classes", String.valueOf(summary.classCount())));
        rows.add(row("teachers", String.valueOf(summary.teacherCount())));
        rows.add(row("rooms", String.valueOf(summary.roomCount())));
        rows.add(row("resources", String.valueOf(summary.resourceCount())));
        rows.add(row("tasks", String.valueOf(summary.taskCount())));
        rows.add(row("slots", String.valueOf(summary.slotCount())));
        rows.add(row("constraints", String.valueOf(summary.constraintCount())));
        rows.add(row("objectives", String.valueOf(summary.objectiveCount())));
        rows.add(row("teachingDemand", formatMinutes(summary.requiredTeachingMinutes())));
        rows.add(row("teacherCapacity", formatMinutes(summary.teacherWeeklyCapacityMinutes())));
        rows.add(row("classCapacity", formatMinutes(summary.classWeeklyCapacityMinutes())));
        rows.add(row("roomCapacity", formatMinutes(summary.roomWeeklyCapacityMinutes())));
        rows.add(row("solverEngine", translateEnum("engine", summary.solverEngine())));
        rows.add(row("solverProfile", translateEnum("profile", summary.solverProfile())));
        rows.add(row("feasibilityMode", translateEnum("feasibility", summary.feasibilityMode())));
        rows.add(row("maxTime", summary.maxTimeSeconds() == null ? "—"
                : PlanGenerationSummary.duration(summary.maxTimeSeconds())));
        rows.add(row("workers", String.valueOf(summary.workerCount())));
        rows.add(row("gapTolerance", percent(summary.gapTolerance())));
        rows.add(row("deterministic", I18n.t(Boolean.TRUE.equals(summary.deterministic())
                ? "timetable.plan.precheck.summary.yes" : "timetable.plan.precheck.summary.no")));
        return rows;
    }

    private static SummaryRow row(String key, String value) {
        return new SummaryRow("timetable.plan.precheck.summary." + key, value);
    }

    private static String formatMinutes(Long minutes) {
        if (minutes == null) {
            return I18n.t("timetable.plan.precheck.summary.notCalculated");
        }
        return I18n.t("timetable.plan.precheck.summary.duration", minutes / 60, minutes % 60);
    }

    private static Span statusBadge(String severity) {
        String value = Objects.toString(severity, "WARNING").toUpperCase(Locale.ROOT);
        Span badge = new Span(I18n.t("timetable.plan.precheck.status." + value.toLowerCase(Locale.ROOT)));
        badge.addClassName("timetable-precheck__status-tag");
        badge.getElement().getThemeList().add("badge");
        badge.getElement().getThemeList().add(switch (value) {
            case "ERROR" -> "error";
            case "PASS" -> "success";
            case "WARNING" -> "warning";
            default -> "contrast";
        });
        return badge;
    }

    private static boolean countUnit(TimetablePlanPrecheckCheckDto row) {
        return TimetablePlanPrecheckCheckDto.UNIT_COUNT.equals(row.unit());
    }

    private static String formatValue(TimetablePlanPrecheckCheckDto row, Long value) {
        if (!countUnit(row)) {
            return formatMinutes(value);
        }
        if (value == null) {
            return "—";
        }
        return NumberFormat.getIntegerInstance(LocaleContextHolder.getLocale()).format(value);
    }

    private static String formatGap(TimetablePlanPrecheckCheckDto row) {
        Long required = row.requiredMinutes();
        Long available = row.availableMinutes();
        if ("PASS".equals(row.severity()) || countUnit(row) && "WARNING".equals(row.severity())) {
            return "—"; // nothing is short: a dash instead of a misleading "0 h 0 min"
        }
        if (required == null || available == null) {
            return countUnit(row) ? "—" : I18n.t("timetable.plan.precheck.summary.notCalculated");
        }
        return formatValue(row, Math.max(0, required - available));
    }

    private static String percent(Double value) {
        if (value == null) {
            return I18n.t("timetable.plan.precheck.summary.notCalculated");
        }
        NumberFormat format = NumberFormat.getPercentInstance(LocaleContextHolder.getLocale());
        format.setMaximumFractionDigits(2);
        return format.format(value);
    }

    private static String translateEnum(String group, String value) {
        String enumValue = Objects.toString(value, "");
        String key = "timetable.plan.precheck.summary." + group + "."
                + enumValue.toLowerCase(Locale.ROOT);
        String translated = I18n.t(key);
        return translated.equals(key) ? enumValue : translated;
    }

    private static String translate(String keyOrText) {
        if (!StringUtils.hasText(keyOrText)) {
            return "";
        }
        String translated = I18n.t(keyOrText);
        return translated.equals(keyOrText) ? keyOrText : translated;
    }

    private void check() {
        UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        checkButton.setEnabled(false);
        status.setText(I18n.t("timetable.plan.precheck.loading"));
        progressBar.setVisible(true);
        issues.removeAll();
        allChecks = List.of();
        checks.removeAll();
        counts.setVisible(false);
        problemsOnly.setVisible(false);
        requestSummary.removeAll();
        checks.setVisible(false);
        requestSummarySection.setVisible(false);
        checksTitle.setVisible(false);
        TimeTablePlanGenerationRequestDto request =
                new TimeTablePlanGenerationRequestDto(schoolYear, null, UUID.randomUUID().toString());
        request.setMaxTimeSeconds(unlimitedTime ? null : maxTimeSeconds);
        request.setUnlimitedTime(unlimitedTime);
        ContextAwareAsync.supplyAsync(() -> timetableService.precheckPlan(request))
                .whenComplete((report, failure) -> ui.access(() -> {
                    checkButton.setEnabled(true);
                    progressBar.setVisible(false);
                    if (!isAttached()) {
                        return;
                    }
                    if (failure != null) {
                        log.error("Timetable precheck failed for school year {}", schoolYear, failure);
                        status.setText(I18n.t("timetable.plan.precheck.error"));
                        return;
                    }
                    render(report);
                }));
    }

    private void render(TimetablePlanPrecheckDto report) {
        if (report == null) {
            status.setText(I18n.t("timetable.plan.precheck.error"));
            return;
        }
        String statusText = I18n.t(report.valid()
                ? "timetable.plan.precheck.valid" : "timetable.plan.precheck.invalid");
        if (report.planValidationRequired()) {
            statusText += " " + I18n.t("timetable.plan.precheck.planValidationRequired");
        }
        status.setText(statusText);
        allChecks = report.checks();
        long errors = allChecks.stream().filter(row -> "ERROR".equals(row.severity())).count();
        long warnings = allChecks.stream().filter(row -> "WARNING".equals(row.severity())).count();
        long passed = allChecks.size() - errors - warnings;
        counts.setText(allChecks.isEmpty() ? ""
                : I18n.t("timetable.plan.precheck.counts", errors, warnings, passed));
        counts.setVisible(!allChecks.isEmpty());
        problemsOnly.setVisible(errors + warnings > 0 && passed > 0);
        problemsOnly.setValue(errors + warnings > 0);
        applyCheckFilter();
        checksTitle.setVisible(!allChecks.isEmpty());
        checks.setVisible(!allChecks.isEmpty());
        boolean showSummary = report.valid() && report.requestSummary() != null;
        requestSummary.removeAll();
        if (showSummary) {
            summaryRows(report.requestSummary()).stream()
                    .map(TimetablePlanPrecheckDialog::summaryCard)
                    .forEach(requestSummary::add);
        }
        requestSummarySection.setVisible(showSummary);
        issues.removeAll();
        if (report.issues().isEmpty()) {
            issues.add(new Paragraph(I18n.t("timetable.plan.precheck.noIssues")));
            return;
        }
        issues.add(new H4(I18n.t("timetable.plan.precheck.issues", report.issues().size())));
        for (PlanIssue issue : report.issues()) {
            String translated = StringUtils.hasText(issue.messageKey())
                    ? I18n.t(issue.messageKey(), issue.args().toArray()) : "";
            String message = StringUtils.hasText(translated) && !translated.equals(issue.messageKey())
                    ? translated : Objects.toString(issue.message(), "");
            VerticalLayout item = new VerticalLayout();
            item.setPadding(false);
            item.setSpacing(false);
            item.add(new Paragraph(I18n.t("timetable.plan.precheck.issue",
                    Objects.toString(issue.severity(), ""),
                    Objects.toString(issue.entityKind(), ""),
                    Objects.toString(issue.entityCode(), ""))));
            if (StringUtils.hasText(message)) {
                item.add(new Paragraph(message));
            }
            if (StringUtils.hasText(issue.fixHint())) {
                String fix = I18n.t(issue.fixHint());
                item.add(new Paragraph(StringUtils.hasText(fix) && !fix.equals(issue.fixHint())
                        ? fix : I18n.t("timetable.plan.precheck.fix.review")));
            }
            if (StringUtils.hasText(issue.deepLink())) {
                item.add(new Anchor(issue.deepLink(), I18n.t("timetable.plan.precheck.openLink")));
            }
            issues.add(item);
        }
    }

    private void applyCheckFilter() {
        boolean onlyProblems = problemsOnly.isVisible() && Boolean.TRUE.equals(problemsOnly.getValue());
        List<TimetablePlanPrecheckCheckDto> visibleChecks = onlyProblems
                ? allChecks.stream().filter(row -> !"PASS".equals(row.severity())).toList()
                : allChecks;
        checks.removeAll();
        visibleChecks.stream()
                .map(TimetablePlanPrecheckDialog::checkCard)
                .forEach(checks::add);
    }

    private static Div checkCard(TimetablePlanPrecheckCheckDto row) {
        Div card = new Div();
        card.addClassName("timetable-precheck__check");
        card.addClassName("is-" + Objects.toString(row.severity(), "warning").toLowerCase(Locale.ROOT));
        HorizontalLayout heading = new HorizontalLayout();
        heading.setWidthFull();
        heading.setAlignItems(FlexComponent.Alignment.CENTER);
        heading.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        heading.addClassName("timetable-precheck__check-heading");
        Span title = new Span(I18n.t(row.labelKey()));
        title.addClassName("timetable-precheck__check-title");
        heading.add(title, statusBadge(row.severity()));

        Div fields = new Div(
                field(I18n.t("timetable.plan.precheck.table.scope"), translate(row.scope()), "scope"),
                field(I18n.t("timetable.plan.precheck.table.required"),
                        formatValue(row, row.requiredMinutes()), "required"),
                field(I18n.t("timetable.plan.precheck.table.available"),
                        formatValue(row, row.availableMinutes()), "available"),
                field(I18n.t("timetable.plan.precheck.table.gap"), formatGap(row), "gap"),
                field(I18n.t("timetable.plan.precheck.table.action"), translate(StringUtils.hasText(row.fixHint())
                        ? row.fixHint() : row.detailKey()), "action"));
        fields.addClassName("timetable-precheck__fields");
        card.add(heading, fields);
        return card;
    }

    private static Div summaryCard(SummaryRow row) {
        Div card = field(I18n.t(row.labelKey()), row.value(), "summary");
        card.addClassName("timetable-precheck__summary-item");
        return card;
    }

    private static Div field(String labelText, String valueText, String modifier) {
        Span label = new Span(labelText);
        label.addClassName("timetable-precheck__field-label");
        Span value = new Span(Objects.toString(valueText, ""));
        value.addClassName("timetable-precheck__field-value");
        Div field = new Div(label, value);
        field.addClassName("timetable-precheck__field");
        field.addClassName("timetable-precheck__field--" + modifier);
        return field;
    }

    private record SummaryRow(String labelKey, String value) {
    }
}
