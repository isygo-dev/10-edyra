package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanErrorMessagesTest {

    @Test
    void extractsTheTranslatedServiceMessage() {
        assertEquals("The timetable has conflicting requirements.",
                PlanErrorMessages.detail(new IllegalStateException(
                                "Request failed: [409 Conflict]: [The timetable has conflicting requirements.]"))
                        .orElseThrow());
    }

    @Test
    void extractsJsonErrorDetails() {
        assertEquals("Invalid teaching requirement",
                PlanErrorMessages.detail(new IllegalStateException(
                                "Response body: {\"message\":\"Invalid teaching requirement\"}"))
                        .orElseThrow());
    }

    @Test
    void extractsJsonNewlinesAsSeparateListItems() {
        String extracted = PlanErrorMessages.detail(new IllegalStateException(
                "Response body: {\"message\":\"First issue\\nSecond issue\"}"))
                .orElseThrow();

        assertEquals(List.of("First issue", "Second issue"), PlanErrorMessages.items(extracted));
    }

    @Test
    void separatesSemicolonDelimitedErrorDetailsIntoListItems() {
        assertEquals(List.of("First issue", "Second issue"),
                PlanErrorMessages.items("First issue ; Second issue"));
    }

    @Test
    void formatsRoomDiagnosticsAsFieldsAndKeepsCommaSeparatedValuesTogether() {
        String detail = "No room matches. Diagnostic: class=SCLS000001, requiredHeadcount=25, "
                + "roomsWithWeeklySchedule=ROOM000001, ROOM000002, accessible=none. "
                + "Check the room availability and accessibility.";

        assertEquals(List.of(
                "No room matches. Diagnostic:",
                "class=SCLS000001",
                "requiredHeadcount=25",
                "roomsWithWeeklySchedule=ROOM000001, ROOM000002",
                "accessible=none.",
                "Check the room availability and accessibility."),
                PlanErrorMessages.items(detail));
    }

    @Test
    void usesTheRootCauseWhenNoResponseDetailExists() {
        Throwable failure = new IllegalStateException("Request failed",
                new IllegalArgumentException("Invalid teaching requirement"));

        assertEquals("Invalid teaching requirement", PlanErrorMessages.detail(failure).orElseThrow());
    }

    @Test
    void doesNotExposeTransportUrls() {
        assertTrue(PlanErrorMessages.detail(new IllegalStateException(
                "Request failed during [POST] https://internal.example/api/timetable")).isEmpty());
    }

    @Test
    void preservesDetailedPlanningErrorsLongerThanNotificationMessages() {
        String detail = "configuration details ".repeat(40).trim();

        String extracted = PlanErrorMessages.detail(new IllegalStateException(detail)).orElseThrow();
        assertEquals(detail.length(), extracted.length());
        assertEquals(detail, extracted);
    }

    @Test
    void boundsExceptionDetailsToProtectTheUi() {
        String detail = "x".repeat(9000);

        assertEquals(8000, PlanErrorMessages.detail(new IllegalStateException(detail)).orElseThrow().length());
    }
}
