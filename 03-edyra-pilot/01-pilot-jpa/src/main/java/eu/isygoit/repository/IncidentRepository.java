package eu.isygoit.repository;

import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.model.Incident;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IncidentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Incident, Long> {

    List<Incident> findByTenantAndStatus(String tenant, IEnumIncidentStatus.Types status);

    List<Incident> findByTenantAndSeverity(String tenant, IEnumIncidentSeverity.Types severity);

    List<Incident> findByTenantAndReportedDateBetween(String tenant, LocalDateTime from, LocalDateTime to);
}