package eu.isygoit.repository;

import eu.isygoit.model.TimeTable;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimeTableRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<TimeTable, Long> {

    @Query("SELECT COUNT(t) FROM TimeTable t WHERE lower(t.tenant) = lower(coalesce(CAST(:tenant AS String), '')) AND t.status = 'ACTIVE'")
    long countActiveByTenant(@Param("tenant") String tenant);

    @Query("SELECT COUNT(t) FROM TimeTable t WHERE lower(t.tenant) = lower(coalesce(CAST(:tenant AS String), '')) " +
            "AND t.status = 'DRAFT' AND t.schoolClass IN :schoolClasses")
    long countDraftsForClasses(@Param("tenant") String tenant,
                               @Param("schoolClasses") List<String> schoolClasses);

    @Query("SELECT DISTINCT t FROM TimeTable t LEFT JOIN FETCH t.slots " +
            "WHERE lower(t.tenant) = lower(coalesce(CAST(:tenant AS String), '')) AND t.id = :id")
    Optional<TimeTable> findByTenantAndIdWithSlots(@Param("tenant") String tenant, @Param("id") Long id);

    @Query("SELECT DISTINCT t FROM TimeTable t LEFT JOIN FETCH t.slots " +
            "WHERE lower(t.tenant) = lower(coalesce(CAST(:tenant AS String), '')) AND lower(t.code) = lower(coalesce(CAST(:code AS String), ''))")
    @Transactional(readOnly = true)
    Optional<TimeTable> findByTenantAndCodeWithSlots(@Param("tenant") String tenant, @Param("code") String code);

    @Query("SELECT DISTINCT t FROM TimeTable t LEFT JOIN FETCH t.slots slot " +
            "LEFT JOIN FETCH slot.subjectRef LEFT JOIN FETCH slot.roomRef " +
            "LEFT JOIN FETCH slot.teacherRef teacher LEFT JOIN FETCH teacher.staffRef " +
            "WHERE lower(t.tenant) = lower(coalesce(CAST(:tenant AS String), '')) AND lower(t.code) = lower(coalesce(CAST(:code AS String), ''))")
    @Transactional(readOnly = true)
    Optional<TimeTable> findByTenantAndCodeForPublication(@Param("tenant") String tenant,
                                                          @Param("code") String code);

    @Query("SELECT DISTINCT t FROM TimeTable t LEFT JOIN FETCH t.slots " +
            "LEFT JOIN FETCH t.schoolClassRef " +
            "WHERE lower(t.tenant) = lower(coalesce(CAST(:tenant AS String), '')) " +
            "AND t.planningRunId = :runId ORDER BY t.schoolClassRef.code")
    @Transactional(readOnly = true)
    List<TimeTable> findByTenantAndPlanningRunIdWithSlots(
            @Param("tenant") String tenant,
            @Param("runId") Long runId);

    /**
     * Existing DRAFT timetables for the same class and an overlapping date window.
     */
    @Query("SELECT t FROM TimeTable t WHERE lower(t.tenant) = lower(coalesce(CAST(:tenant AS String), '')) " +
            "AND t.status = 'DRAFT' AND t.schoolClass = CAST(:classCode AS String) " +
            "AND (CAST(:startDate AS date) IS NULL OR t.endDate IS NULL OR t.endDate >= :startDate) " +
            "AND (CAST(:endDate AS date) IS NULL OR t.startDate IS NULL OR t.startDate <= :endDate)")
    List<TimeTable> findSupersedableDrafts(@Param("tenant") String tenant,
                                           @Param("classCode") String classCode,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);
}