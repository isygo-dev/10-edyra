package eu.isygoit.ui.edyra.studio.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class StudioStudentsStats extends AbstractStatSection {

    private StatCard unreadMessagesCard;
    private StatCard absentStudentsCard;
    private StatCard newStudentsCard;
    private StatCard competenciesValidatedCard;

    public StudioStudentsStats() {
        super("edyra.studio.stats.section.students");

        unreadMessagesCard = addCard(VaadinIcon.ENVELOPE, StatCard.Variant.PRIMARY,
                "edyra.studio.stats.unread.messages", "edyra.studio.stats.unread.messages.tooltip");
        absentStudentsCard = addCard(VaadinIcon.CHECK, StatCard.Variant.WARNING,
                "edyra.studio.stats.absent.students", "edyra.studio.stats.absent.students.tooltip");
        newStudentsCard = addCard(VaadinIcon.USERS, StatCard.Variant.SUCCESS,
                "edyra.studio.stats.new.students", "edyra.studio.stats.new.students.tooltip");
        competenciesValidatedCard = addCard(VaadinIcon.COMMENT, StatCard.Variant.PRIMARY,
                "edyra.studio.stats.competencies.validated", "edyra.studio.stats.competencies.validated.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(unreadMessagesCard, String.valueOf(3 + random.nextInt(12)));
        setCardTrend(unreadMessagesCard, "+2", StatCard.Trend.UP);

        setCardValue(absentStudentsCard, String.valueOf(2 + random.nextInt(5)));
        setCardTrend(absentStudentsCard, "-1", StatCard.Trend.DOWN);

        setCardValue(newStudentsCard, String.valueOf(1 + random.nextInt(3)));
        setCardTrend(newStudentsCard, "+1", StatCard.Trend.UP);

        setCardValue(competenciesValidatedCard, String.valueOf(60 + random.nextInt(30)) + "%");
        setCardTrend(competenciesValidatedCard, "+5%", StatCard.Trend.UP);
    }
}