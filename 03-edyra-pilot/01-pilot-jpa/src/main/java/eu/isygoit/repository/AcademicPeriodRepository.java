package eu.isygoit.repository;

import eu.isygoit.model.AcademicPeriod;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicPeriodRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<AcademicPeriod, Long> {

    @Query("select p from AcademicPeriod p where lower(p.tenant) = lower(coalesce(:tenant, '')) and lower(p.code) = lower(coalesce(:code, ''))")
    Optional<AcademicPeriod> findByTenantAndCode(@Param("tenant") String tenant, @Param("code") String code);

    @Query("select p from AcademicPeriod p where lower(p.tenant) = lower(coalesce(:tenant, ''))")
    List<AcademicPeriod> findAllByTenant(@Param("tenant") String tenant);
}
