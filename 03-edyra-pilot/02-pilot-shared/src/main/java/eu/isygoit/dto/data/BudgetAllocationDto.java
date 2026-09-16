package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAllocationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetAllocationDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private Long budgetId;

    private IEnumAllocationType.Types allocationType;

    /**
     * FK vers la cible (classe, niveau, filière, service, projet…).
     * Le type est porté par {@link #allocationType}.
     */
    private Long targetId;

    /**
     * Libellé résolu de la cible — champ d'affichage en lecture seule.
     * Alimenté par le service à partir de la table référencée par
     * {@link #allocationType}. Ne jamais le persister.
     */
    private String targetName;

    // ── Montants ────────────────────────────────────────────────────
    private BigDecimal allocatedAmount;

    /** Pourcentage du budget parent (0..100). */
    private BigDecimal percentage;

    /** Date de la décision d'allocation. */
    private LocalDate allocatedAt;

    private List<BudgetAllocationLinkedFileDto> additionalFiles;
}