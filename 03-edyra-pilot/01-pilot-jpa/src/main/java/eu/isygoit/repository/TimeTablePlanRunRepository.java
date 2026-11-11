package eu.isygoit.repository;

import eu.isygoit.model.TimeTablePlanRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TimeTablePlanRunRepository extends JpaRepository<TimeTablePlanRun, Long> {

    @Query("select r from TimeTablePlanRun r where lower(r.tenant) = lower(coalesce(:tenant, '')) and r.id = :id")
    Optional<TimeTablePlanRun> findByTenantAndId(@Param("tenant") String tenant, @Param("id") Long id);

    @Query("select r from TimeTablePlanRun r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and r.clientRef = :clientRef")
    Optional<TimeTablePlanRun> findByTenantAndClientRef(@Param("tenant") String tenant,
                                                        @Param("clientRef") String clientRef);
}
