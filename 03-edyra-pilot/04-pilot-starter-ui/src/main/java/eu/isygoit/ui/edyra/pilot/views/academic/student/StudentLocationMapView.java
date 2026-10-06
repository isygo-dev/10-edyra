package eu.isygoit.ui.edyra.pilot.views.academic.student;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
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

/**
 * Full-page student location map.
 * <p>
 * {@link EdyraPilotGeographicMapComponent} in {@code FULL_PAGE} presentation
 */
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
        addClassName("student-location-map-view");

        add(buildHeader(), mapComponent);
        expand(mapComponent);

        addAttachListener(event -> loadLocations(event.getUI()));
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.pilot.dashboard.locations.title");
    }

    private HorizontalLayout buildHeader() {

        VerticalLayout copy = new VerticalLayout();
        copy.setPadding(false);
        copy.setSpacing(false);
        copy.addClassName("student-location-map-view__copy");

        H2 title = new H2(I18n.t("edyra.pilot.dashboard.locations.title"));
        title.addClassName("student-location-map-view__title");
        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.locations.subtitle"));
        subtitle.addClassName("student-location-map-view__subtitle");
        copy.add(title, subtitle);

        HorizontalLayout header = new HorizontalLayout(copy);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("student-location-map-view__header");
        header.expand(copy);
        return header;
    }

    private void loadLocations(UI ui) {
        mapComponent.setLoading(true);
        CompletableFuture.supplyAsync(dashboardStatsService::getGeographicStats)
                .whenComplete((stats, failure) -> ui.access(() -> {
                    mapComponent.setLoading(false);
                    if (failure != null) {
                        Throwable cause =
                                failure instanceof CompletionException && failure.getCause() != null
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