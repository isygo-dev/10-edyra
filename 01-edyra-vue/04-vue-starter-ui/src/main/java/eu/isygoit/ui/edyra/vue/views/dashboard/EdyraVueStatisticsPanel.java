package eu.isygoit.ui.edyra.vue.views.dashboard;

import com.vaadin.flow.component.UI;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;

/**
 * Panneau de statistiques pour EDYRA VUE.
 * Composé de 4 sections : Aperçu, Suivi scolaire, Communication & Vie scolaire, Ressources.
 */
public class EdyraVueStatisticsPanel extends AbstractStatisticsPanel {

    private OverviewStats overviewStats;
    private TrackingStats trackingStats;
    private CommunicationLifeStats communicationLifeStats;
    private ResourcesStats resourcesStats;

    public EdyraVueStatisticsPanel(UI ui) {
        super(ui);
    }

    @Override
    protected String getTitleKey() {
        return "edyra.vue.stats.title";
    }

    @Override
    protected void buildSections() {
        overviewStats = new OverviewStats();
        trackingStats = new TrackingStats();
        communicationLifeStats = new CommunicationLifeStats();
        resourcesStats = new ResourcesStats();

        add(overviewStats, trackingStats, communicationLifeStats, resourcesStats);
    }

    @Override
    protected void doLoadStatistics() {
        overviewStats.loadStatistics();
        trackingStats.loadStatistics();
        communicationLifeStats.loadStatistics();
        resourcesStats.loadStatistics();
    }
}