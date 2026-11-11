package eu.isygoit.repository;

import eu.isygoit.model.Milestone;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MilestoneRepository extends JpaPagingAndSortingRepository<Milestone, Long> {

    @Query("SELECT m FROM Milestone m JOIN m.projectRef p WHERE lower(p.tenant) = lower(coalesce(:tenant, '')) " +
            "AND m.completed = false AND m.dueDate IS NOT NULL AND m.dueDate <= :date")
    List<Milestone> findOverdueForDailyBrief(@Param("tenant") String tenant,
                                             @Param("date") LocalDate date);
}