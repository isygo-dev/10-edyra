package eu.isygoit.ui.edyra.radar.views.dashboard;

import com.vaadin.flow.component.UI;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;

public class EdyraRadarStatisticsPanel extends AbstractStatisticsPanel {

    private EdyraRadarRiskStats riskStats;
    private EdyraRadarTrendStats trendStats;
    private EdyraRadarCohortStats cohortStats;
    private EdyraRadarActionStats actionStats;

    public EdyraRadarStatisticsPanel(UI ui) {
        super(ui);
    }

    @Override
    protected String getTitleKey() {
        return "edyra.radar.stats.title";
    }

    @Override
    protected void buildSections() {
        riskStats = new EdyraRadarRiskStats();
        trendStats = new EdyraRadarTrendStats();
        cohortStats = new EdyraRadarCohortStats();
        actionStats = new EdyraRadarActionStats();

        add(riskStats, trendStats, cohortStats, actionStats);
    }

    @Override
    protected void doLoadStatistics() {
        riskStats.loadStatistics();
        trendStats.loadStatistics();
        cohortStats.loadStatistics();
        actionStats.loadStatistics();
    }
}