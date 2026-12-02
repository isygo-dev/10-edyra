package eu.isygoit.async.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import eu.isygoit.dto.data.PlanJobEvent;
import eu.isygoit.service.TimetablePlanGenerationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Set;

@Component
@Slf4j
public class PlanJobEventConsumer {

    private static final Set<String> TERMINAL_STATUSES = Set.of("SUCCEEDED", "INFEASIBLE", "FAILED", "CANCELLED");

    private final ObjectMapper objectMapper;
    private final TimetablePlanGenerationService planGenerationService;

    public PlanJobEventConsumer(
            ObjectMapper objectMapper,
            TimetablePlanGenerationService planGenerationService) {
        this.objectMapper = objectMapper;
        this.planGenerationService = planGenerationService;
    }

    @KafkaListener(
            topics = "${spring.kafka.topics.plan-jobs-events:isygo.plan.jobs.events}",
            groupId = "edyra-pilot-plan-events")
    public void onMessage(String payload) {
        PlanJobEvent event;
        try {
            event = objectMapper.readValue(payload, PlanJobEvent.class);
        } catch (JsonProcessingException exception) {
            log.error("Could not deserialize Plan job event", exception);
            return; // a poison pill can never succeed: retrying it only delays the partition
        }
        if (event == null || event.jobId() == null || !StringUtils.hasText(event.tenant())) {
            log.warn("Ignoring malformed Plan job event");
            return;
        }
        if (!TERMINAL_STATUSES.contains(event.status())) {
            log.warn("Ignoring non-terminal Plan job event tenant={} jobId={} status={}",
                    event.tenant(), event.jobId(), event.status());
            return;
        }
        log.debug("Received terminal Plan job event tenant={} jobId={} status={}",
                event.tenant(), event.jobId(), event.status());
        try {
            planGenerationService.refreshForPlanJobEvent(event.tenant(), event.jobId());
        } catch (RuntimeException failure) {
            // no hot retry loop against Plan: the fallback poller (app.plan.following.fallback-poll-ms) refreshes the run
            log.warn("Plan job event refresh failed tenant={} jobId={}, left to the fallback poller: {}",
                    event.tenant(), event.jobId(), failure.toString());
        }
    }
}
