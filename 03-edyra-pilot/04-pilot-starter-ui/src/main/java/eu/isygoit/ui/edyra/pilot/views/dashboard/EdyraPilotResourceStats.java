package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.edyra.mock.mock.DashboardStatsMockService;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.text.DecimalFormat;

/**
 * Resources and staff statistics section.
 * Displays: budget, staff, resources, compliance.
 */
public class EdyraPilotResourceStats extends AbstractStatSection {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.0");

    private final DashboardStatsMockService dashboardStatsService;

    private StatCard budgetCard;
    private StatCard staffCard;
    private StatCard resourcesCard;
    private StatCard complianceCard;

    public EdyraPilotResourceStats(DashboardStatsMockService dashboardStatsService) {
        super("edyra.pilot.stats.section.resources");
        this.dashboardStatsService = dashboardStatsService;

        budgetCard = addCard(VaadinIcon.MONEY, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.budget", null);
        staffCard = addCard(VaadinIcon.USERS, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.staff", null);
        resourcesCard = addCard(VaadinIcon.CUBE, StatCard.Variant.WARNING,
                "edyra.pilot.stats.resources", null);
        complianceCard = addCard(VaadinIcon.SHIELD, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.compliance", null);
    }

    @Override
    public void loadStatistics() {
        DashboardStatsDto stats = dashboardStatsService.getDashboardStats();

        // Budget in millions
        double budgetMillions = 2.8 + 0.5; // 3.3M
        setCardValue(budgetCard, String.format("%.1f M€", budgetMillions));
        setCardTrend(budgetCard, "+3%", StatCard.Trend.UP);

        // Staff = teachers + administrative
        long staff = stats.getTotalTeachers() + 35; // 120
        setCardValue(staffCard, DECIMAL_FORMAT.format(staff));
        setCardTrend(staffCard, "+2", StatCard.Trend.UP);

        // Resources (material resources)
        long resources = 180;
        setCardValue(resourcesCard, DECIMAL_FORMAT.format(resources));
        setCardTrend(resourcesCard, "+5", StatCard.Trend.UP);

        // Compliance rate
        double complianceRate = 95.0;
        setCardValue(complianceCard, String.format("%.1f%%", complianceRate));
        setCardTrend(complianceCard, "+1%", StatCard.Trend.UP);
    }
}