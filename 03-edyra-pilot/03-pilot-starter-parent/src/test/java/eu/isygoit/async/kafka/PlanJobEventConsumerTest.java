package eu.isygoit.async.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import eu.isygoit.service.TimetablePlanGenerationService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PlanJobEventConsumerTest {

    @Test
    void refreshesTheRunForTheTenantAndPlanJobFromTheEvent() {
        TimetablePlanGenerationService service = mock(TimetablePlanGenerationService.class);
        PlanJobEventConsumer consumer = new PlanJobEventConsumer(new ObjectMapper(), service);

        consumer.onMessage("""
                {"jobId":42,"tenant":"school-a","code":"plan-42","clientRef":"request-1",
                 "status":"SUCCEEDED","resultStatus":"FEASIBLE","resultAvailable":true,
                 "errorCode":null,"objective":42.0}
                """);

        verify(service).refreshForPlanJobEvent("school-a", 42L);
    }

    @Test
    void rejectsMalformedEventJson() {
        PlanJobEventConsumer consumer = new PlanJobEventConsumer(
                new ObjectMapper(), mock(TimetablePlanGenerationService.class));

        assertThrows(IllegalArgumentException.class, () -> consumer.onMessage("{"));
    }
}
