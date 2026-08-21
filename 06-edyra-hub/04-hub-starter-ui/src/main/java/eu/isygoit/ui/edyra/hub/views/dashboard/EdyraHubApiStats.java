package eu.isygoit.ui.edyra.hub.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraHubApiStats extends AbstractStatSection {

    private StatCard apiRequestsCard;
    private StatCard apiErrorsCard;
    private StatCard webhooksCard;
    private StatCard apiKeysCard;

    public EdyraHubApiStats() {
        super("edyra.hub.stats.section.api");

        apiRequestsCard = addCard(VaadinIcon.CLOUD, StatCard.Variant.PRIMARY,
                "edyra.hub.stats.api.requests", "edyra.hub.stats.api.requests.tooltip");
        apiErrorsCard = addCard(VaadinIcon.WARNING, StatCard.Variant.WARNING,
                "edyra.hub.stats.api.errors", "edyra.hub.stats.api.errors.tooltip");
        webhooksCard = addCard(VaadinIcon.LINK, StatCard.Variant.SUCCESS,
                "edyra.hub.stats.webhooks", "edyra.hub.stats.webhooks.tooltip");
        apiKeysCard = addCard(VaadinIcon.KEY, StatCard.Variant.PRIMARY,
                "edyra.hub.stats.api.keys", "edyra.hub.stats.api.keys.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(apiRequestsCard, String.valueOf(1500 + random.nextInt(1000)));
        setCardTrend(apiRequestsCard, "+15%", StatCard.Trend.UP);

        setCardValue(apiErrorsCard, String.valueOf(5 + random.nextInt(10)));
        setCardTrend(apiErrorsCard, "-2", StatCard.Trend.DOWN);

        setCardValue(webhooksCard, String.valueOf(8 + random.nextInt(5)));
        setCardTrend(webhooksCard, "+2", StatCard.Trend.UP);

        setCardValue(apiKeysCard, String.valueOf(10 + random.nextInt(8)));
        setCardTrend(apiKeysCard, "+1", StatCard.Trend.UP);
    }
}