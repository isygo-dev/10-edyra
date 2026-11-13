package eu.isygoit.ui.edyra.pilot.views.schoollife.transport;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.RouteScope;
import com.vaadin.flow.spring.annotation.SpringComponent;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.api.StudentTransportAssignmentServiceApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.dto.data.StudentTransportAssignmentDto;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.i18n.I18n;
import eu.isygoit.ui.common.component.FloatingRefreshButton;
import eu.isygoit.ui.edyra.pilot.layout.EdyraPilotMainLayout;
import eu.isygoit.ui.edyra.pilot.views.schoollife.SchoolLifeViewSupport;
import jakarta.annotation.security.RolesAllowed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Slf4j
@SpringComponent
@RouteScope
@Route(value = "edyra-pilot/transport/safety", layout = EdyraPilotMainLayout.class)
@RolesAllowed({"DIRECTOR", "ADMIN", "TRANSPORT_MANAGER"})
public class TransportSafetyView extends VerticalLayout implements HasDynamicTitle {

    private final StudentTransportAssignmentServiceApi assignmentService;
    private final IncidentServiceApi incidentService;
    private final Grid<RouteReview> routesGrid = new Grid<>(RouteReview.class, false);
    private final eu.isygoit.ui.common.component.GridPager<RouteReview> routesGridPager =
            new eu.isygoit.ui.common.component.GridPager<>(routesGrid);
    private final Grid<IncidentDto> incidentsGrid = new Grid<>(IncidentDto.class, false);
    private final eu.isygoit.ui.common.component.GridPager<IncidentDto> incidentsGridPager =
            new eu.isygoit.ui.common.component.GridPager<>(incidentsGrid);

    @Autowired
    public TransportSafetyView(StudentTransportAssignmentServiceApi assignmentService,
                               IncidentServiceApi incidentService) {
        this.assignmentService = assignmentService;
        this.incidentService = incidentService;

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("management-view");
        addClassName("administration-view");
        addClassName("school-life-view");
        addClassName("transport-safety-view");

        Span limitations = new Span(I18n.t("transport.safety.data.notice"));
        limitations.addClassName("room-utilization-notice");

        configureRoutesGrid();
        configureIncidentsGrid();

        Button assignments = SchoolLifeViewSupport.toolbarAction("transport.safety.assignments",
                VaadinIcon.BUS, () -> getUI().ifPresent(ui -> ui.navigate("edyra-pilot/transport")));
        Button incidentRegister = SchoolLifeViewSupport.toolbarAction("transport.safety.incidents.manage",
                VaadinIcon.SHIELD, () -> getUI().ifPresent(ui -> ui.navigate("edyra-pilot/compliance")));

        VerticalLayout panel = new VerticalLayout();
        panel.setSizeFull();
        panel.setPadding(false);
        panel.setSpacing(true);
        panel.addClassName("admin-panel");
        panel.add(SchoolLifeViewSupport.toolbar(null, assignments, incidentRegister),
                limitations,
                sectionTitle("transport.safety.routes.title"),
                routesGrid,
                sectionTitle("transport.safety.incidents.title"),
                incidentsGrid);
        panel.expand(routesGrid, incidentsGrid);

        add(SchoolLifeViewSupport.header("transport.safety.title", "transport.safety.subtitle"), panel,
                new FloatingRefreshButton(this::load));
        expand(panel);
        load();
    }

    static List<RouteReview> reviewRoutes(List<StudentTransportAssignmentDto> assignments) {
        Map<String, List<StudentTransportAssignmentDto>> byRoute = new TreeMap<>();
        for (StudentTransportAssignmentDto assignment : assignments) {
            if (assignment == null || !assignment.isActive()) {
                continue;
            }
            String routeCode = assignment.getRouteCode() == null || assignment.getRouteCode().isBlank()
                    ? I18n.t("transport.safety.missing.route") : assignment.getRouteCode().trim();
            byRoute.computeIfAbsent(routeCode, ignored -> new ArrayList<>()).add(assignment);
        }

        return byRoute.entrySet().stream()
                .map(entry -> {
                    List<StudentTransportAssignmentDto> routeAssignments = entry.getValue();
                    long missingPickup = routeAssignments.stream()
                            .filter(assignment -> isBlank(assignment.getPickupLocation())).count();
                    long missingDropoff = routeAssignments.stream()
                            .filter(assignment -> isBlank(assignment.getDropoffLocation())).count();
                    long missingCoordinates = routeAssignments.stream()
                            .filter(assignment -> !hasValidCoordinates(
                                    assignment.getPickupLatitude(), assignment.getPickupLongitude())).count();
                    boolean missingRoute = routeAssignments.stream()
                            .anyMatch(assignment -> isBlank(assignment.getRouteCode()));
                    String responsible = routeAssignments.stream()
                            .filter(assignment -> isBlank(assignment.getRouteCode())
                                    || isBlank(assignment.getPickupLocation())
                                    || isBlank(assignment.getDropoffLocation())
                                    || !hasValidCoordinates(
                                    assignment.getPickupLatitude(), assignment.getPickupLongitude()))
                            .map(StudentTransportAssignmentDto::getTransportResponsible)
                            .filter(value -> !isBlank(value))
                            .distinct()
                            .sorted(String.CASE_INSENSITIVE_ORDER)
                            .collect(Collectors.joining(", "));
                    if ((missingRoute || missingPickup + missingDropoff + missingCoordinates > 0)
                            && responsible.isBlank()) {
                        responsible = I18n.t("transport.safety.unassigned");
                    } else if (responsible.isBlank()) {
                        responsible = I18n.t("transport.safety.not.applicable");
                    }
                    return new RouteReview(entry.getKey(), routeAssignments.size(), missingPickup,
                            missingDropoff, missingCoordinates, responsible);
                })
                .toList();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static boolean hasValidCoordinates(Double latitude, Double longitude) {
        return latitude != null && longitude != null
                && Double.isFinite(latitude) && latitude >= -90 && latitude <= 90
                && Double.isFinite(longitude) && longitude >= -180 && longitude <= 180;
    }

    private H3 sectionTitle(String key) {
        H3 title = new H3(I18n.t(key));
        title.addClassName("transport-safety-section-title");
        return title;
    }

    private void configureRoutesGrid() {
        routesGrid.addColumn(RouteReview::routeCode)
                .setHeader(I18n.t("transport.assignment.field.route")).setAutoWidth(true).setSortable(true);
        routesGrid.addColumn(RouteReview::activeAssignments)
                .setHeader(I18n.t("transport.safety.active.assignments")).setAutoWidth(true);
        routesGrid.addColumn(RouteReview::missingPickup)
                .setHeader(I18n.t("transport.safety.missing.pickup")).setAutoWidth(true);
        routesGrid.addColumn(RouteReview::missingDropoff)
                .setHeader(I18n.t("transport.safety.missing.dropoff")).setAutoWidth(true);
        routesGrid.addColumn(RouteReview::missingCoordinates)
                .setHeader(I18n.t("transport.safety.invalid.coordinates")).setAutoWidth(true);
        routesGrid.addColumn(route -> I18n.t("transport.safety.not.configured"))
                .setHeader(I18n.t("transport.safety.vehicle")).setAutoWidth(true);
        routesGrid.addColumn(route -> I18n.t("transport.safety.not.configured"))
                .setHeader(I18n.t("transport.safety.capacity")).setAutoWidth(true);
        routesGrid.addColumn(RouteReview::responsible)
                .setHeader(I18n.t("transport.assignment.field.responsible")).setAutoWidth(true);
        routesGrid.setHeight("22rem");
    }

    private void configureIncidentsGrid() {
        incidentsGrid.addColumn(IncidentDto::getCode)
                .setHeader(I18n.t("incident.field.code")).setAutoWidth(true);
        incidentsGrid.addColumn(IncidentDto::getTitle)
                .setHeader(I18n.t("incident.field.title")).setAutoWidth(true).setFlexGrow(1);
        incidentsGrid.addColumn(incident -> incident.getStatus() == null
                        ? I18n.t("transport.safety.unavailable")
                        : I18n.t("incident.status." + incident.getStatus().name()))
                .setHeader(I18n.t("incident.field.status")).setAutoWidth(true);
        incidentsGrid.addColumn(incident -> incident.getAssignedTo() == null
                        || incident.getAssignedTo().isBlank()
                        ? I18n.t("transport.safety.unassigned") : incident.getAssignedTo())
                .setHeader(I18n.t("incident.field.assignedTo")).setAutoWidth(true);
        incidentsGrid.setHeight("18rem");
    }

    private void load() {
        routesGridPager.setItems(List.of());
        incidentsGridPager.setItems(List.of());
        try {
            var assignmentResponse = assignmentService.findAllListFull();
            if (assignmentResponse == null || !assignmentResponse.getStatusCode().is2xxSuccessful()
                    || assignmentResponse.getBody() == null) {
                throw new IllegalStateException("Transport assignments could not be loaded");
            }
            var incidentResponse = incidentService.findAllListFull();
            if (incidentResponse == null || !incidentResponse.getStatusCode().is2xxSuccessful()
                    || incidentResponse.getBody() == null) {
                throw new IllegalStateException("Incidents could not be loaded");
            }

            routesGridPager.setItems(reviewRoutes(assignmentResponse.getBody()));
            incidentsGridPager.setItems(incidentResponse.getBody().stream()
                    .filter(this::isOpen)
                    .toList());
        } catch (Exception exception) {
            log.error("Cannot load transport safety reconciliation", exception);
            Notification.show(I18n.t("transport.safety.load.error", exception.getMessage()), 5000,
                            Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private boolean isOpen(IncidentDto incident) {
        return incident != null && (incident.getStatus() == IEnumIncidentStatus.Types.REPORTED
                || incident.getStatus() == IEnumIncidentStatus.Types.INVESTIGATING);
    }

    @Override
    public String getPageTitle() {
        return I18n.t("transport.safety.title");
    }

    public record RouteReview(String routeCode, long activeAssignments, long missingPickup,
                              long missingDropoff, long missingCoordinates, String responsible) {
    }
}
