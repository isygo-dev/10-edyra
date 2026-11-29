package eu.isygoit.ui.edyra.studio.views.schoollife.transport;

import eu.isygoit.dto.data.StudentTransportAssignmentDto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransportSafetyViewTest {

    @Test
    void summarizesOnlyActiveAssignmentsAndAttributesMissingData() {
        StudentTransportAssignmentDto complete = assignment(true, "R-1", "Depot", "School",
                36.8, 10.1, null);
        StudentTransportAssignmentDto incomplete = assignment(true, "R-1", "", "School",
                null, null, "Morgan");
        StudentTransportAssignmentDto inactive = assignment(false, "R-1", "", "",
                null, null, null);

        List<TransportSafetyView.RouteReview> routes =
                TransportSafetyView.reviewRoutes(List.of(complete, incomplete, inactive));

        assertEquals(1, routes.size());
        TransportSafetyView.RouteReview review = routes.get(0);
        assertEquals("R-1", review.routeCode());
        assertEquals(2, review.activeAssignments());
        assertEquals(1, review.missingPickup());
        assertEquals(0, review.missingDropoff());
        assertEquals(1, review.missingCoordinates());
        assertEquals("Morgan", review.responsible());
    }

    @Test
    void marksMissingRouteAsAnUnassignedException() {
        List<TransportSafetyView.RouteReview> routes = TransportSafetyView.reviewRoutes(List.of(
                assignment(true, " ", "Depot", "School", 36.8, 10.1, null)));

        assertEquals(1, routes.size());
        assertEquals("transport.safety.missing.route", routes.get(0).routeCode());
        assertEquals("transport.safety.unassigned", routes.get(0).responsible());
    }

    private StudentTransportAssignmentDto assignment(boolean active, String route, String pickup,
                                                     String dropoff, Double latitude, Double longitude,
                                                     String responsible) {
        StudentTransportAssignmentDto assignment = new StudentTransportAssignmentDto();
        assignment.setActive(active);
        assignment.setRouteCode(route);
        assignment.setPickupLocation(pickup);
        assignment.setDropoffLocation(dropoff);
        assignment.setPickupLatitude(latitude);
        assignment.setPickupLongitude(longitude);
        assignment.setTransportResponsible(responsible);
        return assignment;
    }
}
