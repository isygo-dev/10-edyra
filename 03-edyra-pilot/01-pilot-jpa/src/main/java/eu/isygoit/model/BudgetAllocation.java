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

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_BUDGET_ALLOCATION,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ALLOCATION_BUDGET, columnList = SchemaColumnConstantName.C_BUDGET_ID),
                @Index(name = SchemaIndexConstantName.IDX_ALLOCATION_TARGET, columnList = SchemaColumnConstantName.C_TARGET_ID)
        })
public class BudgetAllocation extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "budget_allocation_seq", sequenceName = "budget_allocation_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "budget_allocation_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_BUDGET_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ALLOCATION_REF_BUDGET))
    private Budget budget;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ALLOCATION_TYPE, length = IEnumAllocationType.STR_ENUM_SIZE, nullable = false)
    private IEnumAllocationType.Types allocationType;

    @Column(name = SchemaColumnConstantName.C_TARGET_ID, nullable = false, length = 50)
    private String targetId;

    @Column(name = SchemaColumnConstantName.C_TARGET_NAME, length = 200)
    private String targetName;

    @Column(name = SchemaColumnConstantName.C_ALLOCATED_AMOUNT)
    private Double allocatedAmount;

    @Column(name = SchemaColumnConstantName.C_PERCENTAGE)
    private Double percentage;
}