package eu.isygoit.repository;

import eu.isygoit.model.AdmissionProspectConsentEvent;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdmissionProspectConsentEventRepository
        extends JpaPagingAndSortingTenantAssignableRepository<AdmissionProspectConsentEvent, Long> {

    List<AdmissionProspectConsentEvent> findByProspectIdAndTenantIgnoreCaseOrderByOccurredAtDesc(
            Long prospectId, String tenant);

    void deleteByProspectIdAndTenantIgnoreCase(Long prospectId, String tenant);
}
