package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAllocationType;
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
        name = SchemaTableConstantName.T_BUDGET_ALLOCATION,
        uniqueConstraints = @UniqueConstraint(
                name = SchemaUcConstantName.UC_ALLOCATION_BUDGET_TYPE_TARGET,
                columnNames = {
                        SchemaColumnConstantName.C_TENANT,
                        SchemaColumnConstantName.C_BUDGET_ID,
                        SchemaColumnConstantName.C_ALLOCATION_TYPE,
                        SchemaColumnConstantName.C_TARGET_ID
                }),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ALLOCATION_BUDGET,
                        columnList = SchemaColumnConstantName.C_BUDGET_ID),
                @Index(name = SchemaIndexConstantName.IDX_ALLOCATION_TENANT_BUDGET,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_BUDGET_ID),
                @Index(name = SchemaIndexConstantName.IDX_ALLOCATION_TENANT_TARGET,
                        columnList = SchemaColumnConstantName.C_TENANT + "," +
                                SchemaColumnConstantName.C_ALLOCATION_TYPE + "," +
                                SchemaColumnConstantName.C_TARGET_ID)
        })
public class BudgetAllocation extends AuditableEntity<Long> implements ITenantAssignable,
        ICodeAssignable,
        IMultiFileEntity<BudgetAllocationLinkedFile> {

    @Id
    @SequenceGenerator(name = "budget_allocation_seq", sequenceName = "budget_allocation_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "budget_allocation_seq")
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
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ALLOCATION_REF_BUDGET))
    private Budget budgetRef;

    /** Type de cible : CLASS, LEVEL, FILIERE, SERVICE, PROJECT, … */
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ALLOCATION_TYPE,
            length = IEnumAllocationType.STR_ENUM_SIZE, nullable = false)
    private IEnumAllocationType.Types allocationType;

    /**
     * FK vers la cible — le résolveur côté service détermine la table
     * en fonction de {@link #allocationType}. Le nom de la cible est
     * résolu au moment de la lecture (pas de dénormalisation).
     */
    @Column(name = SchemaColumnConstantName.C_TARGET_ID, nullable = false)
    private Long targetId;

    // ── Montants ────────────────────────────────────────────────────
    @Column(name = SchemaColumnConstantName.C_ALLOCATED_AMOUNT, precision = 19, scale = 4)
    private BigDecimal allocatedAmount;

    /** Pourcentage du budget parent alloué à cette cible (0..100). */
    @Column(name = SchemaColumnConstantName.C_PERCENTAGE, precision = 5, scale = 2)
    private BigDecimal percentage;

    /** Date de la décision d'allocation. */
    @Column(name = SchemaColumnConstantName.C_ALLOCATED_AT)
    private LocalDate allocatedAt;

    // ------------------------------------------------------------------
    // Multi-file join (same pattern as SchoolYear / SchoolLevel)
    // ------------------------------------------------------------------
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = SchemaColumnConstantName.C_ACADEMIC_PERIOD,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_BUDGET_ALLOC))
    private List<BudgetAllocationLinkedFile> additionalFiles;
}