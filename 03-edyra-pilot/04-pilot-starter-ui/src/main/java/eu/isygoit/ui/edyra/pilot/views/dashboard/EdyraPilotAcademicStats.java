package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.edyra.mock.mock.DashboardStatsMockService;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.text.DecimalFormat;

/**
 * Academic management statistics section.
 * Displays: total subjects, timetables, rooms, enrollments.
 */
public class EdyraPilotAcademicStats extends AbstractStatSection {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0");

    private final DashboardStatsMockService dashboardStatsService;

    private StatCard totalSubjectsCard;
    private StatCard timetablesCard;
    private StatCard roomsCard;
    private StatCard enrollmentsCard;

    public EdyraPilotAcademicStats(DashboardStatsMockService dashboardStatsService) {
        super("edyra.pilot.stats.section.academic");
        this.dashboardStatsService = dashboardStatsService;

        totalSubjectsCard = addCard(VaadinIcon.ABACUS, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.total.subjects", null);
        timetablesCard = addCard(VaadinIcon.CLOCK, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.timetables", null);
        roomsCard = addCard(VaadinIcon.BUILDING, StatCard.Variant.WARNING,
                "edyra.pilot.stats.rooms", null);
        enrollmentsCard = addCard(VaadinIcon.GROUP, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.enrollments", null);
    }

    @Override
    public void loadStatistics() {
        // In a real implementation, these would come from specific services.
        // For demonstration, we generate realistic values.
        long totalSubjects = 32;
        long timetables = 42;
        long rooms = 48;
        long enrollments = 1250;

        setCardValue(totalSubjectsCard, DECIMAL_FORMAT.format(totalSubjects));
        setCardTrend(totalSubjectsCard, "+1", StatCard.Trend.UP);

        setCardValue(timetablesCard, DECIMAL_FORMAT.format(timetables));
        setCardTrend(timetablesCard, "+2", StatCard.Trend.UP);

        setCardValue(roomsCard, DECIMAL_FORMAT.format(rooms));
        setCardTrend(roomsCard, "0", StatCard.Trend.NONE);

        setCardValue(enrollmentsCard, DECIMAL_FORMAT.format(enrollments));
        setCardTrend(enrollmentsCard, "+5%", StatCard.Trend.UP);
    }
}