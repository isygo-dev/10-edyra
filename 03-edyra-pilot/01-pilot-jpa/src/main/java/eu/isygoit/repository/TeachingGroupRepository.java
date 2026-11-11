package eu.isygoit.repository;

import eu.isygoit.model.TeachingGroup;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface TeachingGroupRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<TeachingGroup, Long> {

    @EntityGraph(attributePaths = {"schoolClasses", "students"})
    @Query("select distinct g from TeachingGroup g where lower(g.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(g.code) = lower(coalesce(:code, ''))")
    Optional<TeachingGroup> findByTenantAndCodeWithMembers(@Param("tenant") String tenant,
                                                            @Param("code") String code);

    @EntityGraph(attributePaths = "schoolClasses")
    @Query("select distinct g from TeachingGroup g where lower(g.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(g.code) = lower(coalesce(:code, ''))")
    Optional<TeachingGroup> findByTenantAndCodeWithClasses(@Param("tenant") String tenant,
                                                            @Param("code") String code);

    @Query("select g from TeachingGroup g where lower(g.tenant) = lower(coalesce(:tenant, '')) and g.id = :id")
    Optional<TeachingGroup> findByTenantAndId(@Param("tenant") String tenant, @Param("id") Long id);

    @EntityGraph(attributePaths = {"schoolClasses", "students"})
    @Query("select distinct g from TeachingGroup g where lower(g.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(g.schoolYear) = lower(coalesce(:schoolYear, '')) order by g.code")
    List<TeachingGroup> findAllWithMembersByTenantAndSchoolYear(@Param("tenant") String tenant,
                                                                @Param("schoolYear") String schoolYear);
}
