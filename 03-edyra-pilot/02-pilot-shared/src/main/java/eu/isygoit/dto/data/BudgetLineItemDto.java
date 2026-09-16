package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.enums.IEnumLineType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Ligne budgétaire — projection detail.
 *
 * <p>Aucun découpage Min/detail ici : une ligne seule n'a pas de sens
 * hors de son budget parent, et l'éditeur de budget charge toutes les
 * lignes d'un coup. Si un jour un endpoint "list all line items"
 * transverse apparaît, on pourra extraire un {@code BudgetLineItemMinDto}.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetLineItemDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private Long budgetId;

    private String name;

    /** Catégorie typée (plan comptable) — plus de texte libre. */
    private IEnumBudgetLineCategory.Types category;

    private IEnumLineType.Types type;

    // ── Montants ────────────────────────────────────────────────────
    private BigDecimal plannedAmount;
    private BigDecimal actualAmount;

    /** Devise de la ligne ; si null, hérite de celle du budget. */
    private String currency;

    // ── Cycle de vie de la dépense ──────────────────────────────────
    private LocalDate dueDate;
    private LocalDate incurredDate;
    private LocalDate paymentDate;

    // ── Rattachement ────────────────────────────────────────────────
    private Long assignedToId;
    private Long resourceId;

    /** Ordre d'affichage dans l'éditeur de budget. */
    private Integer position;

    private String notes;

    private List<BudgetLineLinkedFileDto> additionalFiles;
}