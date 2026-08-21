package eu.isygoit.ui.edyra.hub.views.dashboard;

import com.vaadin.flow.component.UI;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;

public class EdyraHubStatisticsPanel extends AbstractStatisticsPanel {

    private EdyraHubConnectorStats connectorStats;
    private EdyraHubSyncStats syncStats;
    private EdyraHubApiStats apiStats;
    private EdyraHubSecurityStats securityStats;

    public EdyraHubStatisticsPanel(UI ui) {
        super(ui);
    }

    @Override
    protected String getTitleKey() {
        return "edyra.hub.stats.title";
    }

    @Override
    protected void buildSections() {
        connectorStats = new EdyraHubConnectorStats();
        syncStats = new EdyraHubSyncStats();
        apiStats = new EdyraHubApiStats();
        securityStats = new EdyraHubSecurityStats();

        add(connectorStats, syncStats, apiStats, securityStats);
    }

    @Override
    protected void doLoadStatistics() {
        connectorStats.loadStatistics();
        syncStats.loadStatistics();
        apiStats.loadStatistics();
        securityStats.loadStatistics();
    }
}