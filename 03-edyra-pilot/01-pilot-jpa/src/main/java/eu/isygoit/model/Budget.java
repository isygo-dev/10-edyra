package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumBudgetCategory;
import eu.isygoit.enums.IEnumBudgetStatus;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_BUDGET,
        uniqueConstraints = @UniqueConstraint(
                name = SchemaUcConstantName.UC_BUDGET_TENANT_CODE,
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_BUDGET_TENANT_CODE,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_CODE),
                @Index(name = SchemaIndexConstantName.IDX_BUDGET_TENANT_YEAR,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_BUDGET_YEAR),
                @Index(name = SchemaIndexConstantName.IDX_BUDGET_TENANT_STATUS,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_STATUS),
                @Index(name = SchemaIndexConstantName.IDX_BUDGET_TENANT_CATEGORY,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_CATEGORY),
                @Index(name = SchemaIndexConstantName.IDX_BUDGET_TENANT_PROJECT,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_PROJECT_ID)
        })
public class Budget extends AuditableEntity<Long> implements ITenantAssignable,
        ICodeAssignable,
        IMultiFileEntity<BudgetLinkedFile> {

    @Id
    @SequenceGenerator(name = "budget_seq", sequenceName = "budget_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "budget_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_CODE, nullable = false, length = 20)
    private String code;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY,
            length = IEnumBudgetCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumBudgetCategory.Types category;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumBudgetStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumBudgetStatus.Types status;

    /**
     * Année de début de l'exercice budgétaire (ex: 2025 pour 2025-2026).
     * Integer plutôt que String pour tri/filtrage propre.
     */
    @Column(name = SchemaColumnConstantName.C_BUDGET_YEAR, nullable = false)
    private Integer budgetYear;

    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDate startDate;

    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    // ── Montants — BigDecimal pour la précision monétaire ───────────
    @Column(name = SchemaColumnConstantName.C_PLANNED_AMOUNT, precision = 19, scale = 4)
    private BigDecimal plannedAmount;

    /**
     * Montant réalisé — champ dénormalisé, recalculé par un job/événement
     * à partir des {@link BudgetLineItem#getActualAmount()}. Ne jamais le
     * modifier directement côté domaine.
     */
    @Column(name = SchemaColumnConstantName.C_ACTUAL_AMOUNT, precision = 19, scale = 4)
    private BigDecimal actualAmount;

    /** Devise de référence du budget (ISO-4217). */
    @ColumnDefault("'EUR'")
    @Column(name = SchemaColumnConstantName.C_CURRENCY, length = 3, nullable = false)
    private String currency;

    // ── Rattachement organisationnel (FK souples) ───────────────────
    @Column(name = SchemaColumnConstantName.C_DEPARTMENT_ID)
    private Long departmentId;

    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE_ID)
    private Long responsibleId;

    @Column(name = SchemaColumnConstantName.C_ACCOUNT_CODE, length = 30)
    private String accountCode;

    @Column(name = SchemaColumnConstantName.C_NOTES, length = 4000)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_PROJECT_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_BUDGET_REF_PROJECT))
    private Project project;

    // ── Workflow d'approbation ──────────────────────────────────────
    @Column(name = SchemaColumnConstantName.C_SUBMITTED_BY_ID)
    private Long submittedById;

    @Column(name = SchemaColumnConstantName.C_SUBMITTED_AT)
    private LocalDateTime submittedAt;

    @Column(name = SchemaColumnConstantName.C_APPROVED_BY_ID)
    private Long approvedById;

    @Column(name = SchemaColumnConstantName.C_APPROVED_AT)
    private LocalDateTime approvedAt;

    @Column(name = SchemaColumnConstantName.C_REJECTION_REASON, length = 500)
    private String rejectionReason;

    // ── Relations ───────────────────────────────────────────────────
    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BudgetLineItem> lineItems = new ArrayList<>();

    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BudgetAllocation> allocations = new ArrayList<>();

    // ------------------------------------------------------------------
    // Multi-file join (same pattern as SchoolYear / SchoolLevel)
    // ------------------------------------------------------------------
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = SchemaColumnConstantName.C_ACADEMIC_PERIOD,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_BUDGET))
    private List<BudgetLinkedFile> additionalFiles;
}