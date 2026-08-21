package eu.isygoit.ui.edyra.spark.views.dashboard;

import com.vaadin.flow.component.UI;
import eu.isygoit.ui.common.component.AbstractStatisticsPanel;

/**
 * Panneau de statistiques pour EDYRA SPARK.
 * Composé de 4 sections : Utilisation mobile, Notifications, Hors-ligne, Sécurité.
 */
public class EdyraSparkStatisticsPanel extends AbstractStatisticsPanel {

    private EdyraSparkUsageStats usageStats;
    private EdyraSparkNotificationStats notificationStats;
    private EdyraSparkOfflineStats offlineStats;
    private EdyraSparkSecurityStats securityStats;

    public EdyraSparkStatisticsPanel(UI ui) {
        super(ui);
    }

    @Override
    protected String getTitleKey() {
        return "edyra.spark.stats.title";
    }

    @Override
    protected void buildSections() {
        usageStats = new EdyraSparkUsageStats();
        notificationStats = new EdyraSparkNotificationStats();
        offlineStats = new EdyraSparkOfflineStats();
        securityStats = new EdyraSparkSecurityStats();

        add(usageStats, notificationStats, offlineStats, securityStats);
    }

    @Override
    protected void doLoadStatistics() {
        usageStats.loadStatistics();
        notificationStats.loadStatistics();
        offlineStats.loadStatistics();
        securityStats.loadStatistics();
    }
}