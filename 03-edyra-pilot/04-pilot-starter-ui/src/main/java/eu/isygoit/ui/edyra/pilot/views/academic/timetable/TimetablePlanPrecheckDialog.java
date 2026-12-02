package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.PlanIssue;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.data.TimetablePlanPrecheckDto;
import eu.isygoit.i18n.I18n;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.UUID;

@Slf4j
final class TimetablePlanPrecheckDialog extends Dialog {

    private final TimeTableServiceApi timetableService;
    private final String schoolYear;
    private final Paragraph status = new Paragraph();
    private final VerticalLayout issues = new VerticalLayout();
    private final Button checkButton = new Button(I18n.t("timetable.plan.precheck.action"));

    TimetablePlanPrecheckDialog(TimeTableServiceApi timetableService, String schoolYear) {
        this.timetableService = timetableService;
        this.schoolYear = schoolYear;
        setHeaderTitle(I18n.t("timetable.plan.precheck.title"));
        setWidth("min(760px, 95vw)");
        issues.setPadding(false);
        issues.setSpacing(true);
        checkButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        checkButton.addClickListener(event -> check());
        Button close = new Button(I18n.t("timetable.plan.compare.close"), event -> close());
        add(new VerticalLayout(new Paragraph(I18n.t("timetable.plan.precheck.description")), status, issues));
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
}
