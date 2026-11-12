package eu.isygoit.ui.edyra.pilot.views.academic.timetable;

import eu.isygoit.ui.edyra.pilot.views.academic.timetable.PlanErrorMessages.Report;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanErrorMessagesTest {

    @Test
    void extractsTheServiceMessageFromTheExceptionText() {
        assertEquals("The timetable has conflicting requirements.",
                PlanErrorMessages.detail(new IllegalStateException(
                                "Request failed: [409 Conflict]: [The timetable has conflicting requirements.]"))
                        .orElseThrow());
    }

    @Test
    void extractsJsonErrorDetailsAndKeepsLineBreaks() {
        assertEquals("First\nSecond",
                PlanErrorMessages.detail(new IllegalStateException(
                        "Response body: {\"message\":\"First\\nSecond\"}")).orElseThrow());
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
    void boundsExceptionDetailsToProtectTheUi() {
        assertEquals(8000, PlanErrorMessages.detail(new IllegalStateException("x".repeat(9000)))
                .orElseThrow().length());
    }

    @Test
    void splitsAStructuredMessageIntoSummaryFactsAndCorrections() {
        Report report = PlanErrorMessages.report(String.join("\n",
                "No room can host requirement TRQ000008 for class SCLS000001.",
                "# Rooms left after each check",
                "- Rooms with valid availability: 4",
                "- Large enough for 25 students: 0",
                "#> How to fix",
                "- Check the class headcount and the capacity of the rooms."));

        assertEquals("No room can host requirement TRQ000008 for class SCLS000001.", report.summary());
        assertEquals(2, report.sections().size());
        assertEquals("Rooms left after each check", report.sections().get(0).title());
        assertFalse(report.sections().get(0).remedy());
        assertEquals(List.of("Rooms with valid availability: 4", "Large enough for 25 students: 0"),
                report.sections().get(0).items());
        assertEquals("How to fix", report.sections().get(1).title());
        assertTrue(report.sections().get(1).remedy());
    }

    @Test
    void readsTheCompleteBodyOfAFeignErrorEvenWhenAWrapperRepeatsItsTruncatedMessage() {
        String body = "No room can host the requirement.\n# Rooms left\n"
                + "- Rooms with valid availability: 2\n".repeat(40) + "#> How to fix\n- Check the rooms.";
        feign.Request request = feign.Request.create(feign.Request.HttpMethod.POST, "http://pilot/api",
                java.util.Map.of(), null, java.nio.charset.StandardCharsets.UTF_8, null);
        feign.Response response = feign.Response.builder().status(400).reason("Bad Request").request(request)
                .headers(java.util.Map.of()).body(body, java.nio.charset.StandardCharsets.UTF_8).build();
        Exception feignFailure = new feign.codec.ErrorDecoder.Default().decode("Client#call()", response);
        // CompletableFuture wraps the failure and copies its text: the wrapper message is the truncated one.
        Throwable wrapped = new java.util.concurrent.CompletionException(feignFailure);
        assertTrue(wrapped.getMessage().contains("bytes)"));

        assertEquals(body, PlanErrorMessages.detail(wrapped).orElseThrow());
    }

    @Test
    void aPlainSentenceIsTheSummaryAlone() {
        Report report = PlanErrorMessages.report("The school year does not exist.");

        assertEquals("The school year does not exist.", report.summary());
        assertTrue(report.sections().isEmpty());
    }
}
