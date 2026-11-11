package eu.isygoit.repository;

import eu.isygoit.model.SchoolYear;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolYearRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolYear, Long> {

    @Query("select y from SchoolYear y where lower(y.tenant) = lower(coalesce(:tenant, '')) and lower(y.code) = lower(coalesce(:code, ''))")
    Optional<SchoolYear> findByTenantAndCode(@Param("tenant") String tenant, @Param("code") String code);

    @Query("select y from SchoolYear y where lower(y.tenant) = lower(coalesce(:tenant, ''))")
    List<SchoolYear> findAllByTenant(@Param("tenant") String tenant);
}