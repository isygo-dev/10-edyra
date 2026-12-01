package eu.isygoit.service;

import eu.isygoit.model.TimeTablePlanRun;
import eu.isygoit.repository.TimeTablePlanRunRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TimetablePlanRunFallbackPollerTest {

    @Test
    void refreshesStaleRunsWithoutFetchingAUserSpecificRunList() {
        TimeTablePlanRunRepository repository = mock(TimeTablePlanRunRepository.class);
        TimetablePlanGenerationService service = mock(TimetablePlanGenerationService.class);
        TimeTablePlanRun run = new TimeTablePlanRun();
        run.setId(5L);
        run.setTenant("school-a");
        when(repository.findRunsNeedingRefresh(any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(List.of(run));
        TimetablePlanRunFallbackPoller poller =
                new TimetablePlanRunFallbackPoller(repository, service, 30_000);

        poller.refreshStaleRuns();

        verify(repository).findRunsNeedingRefresh(any(LocalDateTime.class), any(Pageable.class));
        verify(service).refresh("school-a", 5L);
    }
}
