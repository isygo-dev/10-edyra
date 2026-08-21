package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraPilotResourceStats extends AbstractStatSection {

    private StatCard budgetCard;
    private StatCard staffCard;
    private StatCard resourcesCard;
    private StatCard complianceCard;

    public EdyraPilotResourceStats() {
        super("edyra.pilot.stats.section.resources");

        budgetCard = addCard(VaadinIcon.MONEY, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.budget", "edyra.pilot.stats.budget.tooltip");
        staffCard = addCard(VaadinIcon.USERS, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.staff", "edyra.pilot.stats.staff.tooltip");
        resourcesCard = addCard(VaadinIcon.CUBE, StatCard.Variant.WARNING,
                "edyra.pilot.stats.resources", "edyra.pilot.stats.resources.tooltip");
        complianceCard = addCard(VaadinIcon.SHIELD, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.compliance", "edyra.pilot.stats.compliance.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(budgetCard, String.format("%.1f M€", 1.2 + random.nextDouble() * 0.8));
        setCardTrend(budgetCard, "+3%", StatCard.Trend.UP);

        setCardValue(staffCard, String.valueOf(60 + random.nextInt(25)));
        setCardTrend(staffCard, "+2", StatCard.Trend.UP);

        setCardValue(resourcesCard, String.valueOf(120 + random.nextInt(50)));
        setCardTrend(resourcesCard, "+5", StatCard.Trend.UP);

        setCardValue(complianceCard, String.valueOf(95 + random.nextInt(5)) + "%");
        setCardTrend(complianceCard, "+1%", StatCard.Trend.UP);
    }
}