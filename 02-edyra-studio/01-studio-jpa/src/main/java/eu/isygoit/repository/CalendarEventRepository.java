package eu.isygoit.repository;

import eu.isygoit.model.CalendarEvent;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CalendarEventRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<CalendarEvent, Long> {

    @Query("SELECT e FROM CalendarEvent e WHERE lower(e.tenant) = lower(coalesce(:tenant, '')) " +
            "AND e.startTime < :dayEnd " +
            "AND (e.endTime >= :dayStart OR (e.endTime IS NULL AND e.startTime >= :dayStart)) " +
            "AND e.status <> 'CANCELLED'")
    List<CalendarEvent> findRelevantForDailyBrief(@Param("tenant") String tenant,
                                                  @Param("dayStart") LocalDateTime dayStart,
                                                  @Param("dayEnd") LocalDateTime dayEnd);
}