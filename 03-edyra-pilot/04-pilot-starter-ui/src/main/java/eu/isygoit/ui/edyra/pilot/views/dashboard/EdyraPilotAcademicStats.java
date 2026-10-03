package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.edyra.mock.DashboardStatsMockService;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Academic management statistics section.
 * Displays: total subjects, timetables, rooms, enrollments.
 */
public class EdyraPilotAcademicStats extends AbstractStatSection {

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
        loadStatistics(dashboardStatsService.getDashboardStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        setCardValue(totalSubjectsCard, formatCount(stats.getTotalSubjects()));

        setCardValue(timetablesCard, formatCount(stats.getActiveTimetables()));

        setCardValue(roomsCard, formatCount(stats.getTotalRooms()));

        setCardValue(enrollmentsCard, formatCount(stats.getActiveEnrollments()));
    }

    private String formatCount(long value) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
    }
}