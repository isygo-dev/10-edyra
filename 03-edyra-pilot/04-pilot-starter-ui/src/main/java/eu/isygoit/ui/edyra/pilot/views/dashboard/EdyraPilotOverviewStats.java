package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraPilotOverviewStats extends AbstractStatSection {

    private StatCard totalStudentsCard;
    private StatCard totalTeachersCard;
    private StatCard totalClassesCard;
    private StatCard attendanceRateCard;

    public EdyraPilotOverviewStats() {
        super("edyra.pilot.stats.section.overview");

        totalStudentsCard = addCard(VaadinIcon.USER, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.total.students", "edyra.pilot.stats.total.students.tooltip");
        totalTeachersCard = addCard(VaadinIcon.USER_STAR, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.total.teachers", "edyra.pilot.stats.total.teachers.tooltip");
        totalClassesCard = addCard(VaadinIcon.BOOK, StatCard.Variant.WARNING,
                "edyra.pilot.stats.total.classes", "edyra.pilot.stats.total.classes.tooltip");
        attendanceRateCard = addCard(VaadinIcon.CHECK_CIRCLE, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.attendance.rate", "edyra.pilot.stats.attendance.rate.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(totalStudentsCard, String.valueOf(500 + random.nextInt(200)));
        setCardTrend(totalStudentsCard, "+3%", StatCard.Trend.UP);

        setCardValue(totalTeachersCard, String.valueOf(40 + random.nextInt(15)));
        setCardTrend(totalTeachersCard, "+2%", StatCard.Trend.UP);

        setCardValue(totalClassesCard, String.valueOf(20 + random.nextInt(10)));
        setCardTrend(totalClassesCard, "0%", StatCard.Trend.NONE);

        setCardValue(attendanceRateCard, String.format("%d%%", 88 + random.nextInt(10)));
        setCardTrend(attendanceRateCard, "+2%", StatCard.Trend.UP);
    }
}