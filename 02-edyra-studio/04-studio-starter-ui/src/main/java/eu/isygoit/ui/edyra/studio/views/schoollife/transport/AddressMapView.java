package eu.isygoit.ui.edyra.studio.views.schoollife.transport;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.FloatingRefreshButton;
import eu.isygoit.ui.edyra.studio.layout.EdyraStudioMainLayout;
import eu.isygoit.ui.edyra.studio.views.dashboard.EdyraStudioGeographicMapComponent;
import eu.isygoit.ui.edyra.studio.views.dashboard.StudentLocationStats;
import eu.isygoit.ui.edyra.studio.views.schoollife.SchoolLifeViewSupport;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.CompletionException;

/**
 * Full-page student location map.
 * <p>
 * The standard page header and action toolbar sit above the map, which fills
 * the remaining vertical space.
 */
@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-studio/transport/address-map", layout = EdyraStudioMainLayout.class)
@PermitAll
public class AddressMapView extends VerticalLayout implements HasDynamicTitle {

    private static final String DASHBOARD_ROUTE = "edyra-studio/dashboard";

    private final DashboardStatsServiceApi dashboardStatsService;
    private final EdyraStudioGeographicMapComponent mapComponent =
            new EdyraStudioGeographicMapComponent(
                    EdyraStudioGeographicMapComponent.Presentation.FULL_PAGE);
    private int pendingTasks = 0;

    @Autowired
    public AddressMapView(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("school-life-view");
        addClassName("student-location-map-view");

        Button backButton = SchoolLifeViewSupport.toolbarAction("common.action.back", VaadinIcon.ARROW_LEFT,
                () -> getUI().ifPresent(ui -> ui.navigate(DASHBOARD_ROUTE)));

        VerticalLayout panel = new VerticalLayout();
        panel.setSizeFull();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.addClassName("admin-panel");
        panel.add(SchoolLifeViewSupport.toolbar(null, backButton), mapComponent);
        panel.expand(mapComponent);

        add(SchoolLifeViewSupport.header(
                "edyra.studio.dashboard.locations.title",
                "edyra.studio.dashboard.locations.subtitle"), panel, refreshFab);
        expand(panel);

        addAttachListener(event -> loadLocations(event.getUI()));
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.studio.dashboard.locations.title");
    }

    private void loadLocations(UI ui) {
        mapComponent.setLoading(true);
        refreshFab.setLoading(true);

        // Fetch student geographic stats
        ContextAwareAsync.supplyAsync(() -> StudentLocationStats.fetch(dashboardStatsService))
                .whenComplete((stats, failure) -> ui.access(() -> {
                    if (failure != null) {
                        handleFailure(failure);
                    } else if (stats != null) {
                        mapComponent.loadStudentStatistics(stats);
                    }
                    checkAllLoaded(ui);
                }));

        // Fetch teacher geographic stats
        ContextAwareAsync.supplyAsync(() -> StudentLocationStats.fetchTeachers(dashboardStatsService))
                .whenComplete((stats, failure) -> ui.access(() -> {
                    if (failure != null) {
                        handleFailure(failure);
                    } else if (stats != null) {
                        mapComponent.loadTeacherStatistics(stats);
                    }
                    checkAllLoaded(ui);
                }));

        // Fetch staff geographic stats
        ContextAwareAsync.supplyAsync(() -> StudentLocationStats.fetchStaff(dashboardStatsService))
                .whenComplete((stats, failure) -> ui.access(() -> {
                    if (failure != null) {
                        handleFailure(failure);
                    } else if (stats != null) {
                        mapComponent.loadStaffStatistics(stats);
                    }
                    checkAllLoaded(ui);
                }));
    }

    private synchronized void checkAllLoaded(UI ui) {
        pendingTasks++;
        if (pendingTasks >= 3) {
            ui.access(() -> {
                mapComponent.setLoading(false);
                refreshFab.setLoading(false);
                pendingTasks = 0;
            });
        }
    }

    private void handleFailure(Throwable failure) {
        Throwable cause = failure instanceof CompletionException && failure.getCause() != null
                ? failure.getCause() : failure;
        showError(cause);
    }    private final FloatingRefreshButton refreshFab =
            new FloatingRefreshButton(() -> getUI().ifPresent(this::loadLocations));

    private void showError(Throwable failure) {
        log.error("Failed to load student location map", failure);
        mapComponent.showError(I18n.t("common.stats.load.error"));
        Notification.show(I18n.t("common.stats.load.error"), 3000,
                        Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }




}