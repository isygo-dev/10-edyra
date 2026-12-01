package eu.isygoit.repository;

import eu.isygoit.model.SchoolLevel;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;
import java.util.Set;

@Repository
public interface SchoolLevelRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolLevel, Long> {

    @Query("select l from SchoolLevel l where lower(l.tenant) = lower(coalesce(:tenant, '')) and lower(l.code) = lower(coalesce(:code, ''))")
    Optional<SchoolLevel> findByTenantAndCode(@Param("tenant") String tenant, @Param("code") String code);

    @Query("select l from SchoolLevel l where lower(l.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(l.code) in :codes")
    List<SchoolLevel> findByTenantAndLowerCodes(@Param("tenant") String tenant,
                                                @Param("codes") Set<String> normalizedCodes);
}