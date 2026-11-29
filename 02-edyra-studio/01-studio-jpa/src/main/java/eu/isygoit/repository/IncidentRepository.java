package eu.isygoit.repository;

import eu.isygoit.model.Incident;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Incident, Long> {

    @Query("SELECT COUNT(i) FROM Incident i WHERE lower(i.tenant) = lower(coalesce(:tenant, '')) AND i.status <> 'RESOLVED'")
    long countActiveIncidents(@Param("tenant") String tenant);

    @Query("SELECT i.severity as severity, COUNT(i) as count FROM Incident i WHERE lower(i.tenant) = lower(coalesce(:tenant, '')) GROUP BY i.severity")
    List<SeverityCountView> countBySeverity(@Param("tenant") String tenant);

    @Query("SELECT i FROM Incident i WHERE lower(i.tenant) = lower(coalesce(:tenant, '')) " +
            "AND i.status IN ('REPORTED', 'INVESTIGATING')")
    List<Incident> findOpenForDailyBrief(@Param("tenant") String tenant);

    interface SeverityCountView {
        String getSeverity();

        Long getCount();
    }
}