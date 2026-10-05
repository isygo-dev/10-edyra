package eu.isygoit.ui.edyra.pilot.views.academic.student;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.dashboard.EdyraPilotGeographicMapComponent;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Slf4j
@UIScope
@Route(value = "edyra-pilot/students/location-map", layout = EdyraPilotMainLayout.class)
@PermitAll
public class StudentLocationMapView extends VerticalLayout implements HasDynamicTitle {

    private final DashboardStatsServiceApi dashboardStatsService;
    private final EdyraPilotGeographicMapComponent mapComponent =
            new EdyraPilotGeographicMapComponent(
                    EdyraPilotGeographicMapComponent.Presentation.FULL_PAGE);

    @Autowired
    public StudentLocationMapView(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("dashboard-root");
        add(mapComponent);
        expand(mapComponent);
        addAttachListener(event -> loadLocations(event.getUI()));
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.pilot.dashboard.locations.title");
    }

    private void loadLocations(UI ui) {
        mapComponent.setLoading(true);
        CompletableFuture.supplyAsync(dashboardStatsService::getGeographicStats)
                .whenComplete((stats, failure) -> ui.access(() -> {
                    mapComponent.setLoading(false);
                    if (failure != null) {
                        Throwable cause = failure instanceof CompletionException && failure.getCause() != null
                                ? failure.getCause() : failure;
                        showError(cause);
                        return;
                    }
                    try {
                        mapComponent.loadStatistics(stats);
                    } catch (RuntimeException exception) {
                        showError(exception);
                    }
                }));
    }

    private void showError(Throwable failure) {
        log.error("Failed to load student location map", failure);
        mapComponent.showError(I18n.t("common.stats.load.error"));
        Notification.show(I18n.t("common.stats.load.error"), 3000,
                        Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
