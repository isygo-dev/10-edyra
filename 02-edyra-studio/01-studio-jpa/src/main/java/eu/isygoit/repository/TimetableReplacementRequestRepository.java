package eu.isygoit.repository;

import eu.isygoit.model.TimetableReplacementRequest;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TimetableReplacementRequestRepository
        extends JpaPagingAndSortingTenantAssignableRepository<TimetableReplacementRequest, Long> {

    @Query("select r from TimetableReplacementRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and r.id = :id")
    Optional<TimetableReplacementRequest> findByTenantAndId(@Param("tenant") String tenant,
                                                            @Param("id") Long id);

    @Query("select r from TimetableReplacementRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and r.timetableCode = :timetableCode order by r.requestedAt desc")
    List<TimetableReplacementRequest> findByTenantAndTimetableCode(@Param("tenant") String tenant,
                                                                   @Param("timetableCode") String timetableCode);
}
