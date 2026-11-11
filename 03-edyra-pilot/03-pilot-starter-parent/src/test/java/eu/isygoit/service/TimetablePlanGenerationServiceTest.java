package eu.isygoit.service;

import eu.isygoit.model.TimeTablePlanRun;
import eu.isygoit.remote.plan.PlanJobClient;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.TimeTablePlanRunRepository;
import eu.isygoit.service.impl.TimeTableService;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TimetablePlanGenerationServiceTest {

    private TimeTablePlanRunRepository runRepository;
    private PlanJobClient planJobClient;
    private TimetablePlanRequestFactory requestFactory;
    private TimetablePlanGenerationService service;

    @BeforeEach
    void setUp() {
        runRepository = mock(TimeTablePlanRunRepository.class);
        planJobClient = mock(PlanJobClient.class);
        requestFactory = mock(TimetablePlanRequestFactory.class);
        service = new TimetablePlanGenerationService(runRepository, mock(SchoolYearRepository.class),
                mock(SchoolClassRepository.class), planJobClient, mock(TimeTableService.class), requestFactory);
    }

    @Test
    void repeatedClientRefReturnsExistingRunWithoutSubmittingAnotherJob() {
        TimeTablePlanRun existing = existingRun("2026-2027");
        when(runRepository.findByTenantAndClientRef("school-a", "request-1"))
                .thenReturn(Optional.of(existing));
        TimeTablePlanGenerationRequestDto request =
                new TimeTablePlanGenerationRequestDto("2026-2027", null, " request-1 ");

        assertEquals(existing.getId(), service.generate("school-a", request).getId());
        verifyNoInteractions(planJobClient, requestFactory);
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
        verifyNoInteractions(planJobClient, requestFactory);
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
