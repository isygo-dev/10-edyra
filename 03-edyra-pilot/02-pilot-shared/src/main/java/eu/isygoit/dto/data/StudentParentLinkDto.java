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
 * Mirrors {@link eu.isygoit.model.StudentParentLink}: each parent reference
 * exposes a String write side (the parent's business code) plus a read-only
 * nested DTO mapped to the same column. The nested reference uses
 * {@link ParentMinDto} to keep the student graph lightweight; the full
 * {@link ParentDto} is served by the parent module endpoints.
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

    /* ==================================================================
     * Father — write-side code + read-only ref
     * ================================================================== */

    /**
     * Write-side of the {@code father} link — business code of the
     * {@link eu.isygoit.model.Parent} (codifiable).
     * <p>
     * {@code null} in single-mother cases.
     * <p>
     * Example: {@code "PRT-2024-00012"}.
     */
    private String father;

    /**
     * Read-only navigation to the full {@link ParentMinDto}, mapped to the
     * same column as {@link #father}. Ignored on the DTO → entity direction.
     */
    private ParentMinDto fatherRef;

    /* ==================================================================
     * Mother — write-side code + read-only ref
     * ================================================================== */

    /**
     * Write-side of the {@code mother} link — business code of the
     * {@link eu.isygoit.model.Parent} (codifiable).
     * <p>
     * {@code null} in single-father cases.
     * <p>
     * Example: {@code "PRT-2024-00013"}.
     */
    private String mother;

    /**
     * Read-only navigation to the full {@link ParentMinDto}, mapped to the
     * same column as {@link #mother}. Ignored on the DTO → entity direction.
     */
    private ParentMinDto motherRef;

    /* ==================================================================
     * Family situation
     * ================================================================== */

    /**
     * Parental situation (contextual to the student).
     * Example: {@code MARRIED}, {@code DIVORCED}.
     */
    private IEnumParentSituation.Types situation;

    /* ==================================================================
     * Responsibility selections — one enum per concern
     * ================================================================== */

    /**
     * Which parent is the primary day-to-day contact.
     * Example: {@code FATHER}, {@code MOTHER}, {@code BOTH}, {@code NONE}.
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

    /* ==================================================================
     * Notes
     * ================================================================== */

    /**
     * Free-form notes contextual to this family unit.
     */
    private String notes;
}