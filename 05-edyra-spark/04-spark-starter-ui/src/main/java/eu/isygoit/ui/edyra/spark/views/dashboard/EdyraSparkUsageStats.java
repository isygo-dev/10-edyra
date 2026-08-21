package eu.isygoit.ui.edyra.spark.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

/**
 * Section Utilisation mobile pour le tableau de bord SPARK.
 * Présente les statistiques d'usage de l'application mobile.
 */
public class EdyraSparkUsageStats extends AbstractStatSection {

    private StatCard activeUsersCard;
    private StatCard totalSessionsCard;
    private StatCard avgSessionDurationCard;
    private StatCard dailyActiveUsersCard;

    public EdyraSparkUsageStats() {
        super("edyra.spark.stats.section.usage");

        activeUsersCard = addCard(VaadinIcon.USER, StatCard.Variant.PRIMARY,
                "edyra.spark.stats.active.users", "edyra.spark.stats.active.users.tooltip");
        totalSessionsCard = addCard(VaadinIcon.MOBILE, StatCard.Variant.SUCCESS,
                "edyra.spark.stats.total.sessions", "edyra.spark.stats.total.sessions.tooltip");
        avgSessionDurationCard = addCard(VaadinIcon.CLOCK, StatCard.Variant.WARNING,
                "edyra.spark.stats.avg.session.duration", "edyra.spark.stats.avg.session.duration.tooltip");
        dailyActiveUsersCard = addCard(VaadinIcon.USERS, StatCard.Variant.PRIMARY,
                "edyra.spark.stats.daily.active.users", "edyra.spark.stats.daily.active.users.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(activeUsersCard, String.valueOf(200 + random.nextInt(150)));
        setCardTrend(activeUsersCard, "+8%", StatCard.Trend.UP);

        setCardValue(totalSessionsCard, String.valueOf(800 + random.nextInt(400)));
        setCardTrend(totalSessionsCard, "+12%", StatCard.Trend.UP);

        setCardValue(avgSessionDurationCard, String.format("%d min", 5 + random.nextInt(10)));
        setCardTrend(avgSessionDurationCard, "+2 min", StatCard.Trend.UP);

        setCardValue(dailyActiveUsersCard, String.valueOf(100 + random.nextInt(80)));
        setCardTrend(dailyActiveUsersCard, "+5%", StatCard.Trend.UP);
    }
}