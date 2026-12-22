package eu.isygoit.repository;

import eu.isygoit.enums.IEnumTimetableReplacementStatus;
import eu.isygoit.model.TimetableReplacementRequest;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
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

    @Query("select r from TimetableReplacementRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) "
            + "and r.status = :status and r.replacementDate = :date "
            + "and (lower(r.previousTeacher) = lower(coalesce(:teacher, '')) "
            + "or lower(r.newTeacher) = lower(coalesce(:teacher, '')))")
    List<TimetableReplacementRequest> findApprovedForTeacherAndDate(
            @Param("tenant") String tenant,
            @Param("teacher") String teacher,
            @Param("date") LocalDate date,
            @Param("status") IEnumTimetableReplacementStatus.Types status);

    @Query("select r from TimetableReplacementRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) "
            + "and r.status = :status and r.replacementDate between :from and :to "
            + "and (lower(r.previousTeacher) = lower(coalesce(:teacher, '')) "
            + "or lower(r.newTeacher) = lower(coalesce(:teacher, '')))")
    List<TimetableReplacementRequest> findApprovedForTeacherBetween(
            @Param("tenant") String tenant,
            @Param("teacher") String teacher,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            @Param("status") IEnumTimetableReplacementStatus.Types status);

    @Query("select r from TimetableReplacementRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) "
            + "and r.status = :status and r.replacementDate = :date and r.slotId = :slotId "
            + "and lower(r.newTeacher) = lower(coalesce(:teacher, ''))")
    Optional<TimetableReplacementRequest> findApprovedCover(
            @Param("tenant") String tenant,
            @Param("teacher") String teacher,
            @Param("slotId") Long slotId,
            @Param("date") LocalDate date,
            @Param("status") IEnumTimetableReplacementStatus.Types status);
}
