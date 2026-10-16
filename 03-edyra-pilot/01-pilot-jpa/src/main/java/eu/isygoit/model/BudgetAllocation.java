package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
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
import eu.isygoit.annotation.Criteria;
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
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_ALLOCATION_BUDGET_TYPE_TARGET,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_BUDGET,
                                SchemaColumnConstantName.C_ALLOCATION_TYPE,
                                SchemaColumnConstantName.C_TARGET
                        }),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_BUDGET_ALLOCATION_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ALLOCATION_BUDGET,
                        columnList = SchemaColumnConstantName.C_BUDGET),
                @Index(name = SchemaIndexConstantName.IDX_ALLOCATION_TENANT_BUDGET,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_BUDGET),
                @Index(name = SchemaIndexConstantName.IDX_ALLOCATION_TENANT_TARGET,
                        columnList = SchemaColumnConstantName.C_TENANT + "," +
                                SchemaColumnConstantName.C_ALLOCATION_TYPE + "," +
                                SchemaColumnConstantName.C_TARGET)
        })
public class BudgetAllocation extends AuditableEntity<Long> implements ITenantAssignable,
        ICodeAssignable,
        IMultiFileEntity<BudgetAllocationLinkedFile> {

    @Id
    @SequenceGenerator(name = "budget_allocation_seq_generator", sequenceName = "budget_allocation_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "budget_allocation_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    /**
     * Write-side of the {@code budget} link: the business code of the parent
     * budget. {@link Budget} implements {@code ICodeAssignable}, so the FK
     * targets its {@code C_CODE} column.
     * <p>
     * Set directly by the application; Hibernate includes this column in
     * INSERT and UPDATE statements.
     */
    @Column(name = SchemaColumnConstantName.C_BUDGET, length = SchemaConstantSize.CODE)
    private String budget;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_BUDGET,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ALLOCATION_REF_BUDGET))
    private Budget budgetRef;

    /**
     * Type de cible : CLASS, LEVEL, FILIERE, SERVICE, PROJECT, …
     */
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ALLOCATION_TYPE,
            length = IEnumAllocationType.STR_ENUM_SIZE, nullable = false)
    private IEnumAllocationType.Types allocationType;

    /**
     * FK vers la cible — le résolveur côté service détermine la table
     * en fonction de {@link #allocationType}. Le nom de la cible est
     * résolu au moment de la lecture (pas de dénormalisation).
     */
    @Column(name = SchemaColumnConstantName.C_TARGET, nullable = false)
    private Long targetId;

    // ── Montants ────────────────────────────────────────────────────
    @Column(name = SchemaColumnConstantName.C_ALLOCATED_AMOUNT, precision = 19, scale = 4)
    private BigDecimal allocatedAmount;

    /**
     * Pourcentage du budget parent alloué à cette cible (0..100).
     */
    @Column(name = SchemaColumnConstantName.C_PERCENTAGE, precision = 5, scale = 2)
    private BigDecimal percentage;

    /**
     * Date de la décision d'allocation.
     */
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