package eu.isygoit.ui.edyra.pilot.views.dashboard;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;

/**
 * Dashboard map of where the students live. The data comes from the student API
 * ({@code GET /api/v1/private/student/locations}), grouped by city for display.
 */
public class EdyraPilotGeographicStats extends VerticalLayout {

    private final StudentServiceApi studentService;
    private final EdyraPilotGeographicMapComponent mapComponent =
            new EdyraPilotGeographicMapComponent(EdyraPilotGeographicMapComponent.Presentation.DASHBOARD);

    public EdyraPilotGeographicStats(StudentServiceApi studentService) {
        this.studentService = studentService;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        EdyraPilotDashboardStyles.applySurface(this);
        add(mapComponent);
    }

    /**
     * Calls the student API; meant to run off the UI thread (see the statistics panel's section loader).
     */
    public DashboardStatsDto fetchStatistics() {
        return StudentLocationStats.fetch(studentService);
    }

    public void loadStatistics() {
        loadStatistics(fetchStatistics());
    }

    public void loadStatistics(DashboardStatsDto stats) {
        mapComponent.loadStatistics(stats);
    }
}
