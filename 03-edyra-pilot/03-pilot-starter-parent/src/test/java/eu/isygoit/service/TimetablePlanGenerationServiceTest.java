package eu.isygoit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import eu.isygoit.dto.data.*;
import eu.isygoit.dto.request.PlanningMeta;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.response.ValidationReportDto;
import eu.isygoit.enums.IEnumJobStatusCode;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.i18n.service.LocaleService;
import eu.isygoit.model.TimeTablePlanRun;
import eu.isygoit.remote.plan.PlanJobFeignService;
import eu.isygoit.repository.*;
import eu.isygoit.service.impl.TimeTableService;
import eu.isygoit.service.plan.request.PlanMode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TimetablePlanGenerationServiceTest {

    private TimeTablePlanRunRepository runRepository;
    private TimeTableRepository timeTableRepository;
    private PlanJobFeignService planJobFeignService;
    private TimetablePlanRequestFactory requestFactory;
    private LocaleService localeService;
    private TimetablePlanGenerationService service;

    @BeforeEach
    void setUp() {
        runRepository = mock(TimeTablePlanRunRepository.class);
        timeTableRepository = mock(TimeTableRepository.class);
        planJobFeignService = mock(PlanJobFeignService.class);
        requestFactory = mock(TimetablePlanRequestFactory.class);
        localeService = mock(LocaleService.class);
        when(localeService.getMessage(anyString(), any(Locale.class))).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Locale locale = invocation.getArgument(1);
            return switch (key) {
                case "timetable.plan.generation.validation.summary" -> "localized-summary-" + locale.getLanguage();
                case "timetable.plan.generation.validation.errorPrefix" ->
                        "localized-error-{0}-" + locale.getLanguage();
                case "timetable.plan.generation.validation.issue.unknownReference" ->
                        "localized-unknown-reference-" + locale.getLanguage();
                case "timetable.plan.generation.validation.howToFix" -> "localized-how-to-fix-" + locale.getLanguage();
                default -> key;
            };
        });
        service = new TimetablePlanGenerationService(runRepository, mock(SchoolYearRepository.class),
                mock(SchoolClassRepository.class), mock(RoomRepository.class), mock(TeacherRepository.class),
                timeTableRepository, planJobFeignService, mock(TimeTableService.class), requestFactory,
                mock(TimetablePlanDiagnosis.class), new ObjectMapper(), localeService);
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
        when(requestFactory.createWithProfile("school-a", input, PlanMode.FULL))
                .thenReturn(new TimetablePlanRequestFactory.BuiltPlanningRequest(generated, "balanced"));
        when(planJobFeignService.validate(generated)).thenReturn(ResponseEntity.ok(report));

        TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                () -> service.generate("school-a", input));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getHttpStatus());
        assertEquals("timetable.plan.error.request.planValidation", exception.getMsgLocale());
        assertTrue(exception.getMessage().contains("tasks[0].requirements[0].selector"));
        assertTrue(exception.getMessage().contains("Use an identifier that exists"));
        verify(planJobFeignService).validate(generated);
        verify(planJobFeignService, never()).submit(any(PlanningRequest.class));
        verify(planJobFeignService, never()).createScenario(any(PlanScenarioCreateRequest.class));
    }

    @Test
    void generateCreatesCoreScenarioAndSubmitsTheJobIntoIt() {
        TimeTablePlanGenerationRequestDto input =
                new TimeTablePlanGenerationRequestDto("2026-2027", null, "request-3");
        PlanningRequest generated = new PlanningRequest(
                new PlanningMeta(input.getClientRef(), "2.0", "school-timetable", "en", "UTC"),
                null, null, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), null, null);
        ValidationReportDto report = new ValidationReportDto();
        report.setValid(true);
        report.setNormalizedRequest(generated);
        PlanScenarioDto scenario = new PlanScenarioDto(77L, "SCN-77", "request-3", "hash", null, null);
        PlanJobDto job = PlanJobDto.builder().id(42L).scenarioId(77L).status(IEnumJobStatusCode.Types.CREATED)
                .message("Queued").build();
        when(runRepository.findByTenantAndClientRef("school-a", "request-3")).thenReturn(Optional.empty());
        when(requestFactory.createWithProfile("school-a", input, PlanMode.FULL))
                .thenReturn(new TimetablePlanRequestFactory.BuiltPlanningRequest(generated, "balanced"));
        when(planJobFeignService.validate(generated)).thenReturn(ResponseEntity.ok(report));
        when(planJobFeignService.createScenario(any(PlanScenarioCreateRequest.class)))
                .thenReturn(ResponseEntity.status(HttpStatus.CREATED).body(scenario));
        when(planJobFeignService.submitScenario(77L, generated)).thenReturn(ResponseEntity.accepted().body(job));
        when(runRepository.save(any(TimeTablePlanRun.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TimeTablePlanRunDto result = service.generate("school-a", input);

        assertEquals("77", result.getScenarioId());
        assertEquals("balanced", result.getProfile());
        verify(planJobFeignService).submitScenario(77L, generated);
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
                    .remediation("remediation supplied by Plan")
                    .build()));
            when(requestFactory.createWithProfile("school-a", input, PlanMode.FULL))
                    .thenReturn(new TimetablePlanRequestFactory.BuiltPlanningRequest(generated, "balanced"));
            when(planJobFeignService.validate(generated)).thenReturn(ResponseEntity.ok(report));

            TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                    () -> service.generate("school-a", input));

            String language = locale.startsWith("fr") ? "fr" : "ar";
            assertTrue(exception.getMessage().contains("localized-summary-" + language));
            assertTrue(exception.getMessage().contains("localized-error-1-" + language));
            assertTrue(exception.getMessage().contains("localized-unknown-reference-" + language));
            assertTrue(exception.getMessage().contains("localized-how-to-fix-" + language));
            assertTrue(exception.getMessage().contains("remediation supplied by Plan"));
            verify(localeService).getMessage("timetable.plan.generation.validation.summary",
                    Locale.forLanguageTag(locale));
        }
    }

    @Test
    void planTimetablesReturnsPersistedSchedulesWithoutFetchingThePlanResultAgain() {
        TimeTablePlanRun run = existingRun("2026-2027");
        run.setAppliedAt(Instant.now());
        run.setStatus("SUCCEEDED");
        when(runRepository.findByTenantAndId("school-a", 1L)).thenReturn(Optional.of(run));
        eu.isygoit.model.TimeTable timetable = mock(eu.isygoit.model.TimeTable.class);
        when(timetable.getStatus()).thenReturn(eu.isygoit.enums.IEnumTimetableStatus.Types.DRAFT);
        when(timeTableRepository.findByTenantAndPlanningRunIdWithSlots("school-a", 1L))
                .thenReturn(List.of(timetable));

        assertEquals(List.of(timetable), service.findTimetablesForRun("school-a", 1L));
        verify(timeTableRepository).findByTenantAndPlanningRunIdWithSlots("school-a", 1L);
        verifyNoInteractions(planJobFeignService);
    }

    @Test
    void restoringExistingDraftsRequiresExplicitReplacementConfirmation() {
        TimeTablePlanRun run = existingRun("2026-2027");
        run.setStatus("SUCCEEDED");
        when(runRepository.findByTenantAndId("school-a", 1L)).thenReturn(Optional.of(run));
        eu.isygoit.model.TimeTable timetable = mock(eu.isygoit.model.TimeTable.class);
        when(timetable.getStatus()).thenReturn(eu.isygoit.enums.IEnumTimetableStatus.Types.DRAFT);
        when(timeTableRepository.findByTenantAndPlanningRunIdWithSlots("school-a", 1L))
                .thenReturn(List.of(timetable));

        TimetablePlanException exception = assertThrows(TimetablePlanException.class,
                () -> service.restoreTimetables("school-a", 1L, false));

        assertEquals(HttpStatus.CONFLICT, exception.getHttpStatus());
        assertEquals("timetable.plan.error.plan.result.confirmReplace", exception.getMsgLocale());
        verifyNoInteractions(planJobFeignService);
    }

    @Test
    void planTimetablesDoesNotQuerySchedulesWhileRunIsPending() {
        when(runRepository.findByTenantAndId("school-a", 1L))
                .thenReturn(Optional.of(existingRun("2026-2027")));

        assertEquals(List.of(), service.findTimetablesForRun("school-a", 1L));
        verifyNoInteractions(timeTableRepository);
    }

    @Test
    void refreshUsesLightweightStatusAndPersistsProgress() {
        TimeTablePlanRun run = existingRun("2026-2027");
        when(runRepository.lockByTenantAndId("school-a", 1L)).thenReturn(Optional.of(run));
        when(runRepository.save(any(TimeTablePlanRun.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PlanJobStatusDto status = new PlanJobStatusDto(
                42L, "job-42", IEnumJobStatusCode.Types.SOLVING, "cp_sat",
                Instant.now(), Instant.now(), null, null, "Solving", false, null, 42.0,
                new PlanJobStatusDto.Progress("SEARCH", 1, 3, 42.0, 40.0, 0.05, 2_000), 1);
        when(planJobFeignService.getStatus(42L)).thenReturn(ResponseEntity.ok(status));

        TimeTablePlanRunDto result = service.refresh("school-a", 1L);

        assertEquals("SOLVING", result.getStatus());
        assertEquals("SEARCH", result.getProgress().phase());
        assertEquals(3, result.getProgress().solutions());
        assertEquals(42.0, result.getObjective());
        verify(planJobFeignService).getStatus(42L);
        verify(planJobFeignService, never()).findById(42L);
    }

    @Test
    void uiRunEndpointThrottlesPlanStatusReadsToTwoSeconds() {
        TimeTablePlanRun run = existingRun("2026-2027");
        when(runRepository.findByTenantAndId("school-a", 1L)).thenReturn(Optional.of(run));
        when(runRepository.lockByTenantAndId("school-a", 1L)).thenReturn(Optional.of(run));
        when(runRepository.save(any(TimeTablePlanRun.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PlanJobStatusDto status = new PlanJobStatusDto(
                42L, "job-42", IEnumJobStatusCode.Types.SOLVING, "cp_sat",
                Instant.now(), Instant.now(), null, null, "Solving", false, null, null, null, 1);
        when(planJobFeignService.getStatus(42L)).thenReturn(ResponseEntity.ok(status));

        service.getRunForUi("school-a", 1L);
        service.getRunForUi("school-a", 1L);

        verify(planJobFeignService, times(1)).getStatus(42L);
    }

    private TimeTablePlanRun existingRun(String schoolYear) {
        TimeTablePlanRun run = new TimeTablePlanRun();
        run.setId(1L);
        run.setSchoolYear(schoolYear);
        run.setClientRef("request-1");
        run.setPlanJobId(42L);
        run.setStatus("CREATED");
        return run;
    }
}
