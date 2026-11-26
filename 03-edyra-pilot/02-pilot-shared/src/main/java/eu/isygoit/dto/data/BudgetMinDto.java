package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumBudgetStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

/**
 * Projection minimale d'un budget, utilisée par les endpoints de type
 * "list" et "findAll" (tables, cards, dashboards).
 *
 * <p>Ne contient que les champs nécessaires à l'affichage d'une ligne :
 * identité, classification, exercice, montants agrégés et KPI dérivés.
 * Les listes {@code lineItems} / {@code allocations} et le workflow
 * d'approbation vivent uniquement dans {@link BudgetDto}.</p>
 *
 * <p>{@code category} is a free string now (was {@code IEnumBudgetCategory.Types}):
 * its values are fed from the annex table {@code BUDGETCAT}.</p>
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;
    private String category;
    private IEnumBudgetStatus.Types status;
    private Integer budgetYear;
    private String currency;

    // ── Montants agrégés — utiles dès la vue liste ──────────────────
    private BigDecimal plannedAmount;
    private BigDecimal actualAmount;

    // ── KPI dérivés (calculés côté service) ─────────────────────────
    /**
     * actualAmount − plannedAmount.
     */
    private BigDecimal variance;

    /**
     * (actualAmount / plannedAmount) × 100 — null si plannedAmount == 0.
     */
    private BigDecimal executionRate;

    // ── Rattachement projet (affiché en colonne dans la liste) ──────
    /**
     * Write-side of the {@code project} link — business code of the parent
     * {@code Project} (codifiable).
     */
    private String project;
}