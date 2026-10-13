package eu.isygoit.repository;

import eu.isygoit.model.Incident;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IncidentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Incident, Long> {


}