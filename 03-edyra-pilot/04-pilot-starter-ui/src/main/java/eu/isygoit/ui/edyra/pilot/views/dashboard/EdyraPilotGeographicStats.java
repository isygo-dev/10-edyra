package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;

public class EdyraPilotGeographicStats extends VerticalLayout {

    private final DashboardStatsServiceApi dashboardStatsService;
    private final EdyraPilotGeographicMapComponent mapComponent =
            new EdyraPilotGeographicMapComponent(EdyraPilotGeographicMapComponent.Presentation.DASHBOARD);

    public EdyraPilotGeographicStats(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        EdyraPilotDashboardStyles.applySurface(this);
        add(mapComponent);
    }

    public void loadStatistics() {
        loadStatistics(dashboardStatsService.getGeographicStats());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        mapComponent.loadStatistics(stats);
    }
}
