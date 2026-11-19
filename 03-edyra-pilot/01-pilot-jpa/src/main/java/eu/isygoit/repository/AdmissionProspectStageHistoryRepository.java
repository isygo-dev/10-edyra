package eu.isygoit.repository;

import eu.isygoit.model.AdmissionProspectStageHistory;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdmissionProspectStageHistoryRepository
        extends JpaPagingAndSortingTenantAssignableRepository<AdmissionProspectStageHistory, Long> {

    List<AdmissionProspectStageHistory> findByProspectIdAndTenantIgnoreCaseOrderByChangedAtDesc(
            Long prospectId, String tenant);

    void deleteByProspectIdAndTenantIgnoreCase(Long prospectId, String tenant);
}
