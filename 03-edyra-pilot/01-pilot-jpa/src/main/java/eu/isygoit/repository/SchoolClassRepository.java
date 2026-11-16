package eu.isygoit.repository;

import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface SchoolClassRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolClass, Long> {

    /**
     * Name of the class with this business code (empty when unknown), for displaying "name (code)".
     */
    @Query("select c.name from SchoolClass c where lower(c.tenant) = lower(coalesce(:tenant, '')) and c.code = :code")
    List<String> findNameByCode(@Param("tenant") String tenant, @Param("code") String code);

    /**
     * Name of the school level of the class with this code (empty when unknown).
     */
    @Query("select l.name from SchoolClass c, SchoolLevel l where lower(c.tenant) = lower(coalesce(:tenant, '')) "
            + "and c.code = :code and l.code = c.schoolLevel and lower(l.tenant) = lower(c.tenant)")
    List<String> findLevelNameByClassCode(@Param("tenant") String tenant, @Param("code") String code);

    @Query("select c from SchoolClass c where lower(c.tenant) = lower(coalesce(:tenant, '')) and lower(c.code) = lower(coalesce(:code, ''))")
    @Transactional(readOnly = true)
    Optional<SchoolClass> findByTenantAndCode(@Param("tenant") String tenant, @Param("code") String code);

    @Query("select c from SchoolClass c where lower(c.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(c.schoolYear) = lower(coalesce(:schoolYear, ''))")
    List<SchoolClass> findByTenantAndSchoolYear(@Param("tenant") String tenant,
                                                @Param("schoolYear") String schoolYear);

    @Query("select c from SchoolClass c where lower(c.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(c.schoolYear) = lower(coalesce(:schoolYear, '')) and lower(c.code) in :codes")
    List<SchoolClass> findByTenantYearAndCodes(@Param("tenant") String tenant,
                                               @Param("schoolYear") String schoolYear,
                                               @Param("codes") Set<String> normalizedCodes);

    @Query("SELECT COUNT(c) FROM SchoolClass c WHERE lower(c.tenant) = lower(coalesce(:tenant, '')) AND c.status = 'ACTIVE'")
    long countActiveByTenant(@Param("tenant") String tenant);

    @Query("SELECT c.code AS code, c.name AS name, c.schoolLevel AS schoolLevel, " +
            "l.name AS schoolLevelName, c.maxStudents AS classCapacity, l.capacity AS levelCapacity " +
            "FROM SchoolClass c LEFT JOIN SchoolLevel l " +
            "ON lower(l.tenant) = lower(c.tenant) AND l.code = c.schoolLevel " +
            "WHERE lower(c.tenant) = lower(coalesce(:tenant, '')) AND c.schoolYear = :schoolYear " +
            "AND c.status = :status ORDER BY c.schoolLevel, c.name, c.code")
    List<CapacityClassView> findCapacityClasses(@Param("tenant") String tenant,
                                                @Param("schoolYear") String schoolYear,
                                                @Param("status") IEnumClassStatus.Types status);

    interface CapacityClassView {
        String getCode();

        String getName();

        String getSchoolLevel();

        String getSchoolLevelName();

        Integer getClassCapacity();

        Integer getLevelCapacity();
    }
}