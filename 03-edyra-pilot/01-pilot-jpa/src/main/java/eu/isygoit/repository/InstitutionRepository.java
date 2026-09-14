package eu.isygoit.repository;

import eu.isygoit.model.Institution;
import eu.isygoit.model.InstitutionProfile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InstitutionRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Institution, Long> {

}