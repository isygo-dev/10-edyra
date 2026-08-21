package eu.isygoit.ui.edyra.vue.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class TrackingStats extends AbstractStatSection {

    private StatCard averageGradeCard;
    private StatCard competenciesAcquiredCard;
    private StatCard assignmentsToDoCard;
    private StatCard examsUpcomingCard;

    public TrackingStats() {
        super("edyra.vue.stats.section.tracking");

        averageGradeCard = addCard(VaadinIcon.CHART, StatCard.Variant.PRIMARY,
                "edyra.vue.stats.average.grade", "edyra.vue.stats.average.grade.tooltip");
        competenciesAcquiredCard = addCard(VaadinIcon.DESKTOP, StatCard.Variant.SUCCESS,
                "edyra.vue.stats.competencies.acquired", "edyra.vue.stats.competencies.acquired.tooltip");
        assignmentsToDoCard = addCard(VaadinIcon.TASKS, StatCard.Variant.WARNING,
                "edyra.vue.stats.assignments.to.do", "edyra.vue.stats.assignments.to.do.tooltip");
        examsUpcomingCard = addCard(VaadinIcon.DIPLOMA, StatCard.Variant.PRIMARY,
                "edyra.vue.stats.exams.upcoming", "edyra.vue.stats.exams.upcoming.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(averageGradeCard, String.format("%.1f/20", 12.5 + random.nextDouble() * 4.5));
        setCardTrend(averageGradeCard, "+0.5", StatCard.Trend.UP);

        setCardValue(competenciesAcquiredCard, String.valueOf(65 + random.nextInt(25)) + "%");
        setCardTrend(competenciesAcquiredCard, "+8%", StatCard.Trend.UP);

        setCardValue(assignmentsToDoCard, String.valueOf(3 + random.nextInt(5)));
        setCardTrend(assignmentsToDoCard, "-1", StatCard.Trend.DOWN);

        setCardValue(examsUpcomingCard, String.valueOf(2 + random.nextInt(3)));
        setCardTrend(examsUpcomingCard, "+1", StatCard.Trend.UP);
    }
}