package eu.isygoit.repository;

import eu.isygoit.enums.IEnumWellbeingFollowUpStatus;
import eu.isygoit.model.WellbeingFollowUp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WellbeingFollowUpRepository extends JpaRepository<WellbeingFollowUp, Long> {

    @Query("SELECT f FROM WellbeingFollowUp f WHERE lower(f.tenant) = lower(coalesce(:tenant, '')) " +
            "AND (:classCode IS NULL OR lower(f.classCode) = lower(coalesce(:classCode, ''))) " +
            "AND (:status IS NULL OR f.status = :status) " +
            "AND (:from IS NULL OR f.periodEnd >= :from) " +
            "AND (:to IS NULL OR f.periodStart <= :to) " +
            "ORDER BY f.dueDate, f.id")
    List<WellbeingFollowUp> search(@Param("tenant") String tenant,
                                   @Param("classCode") String classCode,
                                   @Param("status") IEnumWellbeingFollowUpStatus.Types status,
                                   @Param("from") LocalDate from,
                                   @Param("to") LocalDate to);

    @Query("SELECT f FROM WellbeingFollowUp f WHERE f.id = :id AND lower(f.tenant) = lower(coalesce(:tenant, ''))")
    Optional<WellbeingFollowUp> findByTenantAndId(@Param("tenant") String tenant,
                                                  @Param("id") Long id);
}
