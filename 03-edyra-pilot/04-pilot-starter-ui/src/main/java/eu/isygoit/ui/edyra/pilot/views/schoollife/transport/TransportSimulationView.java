package eu.isygoit.ui.edyra.pilot.views.schoollife.transport;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import eu.isygoit.api.StudentTransportAssignmentServiceApi;
import eu.isygoit.dto.data.StudentTransportAssignmentDto;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Slf4j
@RouteScope
@Route(value = "edyra-pilot/transport/simulation", layout = EdyraPilotMainLayout.class)
@PermitAll
public class TransportSimulationView extends VerticalLayout {

    private final StudentTransportAssignmentServiceApi service;
    private final Grid<RouteLoad> grid = new Grid<>(RouteLoad.class, false);

    @Autowired
    public TransportSimulationView(StudentTransportAssignmentServiceApi service) {
        this.service = service;
        setSizeFull();
        addClassName("school-life-view");
        addClassName("transport-simulation-view");

        add(new H2(I18n.t("transport.simulation.title")));
        add(new Paragraph(I18n.t("transport.simulation.subtitle")));

        Button refresh = new Button(I18n.t("common.action.refresh"), VaadinIcon.REFRESH.create());
        refresh.addClickListener(event -> load());
        Button assignments = new Button(I18n.t("transport.simulation.assignments"), VaadinIcon.BUS.create());
        assignments.addClickListener(event -> getUI().ifPresent(ui -> ui.navigate("edyra-pilot/transport")));
        add(new HorizontalLayout(refresh, assignments));

        grid.addColumn(RouteLoad::routeCode).setHeader(I18n.t("transport.assignment.field.route"))
                .setAutoWidth(true).setSortable(true);
        grid.addColumn(RouteLoad::activeAssignments).setHeader(I18n.t("transport.simulation.active"))
                .setAutoWidth(true);
        grid.addColumn(RouteLoad::inactiveAssignments).setHeader(I18n.t("transport.simulation.inactive"))
                .setAutoWidth(true);
        grid.setSizeFull();
        add(grid);
        expand(grid);
        load();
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
            grid.setItems(loads.entrySet().stream()
                    .map(entry -> new RouteLoad(entry.getKey(), entry.getValue()[0], entry.getValue()[1]))
                    .collect(Collectors.toList()));
        } catch (Exception exception) {
            log.error("Cannot load route assignment simulation data", exception);
            Notification.show(I18n.t("transport.simulation.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    public record RouteLoad(String routeCode, long activeAssignments, long inactiveAssignments) {
    }
}
