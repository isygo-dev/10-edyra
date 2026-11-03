package eu.isygoit.repository;

import eu.isygoit.model.StudentAttendance;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StudentAttendanceRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<StudentAttendance, Long> {

    @Query("SELECT COUNT(a) FROM StudentAttendance a " +
            "WHERE lower(a.tenant) = lower(:tenant) AND a.attendanceDate BETWEEN :from AND :to " +
            "AND a.status <> 'EXCUSED'")
    long countByTenantAndDateRange(@Param("tenant") String tenant,
                                   @Param("from") LocalDate from,
                                   @Param("to") LocalDate to);

    @Query("SELECT COUNT(a) FROM StudentAttendance a " +
            "WHERE lower(a.tenant) = lower(:tenant) AND a.attendanceDate BETWEEN :from AND :to " +
            "AND a.status IN ('PRESENT', 'LATE')")
    long countPresentByTenantAndDateRange(@Param("tenant") String tenant,
                                          @Param("from") LocalDate from,
                                          @Param("to") LocalDate to);

    @Query("SELECT a FROM StudentAttendance a WHERE lower(a.tenant) = lower(:tenant) " +
            "AND a.attendanceDate = :date AND a.status IN ('ABSENT', 'LATE')")
    List<StudentAttendance> findExceptionsForDailyBrief(@Param("tenant") String tenant,
                                                        @Param("date") LocalDate date);
}
