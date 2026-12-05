package eu.isygoit.repository;

import eu.isygoit.enums.IEnumTeacherAbsenceStatus;
import eu.isygoit.model.TeacherAbsenceRequest;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherAbsenceRequestRepository
        extends JpaPagingAndSortingTenantAssignableRepository<TeacherAbsenceRequest, Long> {

    @Query("select r from TeacherAbsenceRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) "
            + "and r.id = :id")
    Optional<TeacherAbsenceRequest> findByTenantAndId(@Param("tenant") String tenant,
                                                      @Param("id") Long id);

    @Query("select r from TeacherAbsenceRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(r.teacherCode) = lower(coalesce(:teacher, '')) order by r.requestedAt desc")
    List<TeacherAbsenceRequest> findByTenantAndTeacher(@Param("tenant") String tenant,
                                                       @Param("teacher") String teacher);

    @Query("select r from TeacherAbsenceRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) "
            + "and r.status = :status order by r.dateFrom asc, r.requestedAt asc")
    List<TeacherAbsenceRequest> findByTenantAndStatus(@Param("tenant") String tenant,
                                                      @Param("status") IEnumTeacherAbsenceStatus.Types status);

    @Query("select r from TeacherAbsenceRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(r.teacherCode) = lower(coalesce(:teacher, '')) and r.status = :status "
            + "and r.dateFrom <= :date and r.dateUntil >= :date")
    List<TeacherAbsenceRequest> findApprovedForTeacherAndDate(
            @Param("tenant") String tenant,
            @Param("teacher") String teacher,
            @Param("date") LocalDate date,
            @Param("status") IEnumTeacherAbsenceStatus.Types status);

    @Query("select r from TeacherAbsenceRequest r where lower(r.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(r.teacherCode) = lower(coalesce(:teacher, '')) and r.status = :status "
            + "and r.dateFrom <= :to and r.dateUntil >= :from")
    List<TeacherAbsenceRequest> findApprovedForTeacherBetween(
            @Param("tenant") String tenant,
            @Param("teacher") String teacher,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            @Param("status") IEnumTeacherAbsenceStatus.Types status);
}
