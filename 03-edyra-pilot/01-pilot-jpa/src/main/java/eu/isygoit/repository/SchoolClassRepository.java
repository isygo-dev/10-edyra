package eu.isygoit.repository;

import eu.isygoit.model.SchoolClass;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolClassRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolClass, Long> {

    @Query("SELECT COUNT(c) FROM SchoolClass c WHERE lower(c.tenant) = lower(:tenant) AND c.status = 'ACTIVE'")
    long countActiveByTenant(@Param("tenant") String tenant);
}