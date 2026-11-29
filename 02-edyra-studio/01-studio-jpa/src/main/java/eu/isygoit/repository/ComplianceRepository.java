package eu.isygoit.repository;

import eu.isygoit.model.Compliance;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Compliance, Long> {

}