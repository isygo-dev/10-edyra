package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.ui.common.component.AbstractStatSection;
import eu.isygoit.ui.common.component.StatCard;

/**
 * Communication statistics section.
 * Displays: messages, surveys.
 */
public class EdyraPilotCommunicationStats extends AbstractStatSection {

    private final DashboardStatsServiceApi dashboardStatsService;
    private StatCard messagesCard;
    private StatCard surveysCard;

    public EdyraPilotCommunicationStats(DashboardStatsServiceApi dashboardStatsService) {
        super("edyra.pilot.stats.section.communication");
        this.dashboardStatsService = dashboardStatsService;
        EdyraPilotDashboardStyles.applySectionHeader(this, VaadinIcon.MEGAPHONE);
        ((HorizontalLayout) getComponentAt(1)).addClassName("dashboard-kpis");

        messagesCard = addCard(VaadinIcon.MEGAPHONE, StatCard.Variant.PRIMARY,
                "edyra.pilot.stats.messages", null);
        surveysCard = addCard(VaadinIcon.CLIPBOARD_CHECK, StatCard.Variant.SUCCESS,
                "edyra.pilot.stats.surveys", null);
    }

    @Override
    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getCommunicationStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        setCardValue(messagesCard, String.valueOf(stats.getSentMessages()));
        setCardValue(surveysCard, String.valueOf(stats.getActiveSurveys()));
    }
}