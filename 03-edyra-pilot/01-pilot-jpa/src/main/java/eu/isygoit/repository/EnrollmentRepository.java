package eu.isygoit.repository;

import eu.isygoit.model.Enrollment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Enrollment, Long> {

    @Query("SELECT e.status as status, COUNT(e) as count FROM Enrollment e " +
            "WHERE lower(e.tenant) = lower(:tenant) GROUP BY e.status")
    List<StatusCountView> countByStatus(@Param("tenant") String tenant);

    @Query("SELECT e.status as status, COUNT(e) as count FROM Enrollment e " +
            "WHERE lower(e.tenant) = lower(:tenant) AND e.registrationDate BETWEEN :from AND :to " +
            "GROUP BY e.status")
    List<StatusCountView> countByStatusAndRegistrationDate(@Param("tenant") String tenant,
                                                           @Param("from") LocalDate from,
                                                           @Param("to") LocalDate to);

    @Query("SELECT c.schoolLevel as level, COUNT(DISTINCT e) as count " +
            "FROM Enrollment e JOIN e.assignments a JOIN a.schoolClassRef c " +
            "WHERE lower(e.tenant) = lower(:tenant) AND e.registrationDate BETWEEN :from AND :to " +
            "GROUP BY c.schoolLevel")
    List<LevelCountView> countByLevelAndRegistrationDate(@Param("tenant") String tenant,
                                                         @Param("from") LocalDate from,
                                                         @Param("to") LocalDate to);

    interface StatusCountView {
        String getStatus();
        Long getCount();
    }

    interface LevelCountView {
        String getLevel();
        Long getCount();
    }
}