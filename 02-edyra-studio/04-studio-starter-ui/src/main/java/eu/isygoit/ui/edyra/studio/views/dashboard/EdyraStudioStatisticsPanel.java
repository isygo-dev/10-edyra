package eu.isygoit.ui.edyra.studio.views.dashboard;

import com.vaadin.flow.component.UI;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;

public class EdyraStudioStatisticsPanel extends AbstractStatisticsPanel {

    private StudioOverviewStats overviewStats;
    private StudioTeachingStats teachingStats;
    private StudioStudentsStats studentsStats;
    private StudioReportsStats reportsStats;

    public EdyraStudioStatisticsPanel(UI ui) {
        super(ui);
    }

    @Override
    protected String getTitleKey() {
        return "edyra.studio.stats.title";
    }

    @Override
    protected void buildSections() {
        overviewStats = new StudioOverviewStats();
        teachingStats = new StudioTeachingStats();
        studentsStats = new StudioStudentsStats();
        reportsStats = new StudioReportsStats();

        add(overviewStats, teachingStats, studentsStats, reportsStats);
    }

    @Override
    protected void doLoadStatistics() {
        overviewStats.loadStatistics();
        teachingStats.loadStatistics();
        studentsStats.loadStatistics();
        reportsStats.loadStatistics();
    }
}