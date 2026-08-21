package eu.isygoit.ui.edyra.spark.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

/**
 * Section Notifications pour le tableau de bord SPARK.
 * Présente les statistiques des notifications push.
 */
public class EdyraSparkNotificationStats extends AbstractStatSection {

    private StatCard notificationsSentCard;
    private StatCard notificationsOpenedCard;
    private StatCard openRateCard;
    private StatCard notificationsByTypeCard;

    public EdyraSparkNotificationStats() {
        super("edyra.spark.stats.section.notifications");

        notificationsSentCard = addCard(VaadinIcon.BELL, StatCard.Variant.PRIMARY,
                "edyra.spark.stats.notifications.sent", "edyra.spark.stats.notifications.sent.tooltip");
        notificationsOpenedCard = addCard(VaadinIcon.ENVELOPE, StatCard.Variant.SUCCESS,
                "edyra.spark.stats.notifications.opened", "edyra.spark.stats.notifications.opened.tooltip");
        openRateCard = addCard(VaadinIcon.CHART, StatCard.Variant.WARNING,
                "edyra.spark.stats.notifications.open.rate", "edyra.spark.stats.notifications.open.rate.tooltip");
        notificationsByTypeCard = addCard(VaadinIcon.TASKS, StatCard.Variant.PRIMARY,
                "edyra.spark.stats.notifications.by.type", "edyra.spark.stats.notifications.by.type.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(notificationsSentCard, String.valueOf(300 + random.nextInt(200)));
        setCardTrend(notificationsSentCard, "+15%", StatCard.Trend.UP);

        setCardValue(notificationsOpenedCard, String.valueOf(180 + random.nextInt(120)));
        setCardTrend(notificationsOpenedCard, "+10%", StatCard.Trend.UP);

        setCardValue(openRateCard, String.format("%d%%", 60 + random.nextInt(20)));
        setCardTrend(openRateCard, "+3%", StatCard.Trend.UP);

        setCardValue(notificationsByTypeCard, String.valueOf(4 + random.nextInt(3)));
        setCardTrend(notificationsByTypeCard, "0", StatCard.Trend.NONE);
    }
}