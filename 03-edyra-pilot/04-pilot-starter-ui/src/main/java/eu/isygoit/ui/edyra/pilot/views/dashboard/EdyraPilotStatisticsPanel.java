package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import eu.isygoit.edyra.mock.DashboardStatsMockService;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;

/**
 * Main dashboard panel combining KPI cards, charts, target comparisons, and operational lists.
 */
public class EdyraPilotStatisticsPanel extends AbstractStatisticsPanel {

    private EdyraPilotOverviewStats overviewStats;
    private EdyraPilotAcademicStats academicStats;
    private EdyraPilotResourceStats resourceStats;
    private EdyraPilotPerformanceStats performanceStats;
    private EdyraPilotCommunicationStats communicationStats;
    private EdyraPilotWelcomePanel welcomePanel;
    private EdyraPilotEnrollmentStatusChart enrollmentStatusChart;
    private EdyraPilotGeographicStats geographicStats;
    private EdyraPilotOperationalLists operationalLists;

    public EdyraPilotStatisticsPanel(UI ui, DashboardStatsMockService dashboardStatsService) {
        super(ui);
        // Initialize all sections with the dashboard service
        welcomePanel = new EdyraPilotWelcomePanel(dashboardStatsService);
        overviewStats = new EdyraPilotOverviewStats(dashboardStatsService);
        academicStats = new EdyraPilotAcademicStats(dashboardStatsService);
        enrollmentStatusChart = new EdyraPilotEnrollmentStatusChart(dashboardStatsService);
        geographicStats = new EdyraPilotGeographicStats(dashboardStatsService);
        resourceStats = new EdyraPilotResourceStats(dashboardStatsService);
        performanceStats = new EdyraPilotPerformanceStats(dashboardStatsService);
        communicationStats = new EdyraPilotCommunicationStats(dashboardStatsService);
        operationalLists = new EdyraPilotOperationalLists(dashboardStatsService);

        Div dashboardGrid = new Div();
        dashboardGrid.addClassName("edyra-dashboard-grid");

        welcomePanel.addClassName("edyra-dashboard-span-12");
        overviewStats.addClassName("edyra-dashboard-span-12");
        academicStats.addClassName("edyra-dashboard-span-7");
        enrollmentStatusChart.addClassName("edyra-dashboard-span-5");
        resourceStats.addClassName("edyra-dashboard-span-7");
        geographicStats.addClassName("edyra-dashboard-span-5");
        performanceStats.addClassName("edyra-dashboard-span-12");
        communicationStats.addClassName("edyra-dashboard-span-4");
        operationalLists.addClassName("edyra-dashboard-span-8");

        overviewStats.setWidthFull();
        academicStats.setWidthFull();
        enrollmentStatusChart.setWidthFull();
        resourceStats.setWidthFull();
        geographicStats.setWidthFull();
        performanceStats.setWidthFull();
        communicationStats.setWidthFull();
        operationalLists.setWidthFull();

        EdyraPilotDashboardStyles.applySurface(overviewStats);
        EdyraPilotDashboardStyles.applySurface(academicStats);
        EdyraPilotDashboardStyles.applySurface(resourceStats);
        EdyraPilotDashboardStyles.applySurface(performanceStats);
        EdyraPilotDashboardStyles.applySurface(communicationStats);
        getStyle().set("background-color", "#F7F8F9")
                .set("padding", "16px");

        dashboardGrid.add(welcomePanel, overviewStats, academicStats, enrollmentStatusChart,
                resourceStats, geographicStats, performanceStats, communicationStats, operationalLists);
        add(dashboardGrid);
    }

    @Override
    protected String getTitleKey() {
        return I18n.t("edyra.pilot.stats.title");
    }

    @Override
    protected void buildSections() {
    }

    @Override
    protected void doLoadStatistics() {
        // Load all dashboard sections.
        welcomePanel.loadStatistics();
        overviewStats.loadStatistics();
        academicStats.loadStatistics();
        enrollmentStatusChart.loadStatistics();
        geographicStats.loadStatistics();
        resourceStats.loadStatistics();
        performanceStats.loadStatistics();
        communicationStats.loadStatistics();
        operationalLists.loadStatistics();
    }
}