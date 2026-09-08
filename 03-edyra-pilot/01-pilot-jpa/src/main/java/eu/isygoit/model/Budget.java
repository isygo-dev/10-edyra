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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_BUDGET,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_BUDGET_TENANT_CODE,
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}))
public class Budget extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "budget_seq", sequenceName = "budget_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "budget_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_CODE, nullable = false, length = 20)
    private String code;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY, length = IEnumBudgetCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumBudgetCategory.Types category;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumBudgetStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumBudgetStatus.Types status;

    @Column(name = SchemaColumnConstantName.C_BUDGET_YEAR, length = 9)
    private String budgetYear;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_START_DATE)
    private LocalDate startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    @Column(name = SchemaColumnConstantName.C_PLANNED_AMOUNT)
    private Double plannedAmount;

    @Column(name = SchemaColumnConstantName.C_ACTUAL_AMOUNT)
    private Double actualAmount;

    @Column(name = SchemaColumnConstantName.C_DEPARTMENT, length = 100)
    private String department;

    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE, length = 100)
    private String responsible;

    @Column(name = SchemaColumnConstantName.C_ACCOUNT_CODE, length = 30)
    private String accountCode;

    @Lob
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_PROJECT_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_BUDGET_REF_PROJECT))
    private Project project;

    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BudgetLineItem> lineItems = new ArrayList<>();

    @OneToMany(mappedBy = "budget", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BudgetAllocation> allocations = new ArrayList<>();
}