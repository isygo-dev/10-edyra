package eu.isygoit.ui.edyra.studio.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class StudioTeachingStats extends AbstractStatSection {

    private StatCard assignmentsToCorrectCard;
    private StatCard examsToGradeCard;
    private StatCard lessonsPlannedCard;
    private StatCard averageGradeCard;

    public StudioTeachingStats() {
        super("edyra.studio.stats.section.teaching");

        assignmentsToCorrectCard = addCard(VaadinIcon.TASKS, StatCard.Variant.WARNING,
                "edyra.studio.stats.assignments.to.correct", "edyra.studio.stats.assignments.to.correct.tooltip");
        examsToGradeCard = addCard(VaadinIcon.DIPLOMA, StatCard.Variant.PRIMARY,
                "edyra.studio.stats.exams.to.grade", "edyra.studio.stats.exams.to.grade.tooltip");
        lessonsPlannedCard = addCard(VaadinIcon.PENCIL, StatCard.Variant.SUCCESS,
                "edyra.studio.stats.lessons.planned", "edyra.studio.stats.lessons.planned.tooltip");
        averageGradeCard = addCard(VaadinIcon.CHART, StatCard.Variant.PRIMARY,
                "edyra.studio.stats.average.grade", "edyra.studio.stats.average.grade.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(assignmentsToCorrectCard, String.valueOf(5 + random.nextInt(10)));
        setCardTrend(assignmentsToCorrectCard, "-2", StatCard.Trend.DOWN);

        setCardValue(examsToGradeCard, String.valueOf(2 + random.nextInt(4)));
        setCardTrend(examsToGradeCard, "+1", StatCard.Trend.UP);

        setCardValue(lessonsPlannedCard, String.valueOf(8 + random.nextInt(10)));
        setCardTrend(lessonsPlannedCard, "+2", StatCard.Trend.UP);

        setCardValue(averageGradeCard, String.format("%.1f/20", 13.0 + random.nextDouble() * 4.0));
        setCardTrend(averageGradeCard, "+0.3", StatCard.Trend.UP);
    }
}