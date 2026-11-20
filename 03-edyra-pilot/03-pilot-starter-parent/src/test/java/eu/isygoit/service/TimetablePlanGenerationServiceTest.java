package eu.isygoit.service;

import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.model.TimeTablePlanRun;
import eu.isygoit.remote.plan.PlanJobFeignService;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.TimeTableRepository;
import eu.isygoit.repository.TimeTablePlanRunRepository;
import eu.isygoit.service.impl.TimeTableService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class TimetablePlanGenerationServiceTest {

    private TimeTablePlanRunRepository runRepository;
    private TimeTableRepository timeTableRepository;
    private PlanJobFeignService planJobFeignService;
    private TimetablePlanRequestFactory requestFactory;
    private TimetablePlanGenerationService service;

    @BeforeEach
    void setUp() {
        runRepository = mock(TimeTablePlanRunRepository.class);
        timeTableRepository = mock(TimeTableRepository.class);
        planJobFeignService = mock(PlanJobFeignService.class);
        requestFactory = mock(TimetablePlanRequestFactory.class);
        service = new TimetablePlanGenerationService(runRepository, mock(SchoolYearRepository.class),
                mock(SchoolClassRepository.class), timeTableRepository, planJobFeignService,
                mock(TimeTableService.class), requestFactory, mock(TimetablePlanDiagnosis.class));
    }

    @Test
    void repeatedClientRefReturnsExistingRunWithoutSubmittingAnotherJob() {
        TimeTablePlanRun existing = existingRun("2026-2027");
        when(runRepository.findByTenantAndClientRef("school-a", "request-1"))
                .thenReturn(Optional.of(existing));
        TimeTablePlanGenerationRequestDto request =
                new TimeTablePlanGenerationRequestDto("2026-2027", null, " request-1 ");

        assertEquals(existing.getId(), service.generate("school-a", request).getId());
        verifyNoInteractions(planJobFeignService, requestFactory);
    }

    @Test
    void reusedClientRefCannotTargetAnotherSchoolYear() {
        when(runRepository.findByTenantAndClientRef("school-a", "request-1"))
                .thenReturn(Optional.of(existingRun("2026-2027")));
        TimeTablePlanGenerationRequestDto request =
                new TimeTablePlanGenerationRequestDto("2027-2028", null, "request-1");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.generate("school-a", request));

        assertEquals(409, exception.getStatusCode().value());
        verifyNoInteractions(planJobFeignService, requestFactory);
    }

    @Test
    void planTimetablesReturnsSchedulesOnlyAfterRunWasApplied() {
        TimeTablePlanRun run = existingRun("2026-2027");
        run.setAppliedAt(Instant.now());
        when(runRepository.findByTenantAndId("school-a", 1L)).thenReturn(Optional.of(run));
        when(timeTableRepository.findByTenantAndPlanningRunIdWithSlots("school-a", 1L))
                .thenReturn(List.of());

        assertEquals(List.of(), service.findTimetablesForRun("school-a", 1L));
        verify(timeTableRepository).findByTenantAndPlanningRunIdWithSlots("school-a", 1L);
    }

    @Test
    void planTimetablesDoesNotQuerySchedulesWhileRunIsPending() {
        when(runRepository.findByTenantAndId("school-a", 1L))
                .thenReturn(Optional.of(existingRun("2026-2027")));

        assertEquals(List.of(), service.findTimetablesForRun("school-a", 1L));
        verifyNoInteractions(timeTableRepository);
    }

    private TimeTablePlanRun existingRun(String schoolYear) {
        TimeTablePlanRun run = new TimeTablePlanRun();
        run.setId(1L);
        run.setSchoolYear(schoolYear);
        run.setClientRef("request-1");
        run.setPlanJobId(42L);
        run.setStatus("QUEUED");
        return run;
    }
}
