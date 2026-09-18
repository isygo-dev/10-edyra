package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumBudgetLineCategory;
import eu.isygoit.enums.IEnumLineType;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_BUDGET_LINE_ITEM,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_LINE_ITEM_BUDGET,
                        columnList = SchemaColumnConstantName.C_BUDGET_ID),
                @Index(name = SchemaIndexConstantName.IDX_LINE_ITEM_TENANT_BUDGET,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_BUDGET_ID),
                @Index(name = SchemaIndexConstantName.IDX_LINE_ITEM_TENANT_TYPE,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_TYPE),
                @Index(name = SchemaIndexConstantName.IDX_LINE_ITEM_TENANT_CATEGORY,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_CATEGORY),
                @Index(name = SchemaIndexConstantName.IDX_LINE_ITEM_TENANT_DUE_DATE,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_DUE_DATE),
                @Index(name = SchemaIndexConstantName.IDX_LINE_ITEM_RESOURCE,
                        columnList = SchemaColumnConstantName.C_RESOURCE_ID)
        })
public class BudgetLineItem extends AuditableEntity<Long> implements ITenantAssignable,
        ICodeAssignable,
        IMultiFileEntity<BudgetLineLinkedFile> {

    @Id
    @SequenceGenerator(name = "budget_line_item_seq", sequenceName = "budget_line_item_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "budget_line_item_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_CODE, nullable = false, length = 20)
    private String code;

    /**
     * Write-side of the {@code budget} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_BUDGET_ID)
    private Long budgetId;

    /**
     * Read-only navigation to the full {@link Budget} entity, mapped to the
     * same column as {@link #budgetId}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does
     * not write the column twice — the write side is handled by
     * {@link #budgetId}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_BUDGET_ID,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LINE_ITEM_REF_BUDGET))
    private Budget budgetRef;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    /** Catégorie typée (plan comptable) — plus de texte libre. */
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY,
            length = IEnumBudgetLineCategory.STR_ENUM_SIZE)
    private IEnumBudgetLineCategory.Types category;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TYPE,
            length = IEnumLineType.STR_ENUM_SIZE, nullable = false)
    private IEnumLineType.Types type;

    // ── Montants ────────────────────────────────────────────────────
    @Column(name = SchemaColumnConstantName.C_PLANNED_AMOUNT, precision = 19, scale = 4)
    private BigDecimal plannedAmount;

    @Column(name = SchemaColumnConstantName.C_ACTUAL_AMOUNT, precision = 19, scale = 4)
    private BigDecimal actualAmount;

    /**
     * Devise de la ligne — si null, hérite de {@link Budget#getCurrency()}.
     * Utile pour les achats en devise étrangère.
     */
    @Column(name = SchemaColumnConstantName.C_CURRENCY, length = 3)
    private String currency;

    // ── Dates (cycle de vie de la dépense) ──────────────────────────
    @Column(name = SchemaColumnConstantName.C_DUE_DATE)
    private LocalDate dueDate;

    /** Date à laquelle la dépense a été engagée. */
    @Column(name = SchemaColumnConstantName.C_INCURRED_DATE)
    private LocalDate incurredDate;

    /** Date à laquelle le paiement est parti. */
    @Column(name = SchemaColumnConstantName.C_PAYMENT_DATE)
    private LocalDate paymentDate;

    // ── Rattachement ────────────────────────────────────────────────
    /** FK souple vers Staff — plus de texte libre. */
    @Column(name = SchemaColumnConstantName.C_ASSIGNED_TO_ID)
    private Long assignedToId;

    /**
     * FK souple vers Resource — permet à PILOT de proposer automatiquement
     * les lignes de renouvellement de matériel.
     */
    @Column(name = SchemaColumnConstantName.C_RESOURCE_ID)
    private Long resourceId;

    /** Ordre d'affichage dans l'éditeur de budget. */
    @Column(name = SchemaColumnConstantName.C_POSITION)
    private Integer position;

    @Column(name = SchemaColumnConstantName.C_NOTES, length = 4000)
    private String notes;

    // ------------------------------------------------------------------
    // Multi-file join (same pattern as SchoolYear / SchoolLevel)
    // ------------------------------------------------------------------
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = SchemaColumnConstantName.C_ACADEMIC_PERIOD,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_BUDGET_LINE))
    private List<BudgetLineLinkedFile> additionalFiles;
}