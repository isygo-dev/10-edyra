package eu.isygoit.repository;

import eu.isygoit.model.LessonDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface LessonDeliveryRepository
        extends JpaRepository<LessonDelivery, Long>, JpaSpecificationExecutor<LessonDelivery> {

    @Query("select d from LessonDelivery d where lower(d.tenant) = lower(:tenant) and d.teacherCode = :teacher "
            + "and d.slotId = :slotId and d.lessonDate = :date")
    Optional<LessonDelivery> findBySlot(@Param("tenant") String tenant, @Param("teacher") String teacher,
                                        @Param("slotId") Long slotId, @Param("date") LocalDate date);

    @Query("select d from LessonDelivery d where lower(d.tenant) = lower(:tenant) and d.teacherCode = :teacher "
            + "and d.id = :id")
    Optional<LessonDelivery> findOwned(@Param("tenant") String tenant, @Param("teacher") String teacher,
                                       @Param("id") Long id);
}
