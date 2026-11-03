package eu.isygoit.service;

import eu.isygoit.dto.data.AdmissionCampaignAnalysisDto;
import eu.isygoit.dto.data.AdmissionContactUpdateDto;
import eu.isygoit.dto.data.AdmissionProspectCreateDto;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.dto.data.AdmissionStageHistoryDto;
import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.model.AdmissionProspect;
import eu.isygoit.model.AdmissionStageEvent;
import eu.isygoit.repository.AdmissionProspectRepository;
import eu.isygoit.repository.AdmissionStageEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdmissionCampaignService {

    private final AdmissionProspectRepository prospectRepository;
    private final AdmissionStageEventRepository eventRepository;

    @Transactional
    public AdmissionProspectDto createProspect(String tenant, AdmissionProspectCreateDto request, String actor) {
        AdmissionProspect prospect = AdmissionProspect.builder()
                .tenant(tenant)
                .cohort(required(request.getCohort(), "cohort"))
                .source(required(request.getSource(), "source"))
                .campaign(required(request.getCampaign(), "campaign"))
                .inquiryDate(Optional.ofNullable(request.getInquiryDate())
                        .orElseThrow(() -> new IllegalArgumentException("inquiryDate is required")))
                .currentStage(IEnumAdmissionStage.REQUEST)
                .build();
        applyContactConsent(prospect, request.getContactConsent(), request.getApplicantName(),
                request.getContactEmail(), request.getContactPhone(), request.getContactPreference(), true);
        prospect = prospectRepository.save(prospect);
        recordStage(prospect, null, IEnumAdmissionStage.REQUEST, actor);
        return toDto(prospect, historyFor(tenant, prospect.getId()));
    }

    public Optional<AdmissionProspectDto> getProspect(String tenant, Long id) {
        return prospectRepository.findByIdAndTenantIgnoreCase(id, tenant)
                .map(prospect -> toDto(prospect, historyFor(tenant, id)));
    }

    @Transactional
    public Optional<AdmissionProspectDto> updateContact(
            String tenant, Long id, AdmissionContactUpdateDto request) {
        return prospectRepository.findByIdAndTenantIgnoreCase(id, tenant).map(prospect -> {
            boolean wasConsented = Boolean.TRUE.equals(prospect.getContactConsent());
            boolean consent = Boolean.TRUE.equals(request.getContactConsent());
            applyContactConsent(prospect, consent, request.getApplicantName(), request.getContactEmail(),
                    request.getContactPhone(), request.getContactPreference(), !wasConsented);
            prospectRepository.save(prospect);
            return toDto(prospect, historyFor(tenant, id));
        });
    }

    @Transactional
    public Optional<AdmissionProspectDto> changeStage(
            String tenant, Long id, IEnumAdmissionStage stage, String actor) {
        if (stage == null) {
            throw new IllegalArgumentException("stage is required");
        }
        return prospectRepository.findByIdAndTenantIgnoreCase(id, tenant).map(prospect -> {
            IEnumAdmissionStage from = prospect.getCurrentStage();
            if (from != stage) {
                prospect.setCurrentStage(stage);
                prospectRepository.save(prospect);
                recordStage(prospect, from, stage, actor);
            }
            return toDto(prospect, historyFor(tenant, id));
        });
    }

    public AdmissionCampaignAnalysisDto analyze(String tenant, LocalDate from, LocalDate to, String cohort) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("A valid analysis period is required");
        }
        List<AdmissionProspect> prospects = StringUtils.hasText(cohort)
                ? prospectRepository.findByTenantIgnoreCaseAndCohortAndInquiryDateBetween(
                        tenant, cohort.trim(), from, to)
                : prospectRepository.findByTenantIgnoreCaseAndInquiryDateBetween(tenant, from, to);
        if (prospects.isEmpty()) {
            return emptyAnalysis(from, to, cohort);
        }

        List<Long> prospectIds = prospects.stream().map(AdmissionProspect::getId).toList();
        List<AdmissionStageEvent> events = eventRepository
                .findByTenantIgnoreCaseAndProspectIdInAndChangedAtLessThanEqualOrderByChangedAtAscIdAsc(
                        tenant, prospectIds, to.atTime(LocalTime.MAX));
        Map<Long, Set<IEnumAdmissionStage>> reachedStages = new LinkedHashMap<>();
        Map<Long, Set<IEnumAdmissionStage>> convertedStagesByProspect = new LinkedHashMap<>();
        for (AdmissionStageEvent event : events) {
            if (event.getToStage() != null) {
                reachedStages.computeIfAbsent(event.getProspectId(), ignored -> new TreeSet<>(
                        Comparator.comparingInt(IEnumAdmissionStage::ordinal))).add(event.getToStage());
                if (event.getFromStage() != null
                        && event.getToStage().ordinal() == event.getFromStage().ordinal() + 1) {
                    convertedStagesByProspect.computeIfAbsent(event.getProspectId(), ignored -> new TreeSet<>(
                            Comparator.comparingInt(IEnumAdmissionStage::ordinal))).add(event.getToStage());
                }
            }
        }

        Map<BreakdownKey, FunnelAccumulator> grouped = new LinkedHashMap<>();
        for (AdmissionProspect prospect : prospects) {
            BreakdownKey key = new BreakdownKey(prospect.getCohort(), prospect.getSource(), prospect.getCampaign());
            FunnelAccumulator funnel = grouped.computeIfAbsent(key, ignored -> new FunnelAccumulator());
            funnel.prospectIds.add(prospect.getId());
            for (IEnumAdmissionStage stage : reachedStages.getOrDefault(prospect.getId(), Set.of())) {
                funnel.reachedByStage.get(stage).add(prospect.getId());
            }
            for (IEnumAdmissionStage stage :
                    convertedStagesByProspect.getOrDefault(prospect.getId(), Set.of())) {
                funnel.convertedFromPrevious.get(stage).add(prospect.getId());
            }
        }

        List<AdmissionCampaignAnalysisDto.CampaignSourceFunnel> breakdown = grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(BreakdownKey::cohort)
                        .thenComparing(BreakdownKey::source).thenComparing(BreakdownKey::campaign)))
                .map(entry -> entry.getValue().toDto(entry.getKey()))
                .toList();
        return AdmissionCampaignAnalysisDto.builder()
                .periodStart(from)
                .periodEnd(to)
                .cohort(StringUtils.hasText(cohort) ? cohort.trim() : null)
                .population(prospects.stream().map(AdmissionProspect::getId).distinct().count())
                .breakdown(breakdown)
                .financialMetricsAvailable(false)
                .build();
    }

    private AdmissionCampaignAnalysisDto emptyAnalysis(LocalDate from, LocalDate to, String cohort) {
        return AdmissionCampaignAnalysisDto.builder()
                .periodStart(from)
                .periodEnd(to)
                .cohort(StringUtils.hasText(cohort) ? cohort.trim() : null)
                .population(0)
                .breakdown(List.of())
                .financialMetricsAvailable(false)
                .build();
    }

    private List<AdmissionStageHistoryDto> historyFor(String tenant, Long prospectId) {
        return eventRepository.findByTenantIgnoreCaseAndProspectIdOrderByChangedAtAscIdAsc(tenant, prospectId)
                .stream()
                .map(event -> AdmissionStageHistoryDto.builder()
                        .fromStage(event.getFromStage())
                        .toStage(event.getToStage())
                        .changedAt(event.getChangedAt())
                        .changedBy(event.getChangedBy())
                        .build())
                .toList();
    }

    private void recordStage(AdmissionProspect prospect, IEnumAdmissionStage from,
                             IEnumAdmissionStage to, String actor) {
        eventRepository.save(AdmissionStageEvent.builder()
                .tenant(prospect.getTenant())
                .prospectId(prospect.getId())
                .fromStage(from)
                .toStage(to)
                .changedAt(LocalDateTime.now())
                .changedBy(StringUtils.hasText(actor) ? actor : "system")
                .build());
    }

    private void applyContactConsent(AdmissionProspect prospect, Boolean requestedConsent, String name,
                                     String email, String phone, IEnumAdmissionContactPreference preference,
                                     boolean grant) {
        boolean consent = Boolean.TRUE.equals(requestedConsent);
        prospect.setContactConsent(consent);
        if (!consent) {
            prospect.setApplicantName(null);
            prospect.setContactEmail(null);
            prospect.setContactPhone(null);
            prospect.setContactPreference(IEnumAdmissionContactPreference.NONE);
            prospect.setConsentDate(null);
            return;
        }
        if (grant || prospect.getConsentDate() == null) {
            prospect.setConsentDate(LocalDateTime.now());
        }
        prospect.setApplicantName(optionalText(name));
        prospect.setContactEmail(optionalText(email));
        prospect.setContactPhone(optionalText(phone));
        prospect.setContactPreference(preference != null
                ? preference : IEnumAdmissionContactPreference.NONE);
    }

    private AdmissionProspectDto toDto(AdmissionProspect prospect, List<AdmissionStageHistoryDto> history) {
        boolean consent = Boolean.TRUE.equals(prospect.getContactConsent());
        return AdmissionProspectDto.builder()
                .id(prospect.getId())
                .cohort(prospect.getCohort())
                .source(prospect.getSource())
                .campaign(prospect.getCampaign())
                .inquiryDate(prospect.getInquiryDate())
                .currentStage(prospect.getCurrentStage())
                .contactConsent(consent)
                .consentDate(consent ? prospect.getConsentDate() : null)
                .applicantName(consent ? prospect.getApplicantName() : null)
                .contactEmail(consent ? prospect.getContactEmail() : null)
                .contactPhone(consent ? prospect.getContactPhone() : null)
                .contactPreference(consent ? prospect.getContactPreference() : IEnumAdmissionContactPreference.NONE)
                .history(history)
                .build();
    }

    private String required(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }

    private String optionalText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private record BreakdownKey(String cohort, String source, String campaign) {
    }

    private static class FunnelAccumulator {
        private final Set<Long> prospectIds = new TreeSet<>();
        private final Map<IEnumAdmissionStage, Set<Long>> reachedByStage = new EnumMap<>(IEnumAdmissionStage.class);
        private final Map<IEnumAdmissionStage, Set<Long>> convertedFromPrevious =
                new EnumMap<>(IEnumAdmissionStage.class);

        private FunnelAccumulator() {
            for (IEnumAdmissionStage stage : IEnumAdmissionStage.values()) {
                reachedByStage.put(stage, new TreeSet<>());
                convertedFromPrevious.put(stage, new TreeSet<>());
            }
        }

        private AdmissionCampaignAnalysisDto.CampaignSourceFunnel toDto(BreakdownKey key) {
            List<AdmissionCampaignAnalysisDto.StageMetric> stages = new ArrayList<>();
            long previousCount = 0;
            boolean first = true;
            for (IEnumAdmissionStage stage : IEnumAdmissionStage.values()) {
                long reached = reachedByStage.get(stage).size();
                Double conversion = first || previousCount == 0
                        ? null : convertedFromPrevious.get(stage).size() * 100.0 / previousCount;
                stages.add(AdmissionCampaignAnalysisDto.StageMetric.builder()
                        .stage(stage)
                        .reachedCount(reached)
                        .conversionFromPreviousPercent(conversion)
                        .build());
                previousCount = reached;
                first = false;
            }
            return AdmissionCampaignAnalysisDto.CampaignSourceFunnel.builder()
                    .cohort(key.cohort())
                    .source(key.source())
                    .campaign(key.campaign())
                    .prospectCount(prospectIds.size())
                    .stages(stages)
                    .build();
        }
    }
}
