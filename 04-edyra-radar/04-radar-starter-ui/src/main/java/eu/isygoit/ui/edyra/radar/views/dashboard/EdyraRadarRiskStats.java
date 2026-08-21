package eu.isygoit.ui.edyra.radar.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraRadarRiskStats extends AbstractStatSection {

    private StatCard activeAlertsCard;
    private StatCard highRiskStudentsCard;
    private StatCard mediumRiskStudentsCard;
    private StatCard atRiskClassesCard;

    public EdyraRadarRiskStats() {
        super("edyra.radar.stats.section.risks");

        activeAlertsCard = addCard(VaadinIcon.BELL, StatCard.Variant.PRIMARY,
                "edyra.radar.stats.active.alerts", "edyra.radar.stats.active.alerts.tooltip");
        highRiskStudentsCard = addCard(VaadinIcon.USER, StatCard.Variant.PRIMARY,
                "edyra.radar.stats.high.risk.students", "edyra.radar.stats.high.risk.students.tooltip");
        mediumRiskStudentsCard = addCard(VaadinIcon.USER, StatCard.Variant.WARNING,
                "edyra.radar.stats.medium.risk.students", "edyra.radar.stats.medium.risk.students.tooltip");
        atRiskClassesCard = addCard(VaadinIcon.BOOK, StatCard.Variant.PRIMARY,
                "edyra.radar.stats.at.risk.classes", "edyra.radar.stats.at.risk.classes.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(activeAlertsCard, String.valueOf(8 + random.nextInt(12)));
        setCardTrend(activeAlertsCard, "-2", StatCard.Trend.DOWN);

        setCardValue(highRiskStudentsCard, String.valueOf(5 + random.nextInt(8)));
        setCardTrend(highRiskStudentsCard, "+1", StatCard.Trend.UP);

        setCardValue(mediumRiskStudentsCard, String.valueOf(15 + random.nextInt(12)));
        setCardTrend(mediumRiskStudentsCard, "-3", StatCard.Trend.DOWN);

        setCardValue(atRiskClassesCard, String.valueOf(2 + random.nextInt(4)));
        setCardTrend(atRiskClassesCard, "0", StatCard.Trend.NONE);
    }
}