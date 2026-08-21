package eu.isygoit.ui.edyra.radar.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraRadarTrendStats extends AbstractStatSection {

    private StatCard dropoutTrendCard;
    private StatCard attendanceTrendCard;
    private StatCard gradeTrendCard;
    private StatCard engagementTrendCard;

    public EdyraRadarTrendStats() {
        super("edyra.radar.stats.section.trends");

        dropoutTrendCard = addCard(VaadinIcon.CHART_LINE, StatCard.Variant.PRIMARY,
                "edyra.radar.stats.dropout.trend", "edyra.radar.stats.dropout.trend.tooltip");
        attendanceTrendCard = addCard(VaadinIcon.CHECK_CIRCLE, StatCard.Variant.SUCCESS,
                "edyra.radar.stats.attendance.trend", "edyra.radar.stats.attendance.trend.tooltip");
        gradeTrendCard = addCard(VaadinIcon.CHART, StatCard.Variant.WARNING,
                "edyra.radar.stats.grade.trend", "edyra.radar.stats.grade.trend.tooltip");
        engagementTrendCard = addCard(VaadinIcon.TRENDING_UP, StatCard.Variant.PRIMARY,
                "edyra.radar.stats.engagement.trend", "edyra.radar.stats.engagement.trend.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(dropoutTrendCard, String.format("%+.1f%%", -1.5 + random.nextDouble() * 2.0));
        setCardTrend(dropoutTrendCard, "-1.5%", StatCard.Trend.DOWN);

        setCardValue(attendanceTrendCard, String.format("%+.1f%%", 0.5 + random.nextDouble() * 1.5));
        setCardTrend(attendanceTrendCard, "+0.8%", StatCard.Trend.UP);

        setCardValue(gradeTrendCard, String.format("%+.1f%%", -0.5 + random.nextDouble() * 2.0));
        setCardTrend(gradeTrendCard, "-0.3%", StatCard.Trend.DOWN);

        setCardValue(engagementTrendCard, String.format("%+.1f%%", 0.0 + random.nextDouble() * 2.5));
        setCardTrend(engagementTrendCard, "+1.2%", StatCard.Trend.UP);
    }
}