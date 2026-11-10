package eu.isygoit.repository;

import eu.isygoit.model.SchoolYear;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SchoolYearRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolYear, Long> {

    @Query("select y from SchoolYear y where lower(y.tenant) = lower(:tenant) and lower(y.code) = lower(:code)")
    Optional<SchoolYear> findByTenantAndCode(@Param("tenant") String tenant, @Param("code") String code);
}