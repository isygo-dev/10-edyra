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

/**
 * Repository for managing wellbeing follow-up records.
 */
@Repository
public interface WellbeingFollowUpRepository
        extends JpaRepository<WellbeingFollowUp, Long> {

    /**
     * Searches wellbeing follow-up records using optional filters.
     * <p>
     * String comparisons are case-insensitive.
     * Input values are not modified or normalized.
     *
     * @param tenant    tenant identifier
     * @param classCode class identifier (optional)
     * @param status    follow-up status (optional)
     * @param from      minimum period end date (optional)
     * @param to        maximum period start date (optional)
     * @return matching wellbeing follow-up records
     */
    @Query("""
            SELECT f
            FROM WellbeingFollowUp f
            WHERE LOWER(f.tenant) = LOWER(CAST(:tenant AS String))
              AND (
                    CAST(:classCode AS String) IS NULL
                    OR LOWER(f.classCode) = LOWER(CAST(:classCode AS String))
              )
              AND (CAST(:status AS String) IS NULL OR f.status = :status)
              AND (CAST(:from AS date) IS NULL OR f.periodEnd >= :from)
              AND (CAST(:to AS date) IS NULL OR f.periodStart <= :to)
            ORDER BY f.dueDate ASC, f.id ASC
            """)
    List<WellbeingFollowUp> search(
            @Param("tenant") String tenant,
            @Param("classCode") String classCode,
            @Param("status") IEnumWellbeingFollowUpStatus.Types status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    /**
     * Finds a wellbeing follow-up record by its ID and tenant.
     * <p>
     * String comparison is case-insensitive.
     *
     * @param tenant tenant identifier
     * @param id     follow-up identifier
     * @return matching record, if found
     */
    @Query("""
            SELECT f
            FROM WellbeingFollowUp f
            WHERE f.id = :id
              AND LOWER(f.tenant) = LOWER(CAST(:tenant AS String))
            """)
    Optional<WellbeingFollowUp> findByTenantAndId(
            @Param("tenant") String tenant,
            @Param("id") Long id
    );
}
