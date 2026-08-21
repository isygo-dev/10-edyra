package eu.isygoit.ui.edyra.hub.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

import java.util.Random;

public class EdyraHubSecurityStats extends AbstractStatSection {

    private StatCard ssoEnabledCard;
    private StatCard encryptionEnabledCard;
    private StatCard authFailuresCard;
    private StatCard secureConnectionsCard;

    public EdyraHubSecurityStats() {
        super("edyra.hub.stats.section.security");

        ssoEnabledCard = addCard(VaadinIcon.USER, StatCard.Variant.PRIMARY,
                "edyra.hub.stats.sso.enabled", "edyra.hub.stats.sso.enabled.tooltip");
        encryptionEnabledCard = addCard(VaadinIcon.LOCK, StatCard.Variant.SUCCESS,
                "edyra.hub.stats.encryption.enabled", "edyra.hub.stats.encryption.enabled.tooltip");
        authFailuresCard = addCard(VaadinIcon.WARNING, StatCard.Variant.WARNING,
                "edyra.hub.stats.auth.failures", "edyra.hub.stats.auth.failures.tooltip");
        secureConnectionsCard = addCard(VaadinIcon.SHIELD, StatCard.Variant.PRIMARY,
                "edyra.hub.stats.secure.connections", "edyra.hub.stats.secure.connections.tooltip");
    }

    @Override
    public void loadStatistics() {
        Random random = new Random();

        setCardValue(ssoEnabledCard, String.valueOf(200 + random.nextInt(100)));
        setCardTrend(ssoEnabledCard, "+10%", StatCard.Trend.UP);

        setCardValue(encryptionEnabledCard, String.valueOf(250 + random.nextInt(100)));
        setCardTrend(encryptionEnabledCard, "+8%", StatCard.Trend.UP);

        setCardValue(authFailuresCard, String.valueOf(3 + random.nextInt(7)));
        setCardTrend(authFailuresCard, "-2", StatCard.Trend.DOWN);

        setCardValue(secureConnectionsCard, String.valueOf(300 + random.nextInt(150)));
        setCardTrend(secureConnectionsCard, "+12%", StatCard.Trend.UP);
    }
}