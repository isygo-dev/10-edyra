package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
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

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_BUDGET_LINE_ITEM,
        indexes = @Index(name = SchemaIndexConstantName.IDX_LINE_ITEM_BUDGET, columnList = SchemaColumnConstantName.C_BUDGET_ID))
public class BudgetLineItem extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "budget_line_item_seq", sequenceName = "budget_line_item_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "budget_line_item_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_BUDGET_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_LINE_ITEM_REF_BUDGET))
    private Budget budget;

    @Column(name = SchemaColumnConstantName.C_CODE, nullable = false, length = 20)
    private String code;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    @Column(name = SchemaColumnConstantName.C_CATEGORY, length = 100)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TYPE, length = IEnumLineType.STR_ENUM_SIZE, nullable = false)
    private IEnumLineType.Types type;

    @Column(name = SchemaColumnConstantName.C_PLANNED_AMOUNT)
    private Double plannedAmount;

    @Column(name = SchemaColumnConstantName.C_ACTUAL_AMOUNT)
    private Double actualAmount;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_DUE_DATE)
    private LocalDate dueDate;

    @Column(name = SchemaColumnConstantName.C_ASSIGNED_TO, length = 100)
    private String assignedTo;

    @Lob
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;
}