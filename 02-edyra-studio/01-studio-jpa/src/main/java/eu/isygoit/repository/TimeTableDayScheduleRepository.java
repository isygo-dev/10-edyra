package eu.isygoit.repository;

import eu.isygoit.model.TimeTableDaySchedule;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimeTableDayScheduleRepository extends JpaRepository<TimeTableDaySchedule, Long> {

    @EntityGraph(attributePaths = "breaks")
    @Query("select d from TimeTableDaySchedule d where lower(d.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(d.configuration) = lower(coalesce(:configuration, ''))")
    List<TimeTableDaySchedule> findAllForConfiguration(@Param("tenant") String tenant,
                                                       @Param("configuration") String configuration);

    @Modifying
    @Query("delete from TimeTableDaySchedule d where lower(d.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(d.configuration) = lower(coalesce(:configuration, ''))")
    void deleteAllForConfiguration(@Param("tenant") String tenant,
                                   @Param("configuration") String configuration);
}
