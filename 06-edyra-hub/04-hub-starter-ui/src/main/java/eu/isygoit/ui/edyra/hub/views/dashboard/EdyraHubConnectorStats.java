package eu.isygoit.ui.edyra.hub.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraHubConnectorStats extends AbstractStatSection {

    private StatCard totalConnectorsCard;
    private StatCard activeConnectorsCard;
    private StatCard failedConnectorsCard;
    private StatCard connectorsByTypeCard;

    public EdyraHubConnectorStats() {
        super("edyra.hub.stats.section.connectors");

        totalConnectorsCard = addCard(VaadinIcon.PLUG, StatCard.Variant.PRIMARY,
                "edyra.hub.stats.total.connectors", "edyra.hub.stats.total.connectors.tooltip");
        activeConnectorsCard = addCard(VaadinIcon.CHECK, StatCard.Variant.SUCCESS,
                "edyra.hub.stats.active.connectors", "edyra.hub.stats.active.connectors.tooltip");
        failedConnectorsCard = addCard(VaadinIcon.WARNING, StatCard.Variant.WARNING,
                "edyra.hub.stats.failed.connectors", "edyra.hub.stats.failed.connectors.tooltip");
        connectorsByTypeCard = addCard(VaadinIcon.TASKS, StatCard.Variant.PRIMARY,
                "edyra.hub.stats.connectors.by.type", "edyra.hub.stats.connectors.by.type.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(totalConnectorsCard, String.valueOf(12 + random.nextInt(8)));
        setCardTrend(totalConnectorsCard, "+2", StatCard.Trend.UP);

        setCardValue(activeConnectorsCard, String.valueOf(8 + random.nextInt(5)));
        setCardTrend(activeConnectorsCard, "+1", StatCard.Trend.UP);

        setCardValue(failedConnectorsCard, String.valueOf(1 + random.nextInt(3)));
        setCardTrend(failedConnectorsCard, "-1", StatCard.Trend.DOWN);

        setCardValue(connectorsByTypeCard, String.valueOf(5 + random.nextInt(3)));
        setCardTrend(connectorsByTypeCard, "0", StatCard.Trend.NONE);
    }
}