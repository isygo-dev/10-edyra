package eu.isygoit.repository;

import eu.isygoit.model.TimetableChangeHistory;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimetableChangeHistoryRepository
        extends JpaPagingAndSortingTenantAssignableRepository<TimetableChangeHistory, Long> {

    @Query("select h from TimetableChangeHistory h where lower(h.tenant) = lower(coalesce(:tenant, '')) " +
            "and h.timetableCode = :timetableCode order by h.changedAt desc")
    List<TimetableChangeHistory> findByTenantAndTimetableCode(@Param("tenant") String tenant,
                                                              @Param("timetableCode") String timetableCode);
}
