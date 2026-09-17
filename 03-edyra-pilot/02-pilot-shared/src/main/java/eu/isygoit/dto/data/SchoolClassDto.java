package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumClassStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Transport representation of {@link eu.isygoit.model.SchoolClass}.
 * <p>
 * Nested references use the full DTOs ({@link SchoolLevelDto},
 * {@link SchoolYearDto}) so the DTO graph mirrors the entity graph exactly —
 * no intermediate {@code …MinDto}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolClassDto {

    /** Surrogate identifier. Example: {@code 42L}. */
    private Long id;

    /** Display name of the class. Example: {@code "6A"}, {@code "Seconde 1"}. */
    private String name;

    /** Section / track. Example: {@code "Générale"}, {@code "Technologique"}. */
    private String section;

    /** Optional free-form description. */
    private String description;

    /** Maximum capacity of the class. Example: {@code 30}. */
    private Integer maxStudents;

    /* ==================================================================
     * Level — full nested DTO (mirrors entity {@code level})
     * ================================================================== */

    /**
     * Reference to the school level.
     * <p>
     * Matches the entity field {@link eu.isygoit.model.SchoolClass#getLevel()}
     * one-for-one; MapStruct reuses {@link eu.isygoit.mapper.SchoolLevelMapper}.
     */
    private SchoolLevelDto level;

    /**
     * Read-only navigation to the full school year.
     * <p>
     * Mirrors the entity's read-only {@code schoolYearRef}. Ignored on the
     * DTO → entity direction (Hibernate manages that column through the
     * String write side).
     */
    private SchoolYearDto schoolYear;

    /* ==================================================================
     * Lifecycle status
     * ================================================================== */

    /** Class status. Example: {@code ACTIVE}, {@code ARCHIVED}. */
    private IEnumClassStatus.Types status;

    /** Number of enrolled students (denormalised for display only). */
    private Integer studentCount;
}