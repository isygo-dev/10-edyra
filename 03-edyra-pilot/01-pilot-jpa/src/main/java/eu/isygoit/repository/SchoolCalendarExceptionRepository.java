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

    @Query("select e from SchoolCalendarException e where lower(e.tenant) = lower(:tenant) " +
            "and lower(e.schoolYear) = lower(:schoolYear) " +
            "and ((:site is null and e.site is null) or lower(e.site) = lower(:site)) " +
            "order by e.exceptionDate")
    List<SchoolCalendarException> findAllForScope(@Param("tenant") String tenant,
                                                  @Param("schoolYear") String schoolYear,
                                                  @Param("site") String site);

    @Modifying
    @Query("delete from SchoolCalendarException e where lower(e.tenant) = lower(:tenant) " +
            "and lower(e.schoolYear) = lower(:schoolYear) " +
            "and ((:site is null and e.site is null) or lower(e.site) = lower(:site))")
    void deleteAllForScope(@Param("tenant") String tenant,
                           @Param("schoolYear") String schoolYear,
                           @Param("site") String site);
}
