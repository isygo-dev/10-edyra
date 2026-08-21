package eu.isygoit.ui.edyra.spark.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

/**
 * Section Sécurité pour le tableau de bord SPARK.
 * Présente les statistiques de sécurité et biométrie.
 */
public class EdyraSparkSecurityStats extends AbstractStatSection {

    private StatCard biometricUsersCard;
    private StatCard securityEnabledCard;
    private StatCard authenticationFailuresCard;
    private StatCard secureDevicesCard;

    public EdyraSparkSecurityStats() {
        super("edyra.spark.stats.section.security");

        biometricUsersCard = addCard(VaadinIcon.USER_CARD, StatCard.Variant.PRIMARY,
                "edyra.spark.stats.biometric.users", "edyra.spark.stats.biometric.users.tooltip");
        securityEnabledCard = addCard(VaadinIcon.LOCK, StatCard.Variant.SUCCESS,
                "edyra.spark.stats.security.enabled", "edyra.spark.stats.security.enabled.tooltip");
        authenticationFailuresCard = addCard(VaadinIcon.WARNING, StatCard.Variant.WARNING,
                "edyra.spark.stats.auth.failures", "edyra.spark.stats.auth.failures.tooltip");
        secureDevicesCard = addCard(VaadinIcon.SHIELD, StatCard.Variant.PRIMARY,
                "edyra.spark.stats.secure.devices", "edyra.spark.stats.secure.devices.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(biometricUsersCard, String.valueOf(120 + random.nextInt(80)));
        setCardTrend(biometricUsersCard, "+10%", StatCard.Trend.UP);

        setCardValue(securityEnabledCard, String.valueOf(180 + random.nextInt(100)));
        setCardTrend(securityEnabledCard, "+8%", StatCard.Trend.UP);

        setCardValue(authenticationFailuresCard, String.valueOf(2 + random.nextInt(8)));
        setCardTrend(authenticationFailuresCard, "-1", StatCard.Trend.DOWN);

        setCardValue(secureDevicesCard, String.valueOf(160 + random.nextInt(90)));
        setCardTrend(secureDevicesCard, "+6%", StatCard.Trend.UP);
    }
}