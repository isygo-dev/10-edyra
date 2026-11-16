package eu.isygoit.repository;

import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.model.Enrollment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Enrollment, Long> {

    @Query("SELECT e.status as status, COUNT(e) as count FROM Enrollment e " +
            "WHERE lower(e.tenant) = lower(coalesce(:tenant, '')) GROUP BY e.status")
    List<StatusCountView> countByStatus(@Param("tenant") String tenant);

    @Query("SELECT e.status as status, COUNT(e) as count FROM Enrollment e " +
            "WHERE lower(e.tenant) = lower(coalesce(:tenant, '')) AND e.registrationDate BETWEEN :from AND :to " +
            "GROUP BY e.status")
    List<StatusCountView> countByStatusAndRegistrationDate(@Param("tenant") String tenant,
                                                           @Param("from") LocalDate from,
                                                           @Param("to") LocalDate to);

    @Query("SELECT c.schoolLevel as level, COUNT(DISTINCT e) as count " +
            "FROM Enrollment e JOIN e.assignments a JOIN a.schoolClassRef c " +
            "WHERE lower(e.tenant) = lower(coalesce(:tenant, '')) AND e.registrationDate BETWEEN :from AND :to " +
            "GROUP BY c.schoolLevel")
    List<LevelCountView> countByLevelAndRegistrationDate(@Param("tenant") String tenant,
                                                         @Param("from") LocalDate from,
                                                         @Param("to") LocalDate to);

    @Query("SELECT a.schoolClass AS schoolClass, e.status AS status, " +
            "e.isRepeating AS repeating, COUNT(DISTINCT e.id) AS count " +
            "FROM Enrollment e JOIN e.assignments a " +
            "WHERE lower(e.tenant) = lower(coalesce(:tenant, '')) AND e.schoolYear = :schoolYear " +
            "AND a.endDate IS NULL " +
            "GROUP BY a.schoolClass, e.status, e.isRepeating")
    List<ClassStatusCountView> countActiveAssignmentsByStatus(@Param("tenant") String tenant,
                                                              @Param("schoolYear") String schoolYear);

    @Query("SELECT COUNT(DISTINCT e.id) FROM Enrollment e " +
            "WHERE lower(e.tenant) = lower(coalesce(:tenant, '')) AND e.schoolYear = :schoolYear " +
            "AND e.status IN :pendingStatuses " +
            "AND NOT EXISTS (SELECT a.id FROM Assignment a WHERE a.enrollment = e.id " +
            "AND a.endDate IS NULL AND a.schoolClass IS NOT NULL)")
    long countUnassignedPendingByTenantAndSchoolYear(@Param("tenant") String tenant,
                                                     @Param("schoolYear") String schoolYear,
                                                     @Param("pendingStatuses")
                                                     Collection<IEnumEnrollmentStatus.Types> pendingStatuses);

    /**
     * One enrollment of the tenant by id, for the status workflow.
     */
    @Query("select e from Enrollment e where lower(e.tenant) = lower(coalesce(:tenant, '')) and e.id = :id")
    Optional<Enrollment> findForWorkflow(@Param("tenant") String tenant, @Param("id") Long id);

    /**
     * Enrollments of one school year (code) in the given statuses, for the end-of-year bulk change.
     */
    @Query("select e from Enrollment e where lower(e.tenant) = lower(coalesce(:tenant, '')) "
            + "and e.schoolYear = :schoolYear and e.status in :statuses")
    List<Enrollment> findOfYearWithStatus(@Param("tenant") String tenant, @Param("schoolYear") String schoolYear,
                                          @Param("statuses") java.util.Collection<eu.isygoit.enums.IEnumEnrollmentStatus.Types> statuses);

    /**
     * Every enrollment of one student (business code), all years and statuses.
     */
    @Query("select e from Enrollment e where lower(e.tenant) = lower(coalesce(:tenant, '')) "
            + "and e.student = :student")
    List<Enrollment> findAllOfStudent(@Param("tenant") String tenant, @Param("student") String student);

    interface StatusCountView {
        String getStatus();

        Long getCount();
    }

    interface LevelCountView {
        String getLevel();

        Long getCount();
    }

    interface ClassStatusCountView {
        String getSchoolClass();

        IEnumEnrollmentStatus.Types getStatus();

        Boolean getRepeating();

        Long getCount();
    }
}
