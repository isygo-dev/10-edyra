package eu.isygoit.repository;

import eu.isygoit.model.TeacherPlanningProfile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherPlanningProfileRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<TeacherPlanningProfile, Long> {

    @Query("SELECT p FROM TeacherPlanningProfile p "
            + "WHERE lower(p.tenant) = lower(coalesce(:tenant, '')) AND p.id = :id")
    Optional<TeacherPlanningProfile> findByTenantAndId(@Param("tenant") String tenant,
                                                       @Param("id") Long id);

    @Query("SELECT p FROM TeacherPlanningProfile p "
            + "WHERE lower(p.tenant) = lower(coalesce(:tenant, '')) AND lower(p.schoolYear) = lower(coalesce(:schoolYear, ''))")
    List<TeacherPlanningProfile> findAllWithRulesByTenantAndSchoolYear(
            @Param("tenant") String tenant,
            @Param("schoolYear") String schoolYear);
}
