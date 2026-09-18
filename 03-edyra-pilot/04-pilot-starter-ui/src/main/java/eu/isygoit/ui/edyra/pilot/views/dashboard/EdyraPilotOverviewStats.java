package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.edyra.mock.mock.DashboardStatsMockService;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.text.DecimalFormat;

/**
 * Overview statistics section for EDYRA PILOT dashboard.
 * Displays: total students, total teachers, total classes, attendance rate.
 */
public class EdyraPilotOverviewStats extends AbstractStatSection {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0");

    private final DashboardStatsMockService dashboardStatsService;

    private StatCard totalStudentsCard;
    private StatCard totalTeachersCard;
    private StatCard totalClassesCard;
    private StatCard attendanceRateCard;

    public EdyraPilotOverviewStats(DashboardStatsMockService dashboardStatsService) {
        super("edyra.pilot.stats.section.overview");
        this.dashboardStatsService = dashboardStatsService;

        // Initialize cards
        totalStudentsCard = addCard(VaadinIcon.USER, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.total.students", null);
        totalTeachersCard = addCard(VaadinIcon.USER_STAR, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.total.teachers", null);
        totalClassesCard = addCard(VaadinIcon.BOOK, StatCard.Variant.WARNING,
                "edyra.pilot.stats.total.classes", null);
        attendanceRateCard = addCard(VaadinIcon.CHECK_CIRCLE, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.attendance.rate", null);
    }

    @Override
    public void loadStatistics() {
        DashboardStatsDto stats = dashboardStatsService.getDashboardStats();

        setCardValue(totalStudentsCard, DECIMAL_FORMAT.format(stats.getTotalStudents()));
        setCardTrend(totalStudentsCard, "+3%", StatCard.Trend.UP);

        setCardValue(totalTeachersCard, DECIMAL_FORMAT.format(stats.getTotalTeachers()));
        setCardTrend(totalTeachersCard, "+2%", StatCard.Trend.UP);

        setCardValue(totalClassesCard, DECIMAL_FORMAT.format(stats.getTotalClasses()));
        setCardTrend(totalClassesCard, "0%", StatCard.Trend.NONE);

        setCardValue(attendanceRateCard, String.format("%.1f%%", stats.getAttendanceRate()));
        setCardTrend(attendanceRateCard, "+2%", StatCard.Trend.UP);
    }
}