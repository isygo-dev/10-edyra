package eu.isygoit.repository;

import eu.isygoit.model.Project;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Project, Long> {

    @Query("SELECT COUNT(p) FROM Project p WHERE lower(p.tenant) = lower(coalesce(:tenant, '')) " +
            "AND p.status = 'IN_PROGRESS'")
    long countActiveByTenant(@Param("tenant") String tenant);

    @Query("SELECT AVG(p.progress) FROM Project p WHERE lower(p.tenant) = lower(coalesce(:tenant, '')) " +
            "AND p.status = 'IN_PROGRESS'")
    Double averageProgressByTenant(@Param("tenant") String tenant);
}