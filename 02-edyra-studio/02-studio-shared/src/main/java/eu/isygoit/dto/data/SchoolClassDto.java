package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Transport representation of {@link eu.isygoit.model.SchoolClass} — detail
 * projection. Adds read-only refs and description on top of
 * {@link SchoolClassMinDto}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolClassDto extends SchoolClassMinDto {

    private String description;

    /**
     * Read-only navigation to the full {@link SchoolLevelDto}, mapped to the
     * same column as {@code schoolLevel}. Ignored on the DTO → entity
     * direction.
     */
    private SchoolLevelDto schoolLevelRef;

    /**
     * Read-only navigation to the full {@link SchoolSectionDto}, mapped to the
     * same column as {@code section}. Ignored on the DTO → entity direction.
     */
    private SchoolSectionDto sectionRef;

    /**
     * Read-only navigation to the full {@link SchoolYearDto}, mapped to the
     * same column as {@code schoolYear}. Ignored on the DTO → entity
     * direction.
     */
    private SchoolYearDto schoolYearRef;
}