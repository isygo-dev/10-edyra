package eu.isygoit.ui.edyra.studio.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class StudioReportsStats extends AbstractStatSection {

    private StatCard reportsGeneratedCard;
    private StatCard performanceIndexCard;
    private StatCard classRankingCard;

    public StudioReportsStats() {
        super("edyra.studio.stats.section.reports");

        reportsGeneratedCard = addCard(VaadinIcon.FILE_TREE, StatCard.Variant.NEUTRAL,
                "edyra.studio.stats.reports.generated", "edyra.studio.stats.reports.generated.tooltip");
        performanceIndexCard = addCard(VaadinIcon.CHART_LINE, StatCard.Variant.PRIMARY,
                "edyra.studio.stats.performance.index", "edyra.studio.stats.performance.index.tooltip");
        classRankingCard = addCard(VaadinIcon.TROPHY, StatCard.Variant.SUCCESS,
                "edyra.studio.stats.class.ranking", "edyra.studio.stats.class.ranking.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(reportsGeneratedCard, String.valueOf(2 + random.nextInt(5)));
        setCardTrend(reportsGeneratedCard, "+1", StatCard.Trend.UP);

        setCardValue(performanceIndexCard, String.format("%.2f", 0.75 + random.nextDouble() * 0.2));
        setCardTrend(performanceIndexCard, "+0.05", StatCard.Trend.UP);

        setCardValue(classRankingCard, "#" + (1 + random.nextInt(5)));
        setCardTrend(classRankingCard, "+2", StatCard.Trend.UP);
    }
}