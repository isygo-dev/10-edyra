package eu.isygoit.async.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import eu.isygoit.service.TimetablePlanGenerationService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class PlanJobEventConsumerTest {

    private static final String EVENT = """
            {"jobId":42,"tenant":"school-a","code":"plan-42","clientRef":"request-1",
             "status":"SUCCEEDED","resultStatus":"FEASIBLE","resultAvailable":true,
             "errorCode":null,"objective":42.0}
            """;

    @Test
    void refreshesTheRunForTheTenantAndPlanJobFromTheEvent() {
        TimetablePlanGenerationService service = mock(TimetablePlanGenerationService.class);
        PlanJobEventConsumer consumer = new PlanJobEventConsumer(new ObjectMapper(), service);

        consumer.onMessage(EVENT);

        verify(service).refreshForPlanJobEvent("school-a", 42L);
    }

    @Test
    void skipsMalformedEventJsonInsteadOfRetryingIt() {
        TimetablePlanGenerationService service = mock(TimetablePlanGenerationService.class);
        PlanJobEventConsumer consumer = new PlanJobEventConsumer(new ObjectMapper(), service);

        assertDoesNotThrow(() -> consumer.onMessage("{"));
        verify(service, never()).refreshForPlanJobEvent(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyLong());
    }

    @Test
    void aFailedRefreshIsLeftToTheFallbackPollerInsteadOfRetriedHot() {
        TimetablePlanGenerationService service = mock(TimetablePlanGenerationService.class);
        doThrow(new IllegalStateException("plan down")).when(service).refreshForPlanJobEvent("school-a", 42L);
        PlanJobEventConsumer consumer = new PlanJobEventConsumer(new ObjectMapper(), service);

        assertDoesNotThrow(() -> consumer.onMessage(EVENT));
    }
}
