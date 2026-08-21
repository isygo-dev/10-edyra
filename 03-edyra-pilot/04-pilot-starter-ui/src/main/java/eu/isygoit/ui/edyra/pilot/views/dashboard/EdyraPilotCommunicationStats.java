package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraPilotCommunicationStats extends AbstractStatSection {

    private StatCard messagesCard;
    private StatCard surveysCard;

    public EdyraPilotCommunicationStats() {
        super("edyra.pilot.stats.section.communication");

        messagesCard = addCard(VaadinIcon.MEGAPHONE, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.messages", "edyra.pilot.stats.messages.tooltip");
        surveysCard = addCard(VaadinIcon.CLIPBOARD_CHECK, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.surveys", "edyra.pilot.stats.surveys.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(messagesCard, String.valueOf(15 + random.nextInt(20)));
        setCardTrend(messagesCard, "+3", StatCard.Trend.UP);

        setCardValue(surveysCard, String.valueOf(5 + random.nextInt(5)));
        setCardTrend(surveysCard, "+1", StatCard.Trend.UP);
    }
}