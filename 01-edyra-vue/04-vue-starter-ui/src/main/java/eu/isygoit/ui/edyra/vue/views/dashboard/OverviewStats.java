package eu.isygoit.ui.edyra.vue.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class OverviewStats extends AbstractStatSection {

    private StatCard totalStudentsCard;
    private StatCard totalTeachersCard;
    private StatCard totalClassesCard;
    private StatCard attendanceRateCard;

    public OverviewStats() {
        super("edyra.vue.stats.section.overview");

        totalStudentsCard = addCard(VaadinIcon.USER, StatCard.Variant.PRIMARY,
                "edyra.vue.stats.total.students", "edyra.vue.stats.total.students.tooltip");
        totalTeachersCard = addCard(VaadinIcon.USER_STAR, StatCard.Variant.SUCCESS,
                "edyra.vue.stats.total.teachers", "edyra.vue.stats.total.teachers.tooltip");
        totalClassesCard = addCard(VaadinIcon.BOOK, StatCard.Variant.WARNING,
                "edyra.vue.stats.total.classes", "edyra.vue.stats.total.classes.tooltip");
        attendanceRateCard = addCard(VaadinIcon.CHECK_CIRCLE, StatCard.Variant.PRIMARY,
                "edyra.vue.stats.attendance.rate", "edyra.vue.stats.attendance.rate.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(totalStudentsCard, String.valueOf(120 + random.nextInt(30)));
        setCardTrend(totalStudentsCard, "+5%", StatCard.Trend.UP);

        setCardValue(totalTeachersCard, String.valueOf(15 + random.nextInt(10)));
        setCardTrend(totalTeachersCard, "+2%", StatCard.Trend.UP);

        setCardValue(totalClassesCard, String.valueOf(8 + random.nextInt(5)));
        setCardTrend(totalClassesCard, "0%", StatCard.Trend.NONE);

        setCardValue(attendanceRateCard, String.format("%d%%", 85 + random.nextInt(15)));
        setCardTrend(attendanceRateCard, "+3%", StatCard.Trend.UP);
    }
}