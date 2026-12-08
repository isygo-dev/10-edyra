package eu.isygoit.repository;

import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.model.StudentAttendance;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for managing student attendance records.
 */
@Repository
public interface StudentAttendanceRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<StudentAttendance, Long> {

    @Query("""
            SELECT a
            FROM StudentAttendance a
            WHERE LOWER(a.tenant) = LOWER(CAST(:tenant AS String))
              AND LOWER(a.classCode) = LOWER(CAST(:classCode AS String))
              AND a.slotId = :slotId
              AND a.attendanceDate = :date
            """)
    List<StudentAttendance> findForLesson(
            @Param("tenant") String tenant,
            @Param("classCode") String classCode,
            @Param("slotId") Long slotId,
            @Param("date") LocalDate date
    );

    /**
     * Counts attendance records for a tenant within a date range,
     * excluding excused absences.
     */
    @Query("""
            SELECT COUNT(a)
            FROM StudentAttendance a
            WHERE LOWER(a.tenant) = LOWER(CAST(:tenant AS String))
              AND a.attendanceDate BETWEEN :from AND :to
              AND a.status <> 'EXCUSED'
            """)
    long countByTenantAndDateRange(
            @Param("tenant") String tenant,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    /**
     * Counts present and late attendance records for a tenant
     * within a date range.
     */
    @Query("""
            SELECT COUNT(a)
            FROM StudentAttendance a
            WHERE LOWER(a.tenant) = LOWER(CAST(:tenant AS String))
              AND a.attendanceDate BETWEEN :from AND :to
              AND a.status IN ('PRESENT', 'LATE')
            """)
    long countPresentByTenantAndDateRange(
            @Param("tenant") String tenant,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    /**
     * Finds attendance exceptions for a specific date.
     * <p>
     * Only ABSENT and LATE records are returned.
     */
    @Query("""
            SELECT a
            FROM StudentAttendance a
            WHERE LOWER(a.tenant) = LOWER(CAST(:tenant AS String))
              AND a.attendanceDate = :date
              AND a.status IN ('ABSENT', 'LATE')
            """)
    List<StudentAttendance> findExceptionsForDailyBrief(
            @Param("tenant") String tenant,
            @Param("date") LocalDate date
    );

    /**
     * Finds attendance records for wellbeing follow-up searches.
     * <p>
     * Tenant and class code comparisons are case-insensitive.
     * Optional filters are applied only when their values are provided.
     * Input values are not normalized or modified.
     */
    @Query("""
            SELECT a
            FROM StudentAttendance a
            WHERE LOWER(a.tenant) = LOWER(CAST(:tenant AS String))
              AND a.attendanceDate BETWEEN :from AND :to
              AND (
                    CAST(:classCode AS String) IS NULL
                    OR LOWER(a.classCode) =
                       LOWER(CAST(:classCode AS String))
              )
              AND (
                    CAST(:status AS String) IS NULL
                    OR a.status = :status
              )
              AND a.status IN ('ABSENT', 'LATE', 'EXCUSED')
            ORDER BY a.attendanceDate ASC, a.studentCode ASC
            """)
    List<StudentAttendance> findForFollowUpSearch(
            @Param("tenant") String tenant,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            @Param("classCode") String classCode,
            @Param("status") IEnumAttendanceStatus.Types status
    );

    @Query("""
            SELECT a
            FROM StudentAttendance a
            WHERE LOWER(a.tenant) = LOWER(CAST(:tenant AS String))
              AND LOWER(a.classCode) = LOWER(CAST(:classCode AS String))
              AND LOWER(a.studentCode) = LOWER(CAST(:studentCode AS String))
              AND a.attendanceDate BETWEEN :from AND :to
              AND a.slotId IN :slotIds
            ORDER BY a.attendanceDate ASC
            """)
    List<StudentAttendance> findTeacherStudentHistory(
            @Param("tenant") String tenant,
            @Param("classCode") String classCode,
            @Param("studentCode") String studentCode,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            @Param("slotIds") List<Long> slotIds);
}
