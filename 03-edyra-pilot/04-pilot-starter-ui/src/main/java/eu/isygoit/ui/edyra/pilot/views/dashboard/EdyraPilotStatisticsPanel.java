package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.UI;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;

public class EdyraPilotStatisticsPanel extends AbstractStatisticsPanel {

    private EdyraPilotOverviewStats overviewStats;
    private EdyraPilotAcademicStats academicStats;
    private EdyraPilotResourceStats resourceStats;
    private EdyraPilotPerformanceStats performanceStats;
    private EdyraPilotCommunicationStats communicationStats;

    public EdyraPilotStatisticsPanel(UI ui) {
        super(ui);
    }

    @Override
    protected String getTitleKey() {
        return "edyra.pilot.stats.title";
    }

    @Override
    protected void buildSections() {
        overviewStats = new EdyraPilotOverviewStats();
        academicStats = new EdyraPilotAcademicStats();
        resourceStats = new EdyraPilotResourceStats();
        performanceStats = new EdyraPilotPerformanceStats();
        communicationStats = new EdyraPilotCommunicationStats();

        add(overviewStats, academicStats, resourceStats, performanceStats, communicationStats);
    }

    @Override
    protected void doLoadStatistics() {
        overviewStats.loadStatistics();
        academicStats.loadStatistics();
        resourceStats.loadStatistics();
        performanceStats.loadStatistics();
        communicationStats.loadStatistics();
    }
}