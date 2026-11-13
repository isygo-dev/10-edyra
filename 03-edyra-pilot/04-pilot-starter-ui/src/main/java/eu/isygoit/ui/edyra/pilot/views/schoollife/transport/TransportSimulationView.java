package eu.isygoit.ui.edyra.pilot.views.schoollife.transport;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.StudentTransportAssignmentServiceApi;
import eu.isygoit.dto.data.StudentTransportAssignmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.FloatingRefreshButton;
import eu.isygoit.ui.common.view.ViewTitleUtils;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeViewSupport;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/transport/simulation", layout = EdyraPilotMainLayout.class)
@RolesAllowed({"DIRECTOR", "ADMIN", "TRANSPORT_MANAGER"})
public class TransportSimulationView extends VerticalLayout implements HasDynamicTitle {

    private final StudentTransportAssignmentServiceApi service;
    private final Grid<RouteLoad> grid = new Grid<>(RouteLoad.class, false);
    private final eu.isygoit.ui.common.component.GridPager<RouteLoad> gridPager =
            new eu.isygoit.ui.common.component.GridPager<>(grid);
    private final TextField search = SchoolLifeViewSupport.searchField("transport.simulation.search");
    private List<RouteLoad> routeLoads = List.of();

    @Autowired
    public TransportSimulationView(StudentTransportAssignmentServiceApi service) {
        this.service = service;
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("school-life-view");
        addClassName("transport-simulation-view");

        search.addValueChangeListener(event -> applyFilter());

        Button assignments = SchoolLifeViewSupport.toolbarAction("transport.simulation.assignments", VaadinIcon.BUS,
                () -> getUI().ifPresent(ui -> ui.navigate("edyra-pilot/transport")));

        grid.addColumn(RouteLoad::routeCode).setHeader(I18n.t("transport.assignment.field.route"))
                .setAutoWidth(true).setSortable(true);
        grid.addColumn(RouteLoad::activeAssignments).setHeader(I18n.t("transport.simulation.active"))
                .setAutoWidth(true);
        grid.addColumn(RouteLoad::inactiveAssignments).setHeader(I18n.t("transport.simulation.inactive"))
                .setAutoWidth(true);
        grid.setSizeFull();

        VerticalLayout panel = new VerticalLayout();
        panel.setSizeFull();
        panel.setPadding(false);
        panel.setSpacing(false);
        panel.addClassName("admin-panel");
        panel.add(SchoolLifeViewSupport.toolbar(search, assignments), grid);
        panel.expand(grid);

        add(SchoolLifeViewSupport.header("transport.simulation.title", "transport.simulation.subtitle"), panel,
                new FloatingRefreshButton(this::load));
        expand(panel);
        load();
    }

    @Override
    public String getPageTitle() {
        return ViewTitleUtils.humanize(getClass());
    }

    private void load() {
        try {
            var response = service.findAllListFull();
            if (response == null || response.getBody() == null) {
                throw new IllegalStateException("Transport assignments could not be loaded");
            }
            Map<String, long[]> loads = new TreeMap<>();
            for (StudentTransportAssignmentDto assignment : response.getBody()) {
                String routeCode = assignment.getRouteCode();
                if (routeCode == null || routeCode.isBlank()) continue;
                long[] counts = loads.computeIfAbsent(routeCode, ignored -> new long[2]);
                counts[assignment.isActive() ? 0 : 1]++;
            }
            routeLoads = loads.entrySet().stream()
                    .map(entry -> new RouteLoad(entry.getKey(), entry.getValue()[0], entry.getValue()[1]))
                    .collect(Collectors.toList());
            applyFilter();
        } catch (Exception exception) {
            log.error("Cannot load route assignment simulation data", exception);
            Notification.show(I18n.t("transport.simulation.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void applyFilter() {
        String filter = search.getValue() == null ? ""
                : search.getValue().trim().toLowerCase(Locale.ROOT);
        gridPager.setItems(routeLoads.stream()
                .filter(route -> filter.isEmpty() || route.routeCode().toLowerCase(Locale.ROOT).contains(filter))
                .collect(Collectors.toList()));
    }

    public record RouteLoad(String routeCode, long activeAssignments, long inactiveAssignments) {
    }
}
