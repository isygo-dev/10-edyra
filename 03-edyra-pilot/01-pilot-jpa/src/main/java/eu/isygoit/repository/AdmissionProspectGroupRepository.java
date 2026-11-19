package eu.isygoit.repository;

import eu.isygoit.model.AdmissionProspectGroup;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdmissionProspectGroupRepository extends JpaPagingAndSortingTenantAssignableRepository<AdmissionProspectGroup, Long> {

    Optional<AdmissionProspectGroup> findByIdAndTenantIgnoreCase(Long id, String tenant);
}
