package eu.isygoit.repository;

import eu.isygoit.model.TimeTablePlanRun;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimeTablePlanRunRepository extends JpaRepository<TimeTablePlanRun, Long> {

    @Query("select r from TimeTablePlanRun r where lower(r.tenant) = lower(coalesce(:tenant, '')) and r.id = :id")
    Optional<TimeTablePlanRun> findByTenantAndId(@Param("tenant") String tenant, @Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from TimeTablePlanRun r where lower(r.tenant) = lower(coalesce(:tenant, '')) "
            + "and r.id = :id")
    Optional<TimeTablePlanRun> lockByTenantAndId(@Param("tenant") String tenant, @Param("id") Long id);

    @Query("select r from TimeTablePlanRun r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and r.clientRef = :clientRef")
    Optional<TimeTablePlanRun> findByTenantAndClientRef(@Param("tenant") String tenant,
                                                        @Param("clientRef") String clientRef);

    @Query("select r from TimeTablePlanRun r where r.tenant = :tenant and r.planJobId = :planJobId")
    Optional<TimeTablePlanRun> findByTenantAndPlanJobId(
            @Param("tenant") String tenant, @Param("planJobId") Long planJobId);

    @Query("select r from TimeTablePlanRun r "
            + "where r.status not in ('SUCCEEDED', 'INFEASIBLE', 'FAILED', 'CANCELLED', 'APPLY_FAILED') "
            + "and r.updateDate <= :staleBefore order by r.updateDate asc")
    List<TimeTablePlanRun> findRunsNeedingRefresh(
            @Param("staleBefore") LocalDateTime staleBefore, Pageable pageable);
}
