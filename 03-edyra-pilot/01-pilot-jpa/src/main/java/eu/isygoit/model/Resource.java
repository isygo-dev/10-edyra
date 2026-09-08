package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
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
@Table(name = SchemaTableConstantName.T_RESOURCE,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_RESOURCE_TENANT_CODE,
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}))
public class Resource extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "resource_seq", sequenceName = "resource_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "resource_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_CODE, nullable = false, length = 30)
    private String code;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY, length = IEnumResourceCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumResourceCategory.Types category;

    @Column(name = SchemaColumnConstantName.C_SUB_CATEGORY, length = 100)
    private String subCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumResourceStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumResourceStatus.Types status;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_ACQUISITION_DATE)
    private LocalDate acquisitionDate;

    @Column(name = SchemaColumnConstantName.C_LIFETIME_YEARS)
    private Integer lifetimeYears;

    @Column(name = SchemaColumnConstantName.C_PURCHASE_COST)
    private Double purchaseCost;

    @Column(name = SchemaColumnConstantName.C_SUPPLIER, length = 200)
    private String supplier;

    @Column(name = SchemaColumnConstantName.C_SERIAL_NUMBER, length = 100)
    private String serialNumber;

    @Column(name = SchemaColumnConstantName.C_LOCATION, length = 255)
    private String location;

    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE, length = 100)
    private String responsible;

    @Column(name = SchemaColumnConstantName.C_ASSIGNED_TO, length = 100)
    private String assignedTo;

    @Lob
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;
}