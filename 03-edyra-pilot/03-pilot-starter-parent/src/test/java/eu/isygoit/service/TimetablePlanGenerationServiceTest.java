package eu.isygoit.service;

import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.request.PlanningMeta;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.response.ValidationReportDto;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.model.TimeTablePlanRun;
import eu.isygoit.remote.plan.PlanJobFeignService;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.TimeTableRepository;
import eu.isygoit.repository.TimeTablePlanRunRepository;
import eu.isygoit.service.impl.TimeTableService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

        TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                () -> service.generate("school-a", request));

        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
        assertEquals("timetable.plan.error.clientRef.conflict", exception.getMsgLocale());
        verifyNoInteractions(planJobFeignService, requestFactory);
    }

    @Test
    void invalidPlanValidationReportPreventsJobSubmissionAndShowsTheIssue() {
        TimeTablePlanGenerationRequestDto input =
                new TimeTablePlanGenerationRequestDto("2026-2027", null, "request-2");
        PlanningRequest generated = new PlanningRequest(null, null, null, List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of(), null, null);
        ValidationReportDto report = new ValidationReportDto();
        report.setValid(false);
        report.setErrors(List.of(ValidationReportDto.Issue.builder()
                .code("UNKNOWN_REFERENCE")
                .severity("ERROR")
                .path("tasks[0].requirements[0].selector")
                .message("unknown resource")
                .remediation("Use an identifier that exists in the request.")
                .build()));
        when(requestFactory.create("school-a", input)).thenReturn(generated);
        when(planJobFeignService.validate(generated)).thenReturn(ResponseEntity.ok(report));

        TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                () -> service.generate("school-a", input));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getHttpStatus());
        assertEquals("timetable.plan.error.request.planValidation", exception.getMsgLocale());
        assertTrue(exception.getMessage().contains("tasks[0].requirements[0].selector"));
        assertTrue(exception.getMessage().contains("Use an identifier that exists"));
        verify(planJobFeignService).validate(generated);
        verify(planJobFeignService, never()).submit(any(PlanningRequest.class));
    }

    @Test
    void planValidationDetailsFollowFrenchAndArabicRequestLocales() {
        for (String locale : List.of("fr-FR", "ar-SA")) {
            TimeTablePlanGenerationRequestDto input =
                    new TimeTablePlanGenerationRequestDto("2026-2027", null, "request-" + locale);
            PlanningRequest generated = new PlanningRequest(
                    new PlanningMeta(input.getClientRef(), "2.0", "school-timetable", locale, "UTC"),
                    null, null, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), null, null);
            ValidationReportDto report = new ValidationReportDto();
            report.setValid(false);
            report.setErrors(List.of(ValidationReportDto.Issue.builder()
                    .code("UNKNOWN_REFERENCE")
                    .severity("ERROR")
                    .path("tasks[0].requirements[0].selector")
                    .remediation(locale.startsWith("fr")
                            ? "Utilisez un identifiant présent dans la requête."
                            : "استخدم معرّفاً موجوداً في الطلب.")
                    .build()));
            when(requestFactory.create("school-a", input)).thenReturn(generated);
            when(planJobFeignService.validate(generated)).thenReturn(ResponseEntity.ok(report));

            TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                    () -> service.generate("school-a", input));

            assertTrue(exception.getMessage().contains(locale.startsWith("fr")
                    ? "Erreur 1" : "الخطأ 1"));
            assertTrue(exception.getMessage().contains(locale.startsWith("fr")
                    ? "Un élément référencé" : "العنصر المشار إليه"));
            assertTrue(exception.getMessage().contains(locale.startsWith("fr")
                    ? "Utilisez un identifiant" : "استخدم معرّفاً"));
        }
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
