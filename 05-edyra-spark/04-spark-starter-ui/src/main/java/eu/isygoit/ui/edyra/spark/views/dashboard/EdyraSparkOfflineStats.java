package eu.isygoit.ui.edyra.spark.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

/**
 * Section Hors-ligne & synchronisation pour le tableau de bord SPARK.
 * Présente les statistiques d'utilisation hors-ligne.
 */
public class EdyraSparkOfflineStats extends AbstractStatSection {

    private StatCard offlineAccessCard;
    private StatCard syncSuccessCard;
    private StatCard syncConflictsCard;
    private StatCard avgSyncTimeCard;

    public EdyraSparkOfflineStats() {
        super("edyra.spark.stats.section.offline");

        offlineAccessCard = addCard(VaadinIcon.CLOUD, StatCard.Variant.PRIMARY,
                "edyra.spark.stats.offline.access", "edyra.spark.stats.offline.access.tooltip");
        syncSuccessCard = addCard(VaadinIcon.CHECK, StatCard.Variant.SUCCESS,
                "edyra.spark.stats.sync.success", "edyra.spark.stats.sync.success.tooltip");
        syncConflictsCard = addCard(VaadinIcon.EXCLAMATION, StatCard.Variant.WARNING,
                "edyra.spark.stats.sync.conflicts", "edyra.spark.stats.sync.conflicts.tooltip");
        avgSyncTimeCard = addCard(VaadinIcon.CLOCK, StatCard.Variant.PRIMARY,
                "edyra.spark.stats.avg.sync.time", "edyra.spark.stats.avg.sync.time.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(offlineAccessCard, String.valueOf(150 + random.nextInt(100)));
        setCardTrend(offlineAccessCard, "+20%", StatCard.Trend.UP);

        setCardValue(syncSuccessCard, String.format("%d%%", 95 + random.nextInt(5)));
        setCardTrend(syncSuccessCard, "+1%", StatCard.Trend.UP);

        setCardValue(syncConflictsCard, String.valueOf(3 + random.nextInt(5)));
        setCardTrend(syncConflictsCard, "-2", StatCard.Trend.DOWN);

        setCardValue(avgSyncTimeCard, String.format("%.1f s", 2.0 + random.nextDouble() * 3.0));
        setCardTrend(avgSyncTimeCard, "-0.5 s", StatCard.Trend.DOWN);
    }
}