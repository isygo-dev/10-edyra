package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

/**
 * Communication statistics section.
 * Displays: messages, surveys.
 */
public class EdyraPilotCommunicationStats extends AbstractStatSection {

    private StatCard messagesCard;
    private StatCard surveysCard;

    public EdyraPilotCommunicationStats() {
        super("edyra.pilot.stats.section.communication");

        messagesCard = addCard(VaadinIcon.MEGAPHONE, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.messages", null);
        surveysCard = addCard(VaadinIcon.CLIPBOARD_CHECK, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.surveys", null);
    }

    @Override
    public void loadStatistics() {
        // Recent messages count
        long recentMessages = 28;
        setCardValue(messagesCard, String.valueOf(recentMessages));
        setCardTrend(messagesCard, "+3", StatCard.Trend.UP);

        // Active surveys
        long activeSurveys = 5;
        setCardValue(surveysCard, String.valueOf(activeSurveys));
        setCardTrend(surveysCard, "+1", StatCard.Trend.UP);
    }
}