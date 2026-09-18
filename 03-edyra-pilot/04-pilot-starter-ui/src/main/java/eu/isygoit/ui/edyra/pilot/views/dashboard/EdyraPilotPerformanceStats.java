package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.edyra.mock.mock.DashboardStatsMockService;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

/**
 * Performance statistics section.
 * Displays: average grade, success rate, projects, KPI.
 */
public class EdyraPilotPerformanceStats extends AbstractStatSection {

    private final DashboardStatsMockService dashboardStatsService;

    private StatCard avgGradeCard;
    private StatCard successRateCard;
    private StatCard projectsCard;
    private StatCard kpiCard;

    public EdyraPilotPerformanceStats(DashboardStatsMockService dashboardStatsService) {
        super("edyra.pilot.stats.section.performance");
        this.dashboardStatsService = dashboardStatsService;

        avgGradeCard = addCard(VaadinIcon.CHART, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.avg.grade", null);
        successRateCard = addCard(VaadinIcon.CHART_LINE, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.success.rate", null);
        projectsCard = addCard(VaadinIcon.ROCKET, StatCard.Variant.WARNING,
                "edyra.pilot.stats.projects", null);
        kpiCard = addCard(VaadinIcon.CALC, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.kpi", null);
    }

    @Override
    public void loadStatistics() {
        DashboardStatsDto stats = dashboardStatsService.getDashboardStats();

        // Average grade out of 20
        double avgGrade = 14.5;
        setCardValue(avgGradeCard, String.format("%.1f/20", avgGrade));
        setCardTrend(avgGradeCard, "+0.3", StatCard.Trend.UP);

        // Success rate
        setCardValue(successRateCard, String.format("%.1f%%", stats.getAverageSuccessRate()));
        setCardTrend(successRateCard, "+2%", StatCard.Trend.UP);

        // Projects count
        long projects = 12;
        setCardValue(projectsCard, String.valueOf(projects));
        setCardTrend(projectsCard, "+2", StatCard.Trend.UP);

        // Active KPI tracked
        long activeKpi = 18;
        setCardValue(kpiCard, String.valueOf(activeKpi));
        setCardTrend(kpiCard, "+1", StatCard.Trend.UP);
    }
}