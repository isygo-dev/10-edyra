package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraPilotPerformanceStats extends AbstractStatSection {

    private StatCard avgGradeCard;
    private StatCard successRateCard;
    private StatCard projectsCard;
    private StatCard kpiCard;

    public EdyraPilotPerformanceStats() {
        super("edyra.pilot.stats.section.performance");

        avgGradeCard = addCard(VaadinIcon.CHART, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.avg.grade", "edyra.pilot.stats.avg.grade.tooltip");
        successRateCard = addCard(VaadinIcon.CHART_LINE, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.success.rate", "edyra.pilot.stats.success.rate.tooltip");
        projectsCard = addCard(VaadinIcon.ROCKET, StatCard.Variant.WARNING,
                "edyra.pilot.stats.projects", "edyra.pilot.stats.projects.tooltip");
        kpiCard = addCard(VaadinIcon.CALC, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.kpi", "edyra.pilot.stats.kpi.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(avgGradeCard, String.format("%.1f/20", 13.0 + random.nextDouble() * 3.0));
        setCardTrend(avgGradeCard, "+0.3", StatCard.Trend.UP);

        setCardValue(successRateCard, String.format("%d%%", 78 + random.nextInt(15)));
        setCardTrend(successRateCard, "+2%", StatCard.Trend.UP);

        setCardValue(projectsCard, String.valueOf(8 + random.nextInt(8)));
        setCardTrend(projectsCard, "+2", StatCard.Trend.UP);

        setCardValue(kpiCard, String.valueOf(12 + random.nextInt(8)));
        setCardTrend(kpiCard, "+1", StatCard.Trend.UP);
    }
}