package eu.isygoit.repository;

import eu.isygoit.model.Enrollment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Enrollment, Long> {

    @Query("SELECT e.status as status, COUNT(e) as count FROM Enrollment e WHERE lower(e.tenant) = lower(:tenant) GROUP BY e.status")
    List<StatusCountView> countByStatus(@Param("tenant") String tenant);

    @Query("SELECT c.schoolLevel as level, COUNT(e) as count " +
            "FROM Enrollment e JOIN e.assignments a JOIN a.schoolClassRef c " +
            "WHERE lower(e.tenant) = lower(:tenant) GROUP BY c.schoolLevel")
    List<LevelCountView> countByLevel(@Param("tenant") String tenant);

    interface StatusCountView {
        String getStatus();
        Long getCount();
    }

    interface LevelCountView {
        String getLevel();
        Long getCount();
    }
}