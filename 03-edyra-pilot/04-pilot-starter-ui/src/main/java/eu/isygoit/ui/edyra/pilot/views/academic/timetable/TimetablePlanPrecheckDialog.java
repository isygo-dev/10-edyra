package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.PlanIssue;
import eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto;
import eu.isygoit.dto.data.TimetablePlanRequestSummaryDto;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.data.TimetablePlanPrecheckDto;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.util.StringUtils;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Slf4j
final class TimetablePlanPrecheckDialog extends Dialog {

    private final TimeTableServiceApi timetableService;
    private final String schoolYear;
    private final Paragraph status = new Paragraph();
    private final VerticalLayout issues = new VerticalLayout();
    private final Grid<TimetablePlanPrecheckCheckDto> checks = new Grid<TimetablePlanPrecheckCheckDto>();
    private final Grid<SummaryRow> requestSummary = new Grid<SummaryRow>();
    private final H4 checksTitle = new H4(I18n.t("timetable.plan.precheck.checks.title"));
    private final H4 requestSummaryTitle = new H4(I18n.t("timetable.plan.precheck.summary.title"));
    private final Button checkButton = new Button(I18n.t("timetable.plan.precheck.action"));

    TimetablePlanPrecheckDialog(TimeTableServiceApi timetableService, String schoolYear) {
        this.timetableService = timetableService;
        this.schoolYear = schoolYear;
        setHeaderTitle(I18n.t("timetable.plan.precheck.title"));
        setWidth("min(1100px, 96vw)");
        issues.setPadding(false);
        issues.setSpacing(true);
        checks.setHeight("360px");
        checks.setVisible(false);
        requestSummary.setVisible(false);
        checks.addColumn(row -> I18n.t(row.labelKey()))
                .setHeader(I18n.t("timetable.plan.precheck.table.check"));
        checks.addColumn(row -> I18n.t("timetable.plan.precheck.status."
                        + Objects.toString(row.severity(), "warning").toLowerCase(Locale.ROOT)))
                .setHeader(I18n.t("timetable.plan.precheck.table.status"));
        checks.addColumn(row -> translate(row.scope()))
                .setHeader(I18n.t("timetable.plan.precheck.table.scope"));
        checks.addColumn(row -> formatMinutes(row.requiredMinutes()))
                .setHeader(I18n.t("timetable.plan.precheck.table.required"));
        checks.addColumn(row -> formatMinutes(row.availableMinutes()))
                .setHeader(I18n.t("timetable.plan.precheck.table.available"));
        checks.addColumn(row -> formatGap(row.requiredMinutes(), row.availableMinutes()))
                .setHeader(I18n.t("timetable.plan.precheck.table.gap"));
        checks.addColumn(row -> translate(StringUtils.hasText(row.fixHint())
                        ? row.fixHint() : row.detailKey()))
                .setHeader(I18n.t("timetable.plan.precheck.table.action"));
        requestSummary.addColumn(row -> I18n.t(row.labelKey()))
                .setHeader(I18n.t("timetable.plan.precheck.summary.field"));
        requestSummary.addColumn(SummaryRow::value)
                .setHeader(I18n.t("timetable.plan.precheck.summary.value"));
        checkButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        checkButton.addClickListener(event -> check());
        Button close = new Button(I18n.t("timetable.plan.compare.close"), event -> close());
        add(new VerticalLayout(
                new Paragraph(I18n.t("timetable.plan.precheck.description")),
                status,
                checksTitle,
                checks,
                requestSummaryTitle,
                requestSummary,
                new Paragraph(I18n.t("timetable.plan.precheck.availability.default")),
                new Paragraph(I18n.t("timetable.plan.precheck.capacity.disclaimer")),
                issues));
        getFooter().add(new HorizontalLayout(close, checkButton));
    }

    private void check() {
        UI ui = getUI().orElse(null);
        if (ui == null) {
            return;
        }
        checkButton.setEnabled(false);
        status.setText(I18n.t("timetable.plan.precheck.loading"));
        issues.removeAll();
        checks.setItems(List.of());
        requestSummary.setItems(List.of());
        checks.setVisible(false);
        requestSummary.setVisible(false);
        checksTitle.setVisible(false);
        requestSummaryTitle.setVisible(false);
        TimeTablePlanGenerationRequestDto request =
                new TimeTablePlanGenerationRequestDto(schoolYear, null, UUID.randomUUID().toString());
        ContextAwareAsync.supplyAsync(() -> timetableService.precheckPlan(request))
                .whenComplete((report, failure) -> ui.access(() -> {
                    checkButton.setEnabled(true);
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
        checks.setItems(report.checks());
        checksTitle.setVisible(!report.checks().isEmpty());
        checks.setVisible(!report.checks().isEmpty());
        boolean showSummary = report.valid() && report.requestSummary() != null;
        requestSummary.setItems(showSummary ? summaryRows(report.requestSummary()) : List.of());
        requestSummaryTitle.setVisible(showSummary);
        requestSummary.setVisible(showSummary);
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
        rows.add(row("maxTime", I18n.t("timetable.plan.precheck.summary.seconds", summary.maxTimeSeconds())));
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

    private static String formatGap(Long required, Long available) {
        if (required == null || available == null) {
            return I18n.t("timetable.plan.precheck.summary.notCalculated");
        }
        return formatMinutes(Math.max(0, required - available));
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

    private record SummaryRow(String labelKey, String value) {
    }
}
