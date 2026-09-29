package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumRegulationCategory;
import eu.isygoit.enums.IEnumRegulationMode;
import eu.isygoit.enums.IEnumRegulationScopeType;
import eu.isygoit.enums.IEnumRegulationValueType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 * Lightweight projection of a regulation — used for list endpoints.
 * <p>
 * Base class for {@link RegulationDto}, which adds the execution payload
 * ({@code value}, {@code script}, I/O contract, hash).
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RegulationMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;

    // ─── Identification ────────────────────────────────────────────
    private IEnumRegulationCategory.Types category;
    private String key;

    // ─── Execution mode ────────────────────────────────────────────
    private IEnumRegulationMode.Types mode;
    private IEnumRegulationValueType.Types valueType;

    // ─── Scope ─────────────────────────────────────────────────────
    private IEnumRegulationScopeType.Types scopeType;
    private String scopeRef;

    // ─── Temporal versioning ───────────────────────────────────────
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    // ─── Metadata ──────────────────────────────────────────────────
    private String description;
    private Boolean active;
}