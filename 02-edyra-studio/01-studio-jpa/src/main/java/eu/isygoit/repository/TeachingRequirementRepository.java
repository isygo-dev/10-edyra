package eu.isygoit.repository;

import eu.isygoit.model.TeachingRequirement;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeachingRequirementRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<TeachingRequirement, Long> {

    @Query("select r from TeachingRequirement r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(r.code) = lower(coalesce(:code, ''))")
    Optional<TeachingRequirement> findByTenantAndCode(@Param("tenant") String tenant,
                                                      @Param("code") String code);

    @Query("select r from TeachingRequirement r where lower(r.tenant) = lower(coalesce(:tenant, '')) and r.id = :id")
    Optional<TeachingRequirement> findByTenantAndId(@Param("tenant") String tenant, @Param("id") Long id);

    @Query("select r from TeachingRequirement r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(r.schoolYear) = lower(coalesce(:schoolYear, '')) order by r.code")
    List<TeachingRequirement> findAllByTenantAndSchoolYear(@Param("tenant") String tenant,
                                                           @Param("schoolYear") String schoolYear);
}
