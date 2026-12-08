package eu.isygoit.repository;

import eu.isygoit.model.LessonPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonPlanRepository extends JpaRepository<LessonPlan, Long>, JpaSpecificationExecutor<LessonPlan> {

    @Query("select p from LessonPlan p where lower(p.tenant) = lower(:tenant) and p.teacherCode = :teacher "
            + "and p.id = :id")
    Optional<LessonPlan> findOwned(@Param("tenant") String tenant, @Param("teacher") String teacher,
                                   @Param("id") Long id);
}
