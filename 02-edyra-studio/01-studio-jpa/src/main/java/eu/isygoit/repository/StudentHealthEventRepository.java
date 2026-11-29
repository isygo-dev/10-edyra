package eu.isygoit.repository;

import eu.isygoit.model.StudentHealthEvent;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StudentHealthEventRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<StudentHealthEvent, Long> {

    @Query("SELECT h FROM StudentHealthEvent h WHERE lower(h.tenant) = lower(coalesce(:tenant, '')) " +
            "AND h.followUpDate IS NOT NULL AND h.followUpDate <= :date AND h.status <> 'CLOSED'")
    List<StudentHealthEvent> findOverdueFollowUpsForDailyBrief(@Param("tenant") String tenant,
                                                               @Param("date") LocalDate date);
}
