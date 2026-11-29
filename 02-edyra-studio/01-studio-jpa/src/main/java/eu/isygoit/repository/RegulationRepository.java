package eu.isygoit.repository;

import eu.isygoit.model.Regulation;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegulationRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Regulation, Long> {

}