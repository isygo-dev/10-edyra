package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.i18n.I18n;

import java.text.NumberFormat;
import java.util.Locale;

public class EdyraPilotWelcomePanel extends HorizontalLayout {

    private final DashboardStatsServiceApi dashboardStatsService;
    private final Span studentsValue = new Span();
    private final Span followUpsValue = new Span();
    private final Span attendanceValue = new Span();
    private final ProgressBar attendanceProgress = new ProgressBar(0, 100);

    public EdyraPilotWelcomePanel(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setWidthFull();
        setSpacing(false);
        setAlignItems(FlexComponent.Alignment.STRETCH);
        addClassName("edyra-dashboard-welcome");
        addClassName("dashboard-welcome");
        EdyraPilotDashboardStyles.applySurface(this);
        this.addClassName("edyra-dashboard-welcome-panel-this-60e4bc7");

        VerticalLayout welcomeCopy = new VerticalLayout();
        welcomeCopy.addClassName("edyra-dashboard-welcome__copy");
        welcomeCopy.setPadding(false);
        welcomeCopy.setSpacing(false);
        welcomeCopy.addClassName("edyra-dashboard-welcome-panel-welcome-copy-bcae089");
        H2 title = new H2(I18n.t("edyra.pilot.dashboard.welcome.title"));
        title.addClassName("edyra-dashboard-welcome-panel-title-af92f08");
        title.addClassName("dashboard-welcome__title");
        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.welcome.subtitle"));
        subtitle.addClassName("edyra-dashboard-welcome-panel-subtitle-5018f25");
        subtitle.addClassName("dashboard-welcome__subtitle");
        welcomeCopy.add(title, subtitle);

        HorizontalLayout highlights = new HorizontalLayout(
                buildMetric(I18n.t("edyra.pilot.dashboard.welcome.students"), studentsValue),
                buildMetric(I18n.t("edyra.pilot.dashboard.welcome.followups"), followUpsValue),
                buildAttendanceMetric());
        highlights.addClassName("edyra-dashboard-welcome__highlights");
        highlights.setSpacing(false);
        highlights.setAlignItems(FlexComponent.Alignment.STRETCH);
        highlights.addClassName("edyra-dashboard-welcome-panel-highlights-8e85398");

        add(welcomeCopy, highlights);
    }

    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getWelcomeStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        studentsValue.setText(NumberFormat.getIntegerInstance(Locale.getDefault()).format(stats.getTotalStudents()));
        followUpsValue.setText(NumberFormat.getIntegerInstance(Locale.getDefault()).format(stats.getPendingTasks()));
        attendanceValue.setText(String.format(Locale.getDefault(), "%.1f%%", stats.getAttendanceRate()));
        attendanceProgress.setValue(Math.max(0, Math.min(100, stats.getAttendanceRate())));
    }

    private VerticalLayout buildMetric(String label, Span value) {
        VerticalLayout metric = new VerticalLayout();
        metric.addClassName("edyra-dashboard-welcome__metric");
        metric.addClassName("dashboard-metric");
        metric.setPadding(false);
        metric.setSpacing(false);
        metric.addClassName("edyra-dashboard-welcome-panel-metric-f4787ef");
        Span caption = new Span(label);
        caption.addClassName("edyra-dashboard-welcome-panel-caption-93e325f");
        caption.addClassName("dashboard-metric__label");
        value.addClassName("edyra-dashboard-welcome-panel-value-6e3b976");
        value.addClassName("dashboard-metric__value");
        metric.add(caption, value);
        return metric;
    }

    private VerticalLayout buildAttendanceMetric() {
        VerticalLayout metric = buildMetric(I18n.t("edyra.pilot.dashboard.welcome.attendance"), attendanceValue);
        metric.addClassName("dashboard-metric--attendance");
        attendanceProgress.setWidthFull();
        attendanceProgress.getElement().setAttribute("theme", "primary");
        attendanceProgress.getElement().setAttribute("aria-label",
                I18n.t("edyra.pilot.dashboard.welcome.attendance"));
        attendanceProgress.addClassName("dashboard-attendance-progress");
        metric.add(attendanceProgress);
        return metric;
    }
}
