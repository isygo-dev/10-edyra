package eu.isygoit.repository;

import eu.isygoit.model.SchoolSite;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolSiteRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolSite, Long> {

    @Query("SELECT COUNT(s) FROM SchoolSite s WHERE lower(s.tenant) = lower(:tenant)")
    long countByTenant(@Param("tenant") String tenant);

    @Query("SELECT COUNT(s) FROM SchoolSite s WHERE lower(s.tenant) = lower(:tenant) " +
            "AND lower(s.code) = lower(:site)")
    long countByTenantAndCode(@Param("tenant") String tenant, @Param("site") String site);
}
