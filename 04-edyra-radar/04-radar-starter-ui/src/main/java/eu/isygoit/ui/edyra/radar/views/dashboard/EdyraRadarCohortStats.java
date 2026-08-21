package eu.isygoit.ui.edyra.radar.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraRadarCohortStats extends AbstractStatSection {

    private StatCard totalCohortsCard;
    private StatCard atRiskCohortsCard;
    private StatCard highPerformingCohortsCard;
    private StatCard underperformingCohortsCard;

    public EdyraRadarCohortStats() {
        super("edyra.radar.stats.section.cohorts");

        totalCohortsCard = addCard(VaadinIcon.GROUP, StatCard.Variant.PRIMARY,
                "edyra.radar.stats.total.cohorts", "edyra.radar.stats.total.cohorts.tooltip");
        atRiskCohortsCard = addCard(VaadinIcon.WARNING, StatCard.Variant.WARNING,
                "edyra.radar.stats.at.risk.cohorts", "edyra.radar.stats.at.risk.cohorts.tooltip");
        highPerformingCohortsCard = addCard(VaadinIcon.CHECK, StatCard.Variant.SUCCESS,
                "edyra.radar.stats.high.performing.cohorts", "edyra.radar.stats.high.performing.cohorts.tooltip");
        underperformingCohortsCard = addCard(VaadinIcon.EXCLAMATION, StatCard.Variant.PRIMARY,
                "edyra.radar.stats.underperforming.cohorts", "edyra.radar.stats.underperforming.cohorts.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(totalCohortsCard, String.valueOf(12 + random.nextInt(8)));
        setCardTrend(totalCohortsCard, "+1", StatCard.Trend.UP);

        setCardValue(atRiskCohortsCard, String.valueOf(3 + random.nextInt(4)));
        setCardTrend(atRiskCohortsCard, "-1", StatCard.Trend.DOWN);

        setCardValue(highPerformingCohortsCard, String.valueOf(5 + random.nextInt(4)));
        setCardTrend(highPerformingCohortsCard, "+2", StatCard.Trend.UP);

        setCardValue(underperformingCohortsCard, String.valueOf(2 + random.nextInt(3)));
        setCardTrend(underperformingCohortsCard, "0", StatCard.Trend.NONE);
    }
}