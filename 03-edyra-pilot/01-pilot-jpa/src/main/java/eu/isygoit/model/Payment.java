package eu.isygoit.model;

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

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_PAYMENT,
        indexes = @Index(name = SchemaIndexConstantName.IDX_PAYMENT_ENROLLMENT, columnList = SchemaColumnConstantName.C_ENROLLMENT_ID))
public class Payment extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "payment_seq", sequenceName = "payment_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /**
     * Write-side of the {@code enrollment} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_ENROLLMENT_ID)
    private Long enrollmentId;

    /**
     * Read-only navigation to the full {@link Enrollment} entity, mapped to the
     * same column as {@link #enrollmentId}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does
     * not write the column twice — the write side is handled by
     * {@link #enrollmentId}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_ENROLLMENT_ID,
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

    @Lob
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;
}