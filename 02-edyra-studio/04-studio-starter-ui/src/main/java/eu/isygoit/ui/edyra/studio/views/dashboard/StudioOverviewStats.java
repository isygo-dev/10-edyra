package eu.isygoit.ui.edyra.studio.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class StudioOverviewStats extends AbstractStatSection {

    private StatCard totalClassesCard;
    private StatCard totalStudentsCard;
    private StatCard totalSubjectsCard;
    private StatCard upcomingEventsCard;

    public StudioOverviewStats() {
        super("edyra.studio.stats.section.overview");

        totalClassesCard = addCard(VaadinIcon.BOOK, StatCard.Variant.PRIMARY,
                "edyra.studio.stats.total.classes", "edyra.studio.stats.total.classes.tooltip");
        totalStudentsCard = addCard(VaadinIcon.USER, StatCard.Variant.SUCCESS,
                "edyra.studio.stats.total.students", "edyra.studio.stats.total.students.tooltip");
        totalSubjectsCard = addCard(VaadinIcon.ABACUS, StatCard.Variant.WARNING,
                "edyra.studio.stats.total.subjects", "edyra.studio.stats.total.subjects.tooltip");
        upcomingEventsCard = addCard(VaadinIcon.CALENDAR, StatCard.Variant.PRIMARY,
                "edyra.studio.stats.upcoming.events", "edyra.studio.stats.upcoming.events.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(totalClassesCard, String.valueOf(5 + random.nextInt(8)));
        setCardTrend(totalClassesCard, "+1", StatCard.Trend.UP);

        setCardValue(totalStudentsCard, String.valueOf(80 + random.nextInt(40)));
        setCardTrend(totalStudentsCard, "+3%", StatCard.Trend.UP);

        setCardValue(totalSubjectsCard, String.valueOf(6 + random.nextInt(5)));
        setCardTrend(totalSubjectsCard, "0", StatCard.Trend.NONE);

        setCardValue(upcomingEventsCard, String.valueOf(2 + random.nextInt(4)));
        setCardTrend(upcomingEventsCard, "+1", StatCard.Trend.UP);
    }
}