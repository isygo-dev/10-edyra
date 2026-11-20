package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A managed resource (equipment, furniture, consumable, book, digital asset, …).
 * <p>
 * Server-side filterable fields (see {@code @Criteria}) are limited to the
 * 5 most useful for resource administration: {@code code}, {@code name},
 * {@code category}, {@code subCategory}, {@code status}.
 * Free-text search over the remaining fields is handled client-side by
 * {@code ResourcesView.matchesSearch(...)}.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_RESOURCE,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_RESOURCE_TENANT_CODE,
                        columnNames = {
                                SchemaColumnConstantName.C_TENANT,
                                SchemaColumnConstantName.C_CODE
                        }),
                @UniqueConstraint(
                        name = SchemaUcConstantName.UC_RESOURCE_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE)
        },
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_RESOURCE_TENANT_CATEGORY,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_CATEGORY),
                @Index(name = SchemaIndexConstantName.IDX_RESOURCE_TENANT_STATUS,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_STATUS),
                @Index(name = SchemaIndexConstantName.IDX_RESOURCE_TENANT_CLASS,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SCHOOL_CLASS),
                @Index(name = SchemaIndexConstantName.IDX_RESOURCE_TENANT_SERVICE,
                        columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SERVICE)
        })
public class Resource extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable,
        IStatusAssignable<IEnumResourceStatus.Types> {

    @Id
    @SequenceGenerator(name = "resource_seq_generator", sequenceName = "resource_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "resource_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE,
            length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION,
            length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY,
            length = IEnumResourceCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumResourceCategory.Types category;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SUB_CATEGORY, length = 100)
    private String subCategory;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumResourceStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumResourceStatus.Types status;

    // ── Ownership / allocation ─────────────────────────────────────────────
    @Column(name = SchemaColumnConstantName.C_SERVICE)
    private Long serviceId;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_CLASS)
    private Long classId;

    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE)
    private Long responsibleId;

    @Column(name = SchemaColumnConstantName.C_ASSIGNED_TO)
    private Long assignedToId;

    @Column(name = SchemaColumnConstantName.C_ROOM)
    private Long roomId;

    // ── Stock ──────────────────────────────────────────────────────────────
    @Column(name = SchemaColumnConstantName.C_QUANTITY)
    private Integer quantity;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_UNIT, length = 20)
    private String unit;

    // ── Financial / lifecycle ──────────────────────────────────────────────
    @Criteria
    @Column(name = SchemaColumnConstantName.C_ACQUISITION_DATE)
    private LocalDate acquisitionDate;

    @Column(name = SchemaColumnConstantName.C_LIFETIME_YEARS)
    private Integer lifetimeYears;

    @Column(name = SchemaColumnConstantName.C_PURCHASE_COST,
            precision = 15, scale = 2)
    private BigDecimal purchaseCost;

    @Column(name = SchemaColumnConstantName.C_CURRENCY, length = 3)
    private String currency;

    @Column(name = SchemaColumnConstantName.C_SUPPLIER)
    private Long supplierId;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SERIAL_NUMBER, length = 100)
    private String serialNumber;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;
}