package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.enums.IEnumProspectConsentType;
import eu.isygoit.model.AdmissionProspectConsentEvent;
import eu.isygoit.repository.AdmissionProspectConsentEventRepository;
import eu.isygoit.service.IAdmissionProspectConsentEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@Transactional
@InjectRepository(value = AdmissionProspectConsentEventRepository.class)
public class AdmissionProspectConsentEventService
        extends CrudTenantService<Long, AdmissionProspectConsentEvent, AdmissionProspectConsentEventRepository>
        implements IAdmissionProspectConsentEventService {

    @Override
    public AdmissionProspectConsentEvent recordConsent(String tenant, Long prospectId,
                                                       IEnumProspectConsentType.Types consentType,
                                                       boolean granted, String channel, String sourceIp) {
        return create(tenant, AdmissionProspectConsentEvent.builder()
                .prospectId(prospectId)
                .consentType(consentType)
                .granted(granted)
                .channel(AdmissionProspectService.truncate(channel, 30))
                .sourceIp(AdmissionProspectService.truncate(sourceIp, 45))
                .occurredAt(LocalDateTime.now())
                .build());
    }

    @Override
    public List<AdmissionProspectConsentEvent> trailFor(String tenant, Long prospectId) {
        return repository().findByProspectIdAndTenantIgnoreCaseOrderByOccurredAtDesc(prospectId, tenant);
    }
}
