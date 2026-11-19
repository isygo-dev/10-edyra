package eu.isygoit.repository;

import eu.isygoit.model.AdmissionProspectActivity;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdmissionProspectActivityRepository
        extends JpaPagingAndSortingTenantAssignableRepository<AdmissionProspectActivity, Long> {

    List<AdmissionProspectActivity> findByProspectIdAndTenantIgnoreCaseOrderByOccurredAtDesc(
            Long prospectId, String tenant);

    List<AdmissionProspectActivity> findByGroupIdAndTenantIgnoreCaseOrderByOccurredAtDesc(
            Long groupId, String tenant);

    void deleteByProspectIdAndTenantIgnoreCase(Long prospectId, String tenant);

    void deleteByGroupIdAndTenantIgnoreCase(Long groupId, String tenant);
}
