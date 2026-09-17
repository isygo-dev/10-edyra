package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumParentSelection;
import eu.isygoit.enums.IEnumParentSituation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Family unit attached to a {@link StudentDto} — transport DTO.
 * <p>
 * Mirrors {@link eu.isygoit.model.StudentParentLink}. References father and
 * mother as {@link ParentMinDto} to keep the student graph lightweight; the
 * full {@link ParentDto} is served by the parent module endpoints.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StudentParentLinkDto extends AuditableIdAssignableDto<Long> {

    /**
     * Surrogate identifier. Example: {@code 7001L}.
     */
    private Long id;

    /* ---- References ---- */

    /**
     * Father figure of this family unit. May be {@code null} in single-mother cases.
     */
    private ParentMinDto father;

    /**
     * Mother figure of this family unit. May be {@code null} in single-father cases.
     */
    private ParentMinDto mother;

    /* ---- Family situation ---- */

    /**
     * Parental situation (contextual to the student). Example: {@code MARRIED}, {@code DIVORCED}.
     */
    private IEnumParentSituation.Types situation;

    /* ---- Responsibility selections — one enum per concern ---- */

    /**
     * Which parent is the primary day-to-day contact. Example: {@code FATHER}, {@code MOTHER}, {@code BOTH}, {@code NONE}.
     */
    private IEnumParentSelection.Types primaryContact;

    /**
     * Which parent is financially responsible for fees.
     */
    private IEnumParentSelection.Types financialResponsible;

    /**
     * Which parent holds legal guardianship.
     */
    private IEnumParentSelection.Types legalGuardian;

    /**
     * Which parent must be called first in an emergency.
     */
    private IEnumParentSelection.Types emergencyContact;

    /* ---- Notes ---- */

    /**
     * Free-form notes contextual to this family unit.
     */
    private String notes;
}