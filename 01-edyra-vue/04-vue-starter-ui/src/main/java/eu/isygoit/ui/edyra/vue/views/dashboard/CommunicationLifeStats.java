package eu.isygoit.ui.edyra.vue.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class CommunicationLifeStats extends AbstractStatSection {

    private StatCard unreadMessagesCard;
    private StatCard notificationsCard;
    private StatCard announcementsCard;
    private StatCard canteenReservationsCard;

    public CommunicationLifeStats() {
        super("edyra.vue.stats.section.communication");

        unreadMessagesCard = addCard(VaadinIcon.ENVELOPE, StatCard.Variant.PRIMARY,
                "edyra.vue.stats.unread.messages", "edyra.vue.stats.unread.messages.tooltip");
        notificationsCard = addCard(VaadinIcon.BELL, StatCard.Variant.WARNING,
                "edyra.vue.stats.notifications", "edyra.vue.stats.notifications.tooltip");
        announcementsCard = addCard(VaadinIcon.MEGAPHONE, StatCard.Variant.SUCCESS,
                "edyra.vue.stats.announcements", "edyra.vue.stats.announcements.tooltip");
        canteenReservationsCard = addCard(VaadinIcon.COFFEE, StatCard.Variant.PRIMARY,
                "edyra.vue.stats.canteen.reservations", "edyra.vue.stats.canteen.reservations.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(unreadMessagesCard, String.valueOf(2 + random.nextInt(10)));
        setCardTrend(unreadMessagesCard, "+3", StatCard.Trend.UP);

        setCardValue(notificationsCard, String.valueOf(5 + random.nextInt(15)));
        setCardTrend(notificationsCard, "+2", StatCard.Trend.UP);

        setCardValue(announcementsCard, String.valueOf(1 + random.nextInt(3)));
        setCardTrend(announcementsCard, "0", StatCard.Trend.NONE);

        setCardValue(canteenReservationsCard, String.valueOf(10 + random.nextInt(20)));
        setCardTrend(canteenReservationsCard, "+4", StatCard.Trend.UP);
    }
}