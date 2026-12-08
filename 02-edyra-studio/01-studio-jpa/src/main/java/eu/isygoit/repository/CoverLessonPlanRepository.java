package eu.isygoit.repository;

import eu.isygoit.model.CoverLessonPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface CoverLessonPlanRepository extends JpaRepository<CoverLessonPlan, Long> {

    @Query("select p from CoverLessonPlan p where lower(p.tenant) = lower(coalesce(:tenant, '')) "
            + "and p.slotId = :slotId and p.lessonDate = :date")
    Optional<CoverLessonPlan> findByTenantAndSlotAndDate(@Param("tenant") String tenant,
                                                         @Param("slotId") Long slotId,
                                                         @Param("date") LocalDate date);
}
