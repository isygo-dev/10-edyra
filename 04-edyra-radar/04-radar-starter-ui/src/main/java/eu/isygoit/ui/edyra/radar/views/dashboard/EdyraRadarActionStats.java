package eu.isygoit.ui.edyra.radar.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraRadarActionStats extends AbstractStatSection {

    private StatCard recommendationsCard;
    private StatCard actionPlansCard;
    private StatCard interventionsCard;
    private StatCard resolvedCasesCard;

    public EdyraRadarActionStats() {
        super("edyra.radar.stats.section.actions");

        recommendationsCard = addCard(VaadinIcon.LIGHTBULB, StatCard.Variant.PRIMARY,
                "edyra.radar.stats.recommendations", "edyra.radar.stats.recommendations.tooltip");
        actionPlansCard = addCard(VaadinIcon.ROCKET, StatCard.Variant.SUCCESS,
                "edyra.radar.stats.action.plans", "edyra.radar.stats.action.plans.tooltip");
        interventionsCard = addCard(VaadinIcon.TASKS, StatCard.Variant.WARNING,
                "edyra.radar.stats.interventions", "edyra.radar.stats.interventions.tooltip");
        resolvedCasesCard = addCard(VaadinIcon.CHECK, StatCard.Variant.SUCCESS,
                "edyra.radar.stats.resolved.cases", "edyra.radar.stats.resolved.cases.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(recommendationsCard, String.valueOf(12 + random.nextInt(10)));
        setCardTrend(recommendationsCard, "+3", StatCard.Trend.UP);

        setCardValue(actionPlansCard, String.valueOf(8 + random.nextInt(6)));
        setCardTrend(actionPlansCard, "+2", StatCard.Trend.UP);

        setCardValue(interventionsCard, String.valueOf(15 + random.nextInt(12)));
        setCardTrend(interventionsCard, "-1", StatCard.Trend.DOWN);

        setCardValue(resolvedCasesCard, String.valueOf(20 + random.nextInt(15)));
        setCardTrend(resolvedCasesCard, "+5", StatCard.Trend.UP);
    }
}