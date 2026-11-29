package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.model.AdmissionProspectStageHistory;
import eu.isygoit.repository.AdmissionProspectStageHistoryRepository;
import eu.isygoit.service.IAdmissionProspectStageHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@Transactional
@InjectRepository(value = AdmissionProspectStageHistoryRepository.class)
public class AdmissionProspectStageHistoryService
        extends CrudTenantService<Long, AdmissionProspectStageHistory, AdmissionProspectStageHistoryRepository>
        implements IAdmissionProspectStageHistoryService {

    @Override
    public AdmissionProspectStageHistory recordTransition(String tenant, Long prospectId,
                                                          IEnumAdmissionStage.Types fromStage,
                                                          IEnumAdmissionStage.Types toStage,
                                                          String changedBy, String reason) {
        return create(tenant, AdmissionProspectStageHistory.builder()
                .prospectId(prospectId)
                .fromStage(fromStage)
                .toStage(toStage)
                .changedAt(LocalDateTime.now())
                .changedBy(changedBy)
                .reason(AdmissionProspectService.truncate(reason, 500))
                .build());
    }

    @Override
    public List<AdmissionProspectStageHistory> historyFor(String tenant, Long prospectId) {
        return repository().findByProspectIdAndTenantIgnoreCaseOrderByChangedAtDesc(prospectId, tenant);
    }
}
