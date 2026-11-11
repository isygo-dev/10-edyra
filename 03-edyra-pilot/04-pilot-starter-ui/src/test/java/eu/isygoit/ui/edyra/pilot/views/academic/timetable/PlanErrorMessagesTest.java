package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import org.junit.jupiter.api.Test;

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
}
