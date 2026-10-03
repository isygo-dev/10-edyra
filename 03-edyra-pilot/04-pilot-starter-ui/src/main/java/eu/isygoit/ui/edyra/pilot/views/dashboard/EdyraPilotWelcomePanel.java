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
        getStyle()
                .set("border-left", "4px solid #0C66E4")
                .set("flex-wrap", "wrap");

        VerticalLayout welcomeCopy = new VerticalLayout();
        welcomeCopy.addClassName("edyra-dashboard-welcome__copy");
        welcomeCopy.setPadding(false);
        welcomeCopy.setSpacing(false);
        welcomeCopy.getStyle().set("flex", "1 1 260px").set("min-width", "0");
        H2 title = new H2(I18n.t("edyra.pilot.dashboard.welcome.title"));
        title.getStyle().set("margin", "0").set("color", "#172B4D");
        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.welcome.subtitle"));
        subtitle.getStyle().set("color", "#626F86");
        welcomeCopy.add(title, subtitle);

        HorizontalLayout highlights = new HorizontalLayout(
                buildMetric(I18n.t("edyra.pilot.dashboard.welcome.students"), studentsValue),
                buildMetric(I18n.t("edyra.pilot.dashboard.welcome.followups"), followUpsValue),
                buildAttendanceMetric());
        highlights.addClassName("edyra-dashboard-welcome__highlights");
        highlights.setSpacing(true);
        highlights.setAlignItems(FlexComponent.Alignment.CENTER);
        highlights.getStyle()
                .set("flex", "2 1 420px")
                .set("flex-wrap", "wrap")
                .set("min-width", "0");

        add(welcomeCopy, highlights);
    }

    public void loadStatistics() {
        DashboardStatsDto stats = dashboardStatsService.getDashboardStats();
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
        metric.getStyle().set("flex", "1 1 120px").set("min-width", "0");
        Span caption = new Span(label);
        caption.getStyle().set("font-size", "var(--lumo-font-size-xs)")
                .set("color", "var(--lumo-secondary-text-color)");
        value.getStyle().set("font-size", "var(--lumo-font-size-xl)")
                .set("font-weight", "700");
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
