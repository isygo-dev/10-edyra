package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraPilotAcademicStats extends AbstractStatSection {

    private StatCard totalSubjectsCard;
    private StatCard timetablesCard;
    private StatCard roomsCard;
    private StatCard enrollmentsCard;

    public EdyraPilotAcademicStats() {
        super("edyra.pilot.stats.section.academic");

        totalSubjectsCard = addCard(VaadinIcon.ABACUS, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.total.subjects", "edyra.pilot.stats.total.subjects.tooltip");
        timetablesCard = addCard(VaadinIcon.CLOCK, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.timetables", "edyra.pilot.stats.timetables.tooltip");
        roomsCard = addCard(VaadinIcon.BUILDING, StatCard.Variant.WARNING,
                "edyra.pilot.stats.rooms", "edyra.pilot.stats.rooms.tooltip");
        enrollmentsCard = addCard(VaadinIcon.GROUP, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.enrollments", "edyra.pilot.stats.enrollments.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(totalSubjectsCard, String.valueOf(25 + random.nextInt(15)));
        setCardTrend(totalSubjectsCard, "+1", StatCard.Trend.UP);

        setCardValue(timetablesCard, String.valueOf(15 + random.nextInt(10)));
        setCardTrend(timetablesCard, "+2", StatCard.Trend.UP);

        setCardValue(roomsCard, String.valueOf(30 + random.nextInt(20)));
        setCardTrend(roomsCard, "0", StatCard.Trend.NONE);

        setCardValue(enrollmentsCard, String.valueOf(450 + random.nextInt(100)));
        setCardTrend(enrollmentsCard, "+5%", StatCard.Trend.UP);
    }
}