package eu.isygoit.ui.edyra.pilot.views.schoollife.transport;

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
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.api.StudentFacadeServiceApi;
import eu.isygoit.async.ContextAwareAsync;
import eu.isygoit.dto.data.StaffGeographicStatsDto;
import eu.isygoit.dto.data.StudentGeographicStatsDto;
import eu.isygoit.dto.data.TeacherGeographicStatsDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.dashboard.EdyraPilotGeographicMapComponent;
import eu.isygoit.ui.edyra.pilot.views.dashboard.StudentLocationStats;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.CompletionException;

/**
 * Full-page student location map.
 * <p>
 * Layout: a fixed page header (back / title+subtitle / refresh) followed by
 * {@link EdyraPilotGeographicMapComponent} in {@code FULL_PAGE} presentation
 * mode, which occupies all remaining vertical space.
 */
@Slf4j
@RouteScope
@Route(value = "edyra-pilot/transport/address-map", layout = EdyraPilotMainLayout.class)
@PermitAll
public class AddressMapView extends VerticalLayout implements HasDynamicTitle {

    private static final String DASHBOARD_ROUTE = "edyra-pilot/dashboard";

    private final DashboardStatsServiceApi dashboardStatsService;
    private final EdyraPilotGeographicMapComponent mapComponent =
            new EdyraPilotGeographicMapComponent(
                    EdyraPilotGeographicMapComponent.Presentation.FULL_PAGE);
    private final Button refreshButton = new Button(VaadinIcon.REFRESH.create());

    @Autowired
    public AddressMapView(DashboardStatsServiceApi dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("student-location-map-view");

        add(buildHeader(), mapComponent);
        expand(mapComponent);

        refreshButton.addClickListener(event -> {
            UI ui = getUI().orElse(null);
            if (ui != null) {
                loadLocations(ui);
            }
        });

        addAttachListener(event -> loadLocations(event.getUI()));
    }

    @Override
    public String getPageTitle() {
        return I18n.t("edyra.pilot.dashboard.locations.title");
    }

    private HorizontalLayout buildHeader() {
        Button backButton = new Button(VaadinIcon.ARROW_LEFT.create());
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON);
        backButton.addClassName("student-location-map-view__back");
        backButton.getElement().setAttribute("aria-label", I18n.t("common.action.back"));
        backButton.getElement().setAttribute("title", I18n.t("common.action.back"));
        backButton.addClickListener(e ->
                getUI().ifPresent(ui -> ui.navigate(DASHBOARD_ROUTE)));

        VerticalLayout copy = new VerticalLayout();
        copy.setPadding(false);
        copy.setSpacing(false);
        copy.addClassName("student-location-map-view__copy");

        H2 title = new H2(I18n.t("edyra.pilot.dashboard.locations.title"));
        title.addClassName("student-location-map-view__title");
        Span subtitle = new Span(I18n.t("edyra.pilot.dashboard.locations.subtitle"));
        subtitle.addClassName("student-location-map-view__subtitle");
        copy.add(title, subtitle);

        refreshButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ICON);
        refreshButton.addClassName("student-location-map-view__refresh");
        refreshButton.getElement().setAttribute("aria-label", I18n.t("common.action.refresh"));
        refreshButton.getElement().setAttribute("title", I18n.t("common.action.refresh"));

        HorizontalLayout header = new HorizontalLayout(backButton, copy, refreshButton);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setSpacing(true);
        header.addClassName("student-location-map-view__header");
        header.expand(copy);
        return header;
    }

    private void loadLocations(UI ui) {
        mapComponent.setLoading(true);
        refreshButton.setEnabled(false);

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

    private int pendingTasks = 0;

    private synchronized void checkAllLoaded(UI ui) {
        pendingTasks++;
        if (pendingTasks >= 3) {
            ui.access(() -> {
                mapComponent.setLoading(false);
                refreshButton.setEnabled(true);
                pendingTasks = 0;
            });
        }
    }

    private void handleFailure(Throwable failure) {
        Throwable cause = failure instanceof CompletionException && failure.getCause() != null
                ? failure.getCause() : failure;
        showError(cause);
    }

    private void showError(Throwable failure) {
        log.error("Failed to load student location map", failure);
        mapComponent.showError(I18n.t("common.stats.load.error"));
        Notification.show(I18n.t("common.stats.load.error"), 3000,
                        Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}