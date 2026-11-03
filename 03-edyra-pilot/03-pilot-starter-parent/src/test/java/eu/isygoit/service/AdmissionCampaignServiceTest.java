package eu.isygoit.service;

import eu.isygoit.dto.data.AdmissionContactUpdateDto;
import eu.isygoit.dto.data.AdmissionProspectCreateDto;
import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.model.AdmissionProspect;
import eu.isygoit.model.AdmissionStageEvent;
import eu.isygoit.repository.AdmissionProspectRepository;
import eu.isygoit.repository.AdmissionStageEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdmissionCampaignServiceTest {

    @Mock
    private AdmissionProspectRepository prospectRepository;
    @Mock
    private AdmissionStageEventRepository eventRepository;
    @InjectMocks
    private AdmissionCampaignService service;

    @Test
    void analysisCountsUniqueProspectsPerStageWithinTheSelectedPopulation() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);
        AdmissionProspect first = prospect(1L, "2026", "Web", "Open day", from);
        AdmissionProspect second = prospect(2L, "2026", "Web", "Open day", from.plusDays(1));
        when(prospectRepository.findByTenantIgnoreCaseAndCohortAndInquiryDateBetween(
                "school-a", "2026", from, to)).thenReturn(List.of(first, second));
        when(eventRepository
                .findByTenantIgnoreCaseAndProspectIdInAndChangedAtLessThanEqualOrderByChangedAtAscIdAsc(
                        anyString(), anyCollection(), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        event(1L, null, IEnumAdmissionStage.REQUEST, 1),
                        event(2L, null, IEnumAdmissionStage.REQUEST, 2),
                        event(1L, IEnumAdmissionStage.REQUEST, IEnumAdmissionStage.REQUEST, 3),
                        event(1L, IEnumAdmissionStage.REQUEST, IEnumAdmissionStage.VISIT, 4),
                        event(2L, IEnumAdmissionStage.REQUEST, IEnumAdmissionStage.VISIT, 5),
                        event(1L, IEnumAdmissionStage.VISIT, IEnumAdmissionStage.APPLICATION, 6),
                        event(2L, IEnumAdmissionStage.REQUEST, IEnumAdmissionStage.APPLICATION, 7)));

        var result = service.analyze("school-a", from, to, "2026");

        assertEquals(2, result.getPopulation());
        assertEquals(1, result.getBreakdown().size());
        var funnel = result.getBreakdown().get(0);
        assertEquals(2, funnel.getProspectCount());
        assertEquals(2, funnel.getStages().get(0).getReachedCount());
        assertEquals(2, funnel.getStages().get(1).getReachedCount());
        assertEquals(2, funnel.getStages().get(2).getReachedCount());
        assertEquals(100.0, funnel.getStages().get(1).getConversionFromPreviousPercent());
        assertEquals(50.0, funnel.getStages().get(2).getConversionFromPreviousPercent());
        assertFalse(result.isFinancialMetricsAvailable());
        verify(eventRepository, times(1))
                .findByTenantIgnoreCaseAndProspectIdInAndChangedAtLessThanEqualOrderByChangedAtAscIdAsc(
                        anyString(), anyCollection(), any(LocalDateTime.class));
    }

    @Test
    void revokingContactConsentDeletesContactDetailsAndDoesNotReturnThem() {
        AdmissionProspect prospect = prospect(3L, "2026", "Referral", "Parents", LocalDate.now());
        prospect.setContactConsent(true);
        prospect.setApplicantName("Applicant");
        prospect.setContactEmail("applicant@example.test");
        prospect.setContactPhone("+33123456789");
        prospect.setContactPreference(IEnumAdmissionContactPreference.EMAIL);
        prospect.setConsentDate(LocalDateTime.now());
        when(prospectRepository.findByIdAndTenantIgnoreCase(3L, "school-a")).thenReturn(Optional.of(prospect));
        when(prospectRepository.save(any(AdmissionProspect.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(eventRepository.findByTenantIgnoreCaseAndProspectIdOrderByChangedAtAscIdAsc("school-a", 3L))
                .thenReturn(List.of());

        var result = service.updateContact("school-a", 3L,
                new AdmissionContactUpdateDto(false, "Applicant", "applicant@example.test",
                        "+33123456789", IEnumAdmissionContactPreference.EMAIL)).orElseThrow();

        assertFalse(result.getContactConsent());
        assertNull(result.getApplicantName());
        assertNull(result.getContactEmail());
        assertNull(result.getContactPhone());
        assertNull(result.getConsentDate());
        assertEquals(IEnumAdmissionContactPreference.NONE, result.getContactPreference());
        assertNull(prospect.getApplicantName());
        assertNull(prospect.getContactEmail());
    }

    @Test
    void creatingProspectStartsAtRequestAndRecordsInitialStage() {
        when(prospectRepository.save(any(AdmissionProspect.class))).thenAnswer(invocation -> {
            AdmissionProspect prospect = invocation.getArgument(0);
            prospect.setId(9L);
            return prospect;
        });
        when(eventRepository.save(any(AdmissionStageEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(eventRepository.findByTenantIgnoreCaseAndProspectIdOrderByChangedAtAscIdAsc("school-a", 9L))
                .thenReturn(List.of());

        var result = service.createProspect("school-a",
                new AdmissionProspectCreateDto("2026", "Website", "Landing page",
                        LocalDate.of(2026, 10, 3), "Applicant", "applicant@example.test",
                        null, IEnumAdmissionContactPreference.EMAIL, false), "admissions-user");

        assertEquals(IEnumAdmissionStage.REQUEST, result.getCurrentStage());
        assertFalse(result.getContactConsent());
        assertNull(result.getApplicantName());
        verify(eventRepository).save(any(AdmissionStageEvent.class));
    }

    @Test
    void changingToTheCurrentStageDoesNotCreateDuplicateHistory() {
        AdmissionProspect prospect = prospect(4L, "2026", "Website", "Landing page", LocalDate.now());
        when(prospectRepository.findByIdAndTenantIgnoreCase(4L, "school-a"))
                .thenReturn(Optional.of(prospect));
        when(prospectRepository.save(any(AdmissionProspect.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(eventRepository.findByTenantIgnoreCaseAndProspectIdOrderByChangedAtAscIdAsc("school-a", 4L))
                .thenReturn(List.of());

        service.changeStage("school-a", 4L, IEnumAdmissionStage.VISIT, "admissions-user").orElseThrow();
        service.changeStage("school-a", 4L, IEnumAdmissionStage.VISIT, "admissions-user").orElseThrow();

        verify(eventRepository, times(1)).save(any(AdmissionStageEvent.class));
    }

    private AdmissionProspect prospect(Long id, String cohort, String source, String campaign, LocalDate inquiryDate) {
        return AdmissionProspect.builder()
                .id(id).tenant("school-a").cohort(cohort).source(source).campaign(campaign)
                .inquiryDate(inquiryDate).currentStage(IEnumAdmissionStage.REQUEST).build();
    }

    private AdmissionStageEvent event(Long prospectId, IEnumAdmissionStage fromStage,
                                      IEnumAdmissionStage toStage, int day) {
        return AdmissionStageEvent.builder()
                .id((long) day).tenant("school-a").prospectId(prospectId).fromStage(fromStage).toStage(toStage)
                .changedAt(LocalDateTime.of(2026, 1, day, 9, 0)).build();
    }
}
