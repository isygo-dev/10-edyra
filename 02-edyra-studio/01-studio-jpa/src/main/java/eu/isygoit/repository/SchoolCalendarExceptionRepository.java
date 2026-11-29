package eu.isygoit.repository;

import eu.isygoit.model.SchoolCalendarException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SchoolCalendarExceptionRepository extends JpaRepository<SchoolCalendarException, Long> {

    @Query("select e from SchoolCalendarException e where lower(e.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(e.schoolYear) = lower(coalesce(:schoolYear, '')) " +
            "and e.site is null " +
            "order by e.exceptionDate")
    List<SchoolCalendarException> findAllForSchoolScope(@Param("tenant") String tenant,
                                                        @Param("schoolYear") String schoolYear);

    @Query("select e from SchoolCalendarException e where lower(e.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(e.schoolYear) = lower(coalesce(:schoolYear, '')) " +
            "and lower(e.site) = lower(:site) order by e.exceptionDate")
    List<SchoolCalendarException> findAllForSiteScope(@Param("tenant") String tenant,
                                                      @Param("schoolYear") String schoolYear,
                                                      @Param("site") String site);

    @Modifying
    @Query("delete from SchoolCalendarException e where lower(e.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(e.schoolYear) = lower(coalesce(:schoolYear, '')) " +
            "and e.site is null")
    void deleteAllForSchoolScope(@Param("tenant") String tenant,
                                 @Param("schoolYear") String schoolYear);

    @Modifying
    @Query("delete from SchoolCalendarException e where lower(e.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(e.schoolYear) = lower(coalesce(:schoolYear, '')) " +
            "and lower(e.site) = lower(:site)")
    void deleteAllForSiteScope(@Param("tenant") String tenant,
                               @Param("schoolYear") String schoolYear,
                               @Param("site") String site);
}
