package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.edyra.mock.DashboardStatsMockService;
import eu.isygoit.i18n.I18n;

import java.text.NumberFormat;
import java.util.Locale;

public class EdyraPilotWelcomePanel extends HorizontalLayout {

    private final DashboardStatsMockService dashboardStatsService;
    private final Span studentsValue = new Span();
    private final Span followUpsValue = new Span();
    private final Span attendanceValue = new Span();
    private final ProgressBar attendanceProgress = new ProgressBar(0, 100);

    public EdyraPilotWelcomePanel(DashboardStatsMockService dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setWidthFull();
        setSpacing(false);
        setAlignItems(FlexComponent.Alignment.CENTER);
        addClassName("edyra-dashboard-welcome");
        EdyraPilotDashboardStyles.applySurface(this);
        this.addClassName("edyra-dashboard-welcome-panel-this-60e4bc7");

        VerticalLayout welcomeCopy = new VerticalLayout();
        welcomeCopy.addClassName("edyra-dashboard-welcome__copy");
        welcomeCopy.setPadding(false);
        welcomeCopy.setSpacing(false);
        welcomeCopy.addClassName("edyra-dashboard-welcome-panel-welcome-copy-bcae089");
        H2 title = new H2(I18n.t("edyra.pilot.dashboard.welcome.title"));
        title.addClassName("edyra-dashboard-welcome-panel-title-af92f08");
        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.welcome.subtitle"));
        subtitle.addClassName("edyra-dashboard-welcome-panel-subtitle-5018f25");
        welcomeCopy.add(title, subtitle);

        HorizontalLayout highlights = new HorizontalLayout(
                buildMetric(I18n.t("edyra.pilot.dashboard.welcome.students"), studentsValue),
                buildMetric(I18n.t("edyra.pilot.dashboard.welcome.followups"), followUpsValue),
                buildAttendanceMetric());
        highlights.addClassName("edyra-dashboard-welcome__highlights");
        highlights.setSpacing(true);
        highlights.setAlignItems(FlexComponent.Alignment.CENTER);
        highlights.addClassName("edyra-dashboard-welcome-panel-highlights-8e85398");

        add(welcomeCopy, highlights);
    }

    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getDashboardStats());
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
        metric.setPadding(false);
        metric.setSpacing(false);
        metric.addClassName("edyra-dashboard-welcome-panel-metric-f4787ef");
        Span caption = new Span(label);
        caption.addClassName("edyra-dashboard-welcome-panel-caption-93e325f");
        value.addClassName("edyra-dashboard-welcome-panel-value-6e3b976");
        metric.add(caption, value);
        return metric;
    }

    private VerticalLayout buildAttendanceMetric() {
        VerticalLayout metric = buildMetric(I18n.t("edyra.pilot.dashboard.welcome.attendance"), attendanceValue);
        attendanceProgress.setWidthFull();
        metric.add(attendanceProgress);
        return metric;
    }
}
