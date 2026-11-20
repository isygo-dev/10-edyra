package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumPaymentMethod;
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

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_PAYMENT,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_PAYMENT_CODE,
                columnNames = SchemaColumnConstantName.C_CODE),
        indexes = @Index(name = SchemaIndexConstantName.IDX_PAYMENT_ENROLLMENT, columnList = SchemaColumnConstantName.C_ENROLLMENT))
public class Payment extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable {

    @Id
    @SequenceGenerator(name = "payment_seq_generator", sequenceName = "payment_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    /**
     * Write-side of the {@code enrollment} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_ENROLLMENT)
    private Long enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_ENROLLMENT,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_PAYMENT_REF_ENROLLMENT))
    private Enrollment enrollmentRef;

    @Column(name = SchemaColumnConstantName.C_AMOUNT, nullable = false)
    private Double amount;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_PAYMENT_DATE, nullable = false)
    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PAYMENT_METHOD, length = IEnumPaymentMethod.STR_ENUM_SIZE, nullable = false)
    private IEnumPaymentMethod.Types paymentMethod;

    @Column(name = SchemaColumnConstantName.C_REFERENCE, length = 50)
    private String reference;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;
}