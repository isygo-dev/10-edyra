package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.UI;
import eu.isygoit.edyra.mock.mock.DashboardStatsMockService;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;

/**
 * Main statistics panel for EDYRA PILOT dashboard.
 * Aggregates all statistics sections: overview, academic, resources, performance, communication.
 */
public class EdyraPilotStatisticsPanel extends AbstractStatisticsPanel {

    private EdyraPilotOverviewStats overviewStats;
    private EdyraPilotAcademicStats academicStats;
    private EdyraPilotResourceStats resourceStats;
    private EdyraPilotPerformanceStats performanceStats;
    private EdyraPilotCommunicationStats communicationStats;

    public EdyraPilotStatisticsPanel(UI ui, DashboardStatsMockService dashboardStatsService) {
        super(ui);
        // Initialize all sections with the dashboard service
        overviewStats = new EdyraPilotOverviewStats(dashboardStatsService);
        academicStats = new EdyraPilotAcademicStats(dashboardStatsService);
        resourceStats = new EdyraPilotResourceStats(dashboardStatsService);
        performanceStats = new EdyraPilotPerformanceStats(dashboardStatsService);
        communicationStats = new EdyraPilotCommunicationStats();

        // Add all sections to the panel
        add(overviewStats, academicStats, resourceStats, performanceStats, communicationStats);
    }

    @Override
    protected String getTitleKey() {
        return "edyra.pilot.stats.title";
    }

    @Override
    protected void buildSections() {
    }

    @Override
    protected void doLoadStatistics() {
        // Load all sections asynchronously
        overviewStats.loadStatistics();
        academicStats.loadStatistics();
        resourceStats.loadStatistics();
        performanceStats.loadStatistics();
        communicationStats.loadStatistics();
    }
}