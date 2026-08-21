package eu.isygoit.ui.edyra.hub.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraHubSyncStats extends AbstractStatSection {

    private StatCard syncSuccessCard;
    private StatCard syncFailedCard;
    private StatCard syncTotalCard;
    private StatCard avgSyncTimeCard;

    public EdyraHubSyncStats() {
        super("edyra.hub.stats.section.sync");

        syncSuccessCard = addCard(VaadinIcon.CHECK, StatCard.Variant.SUCCESS,
                "edyra.hub.stats.sync.success", "edyra.hub.stats.sync.success.tooltip");
        syncFailedCard = addCard(VaadinIcon.EXCLAMATION, StatCard.Variant.WARNING,
                "edyra.hub.stats.sync.failed", "edyra.hub.stats.sync.failed.tooltip");
        syncTotalCard = addCard(VaadinIcon.ARROW_CIRCLE_DOWN_O, StatCard.Variant.PRIMARY,
                "edyra.hub.stats.sync.total", "edyra.hub.stats.sync.total.tooltip");
        avgSyncTimeCard = addCard(VaadinIcon.CLOCK, StatCard.Variant.PRIMARY,
                "edyra.hub.stats.sync.avg.time", "edyra.hub.stats.sync.avg.time.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(syncSuccessCard, String.format("%d%%", 95 + random.nextInt(5)));
        setCardTrend(syncSuccessCard, "+1%", StatCard.Trend.UP);

        setCardValue(syncFailedCard, String.valueOf(2 + random.nextInt(5)));
        setCardTrend(syncFailedCard, "-1", StatCard.Trend.DOWN);

        setCardValue(syncTotalCard, String.valueOf(500 + random.nextInt(300)));
        setCardTrend(syncTotalCard, "+10%", StatCard.Trend.UP);

        setCardValue(avgSyncTimeCard, String.format("%.1f s", 2.0 + random.nextDouble() * 3.0));
        setCardTrend(avgSyncTimeCard, "-0.5 s", StatCard.Trend.DOWN);
    }
}