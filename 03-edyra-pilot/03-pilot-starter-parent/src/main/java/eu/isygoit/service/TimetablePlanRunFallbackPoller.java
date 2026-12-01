package eu.isygoit.service;

import eu.isygoit.model.TimeTablePlanRun;
import eu.isygoit.repository.TimeTablePlanRunRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@Slf4j
public class TimetablePlanRunFallbackPoller {

    private static final int BATCH_SIZE = 100;

    private final TimeTablePlanRunRepository runRepository;
    private final TimetablePlanGenerationService planGenerationService;
    private final long pollIntervalMs;

    public TimetablePlanRunFallbackPoller(
            TimeTablePlanRunRepository runRepository,
            TimetablePlanGenerationService planGenerationService,
            @Value("${app.plan.following.fallback-poll-ms:30000}") long pollIntervalMs) {
        if (pollIntervalMs < 1_000) {
            throw new IllegalArgumentException("Plan run fallback poll interval must be at least one second");
        }
        this.runRepository = runRepository;
        this.planGenerationService = planGenerationService;
        this.pollIntervalMs = pollIntervalMs;
    }

    @Scheduled(fixedDelayString = "${app.plan.following.fallback-poll-ms:30000}")
    public void refreshStaleRuns() {
        LocalDateTime staleBefore = LocalDateTime.now().minus(pollIntervalMs, ChronoUnit.MILLIS);
        List<TimeTablePlanRun> runs;
        try {
            runs = runRepository.findRunsNeedingRefresh(staleBefore, PageRequest.of(0, BATCH_SIZE));
        } catch (RuntimeException exception) {
            log.error("Could not load stale timetable plan runs", exception);
            return;
        }
        for (TimeTablePlanRun run : runs) {
            try {
                planGenerationService.refresh(run.getTenant(), run.getId());
            } catch (RuntimeException exception) {
                log.warn("Could not refresh timetable plan run tenant={} runId={}",
                        run.getTenant(), run.getId(), exception);
            }
        }
    }
}
