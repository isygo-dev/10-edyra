package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_RECEIPT,
        indexes = @Index(name = SchemaIndexConstantName.IDX_RECEIPT_MESSAGE, columnList = SchemaColumnConstantName.C_MESSAGE_ID))
public class Receipt extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "receipt_seq", sequenceName = "receipt_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "receipt_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    /**
     * Write-side of the {@code message} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_MESSAGE_ID)
    private Long messageId;

    /**
     * Read-only navigation to the full {@link Message} entity, mapped to the
     * same column as {@link #messageId}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does
     * not write the column twice — the write side is handled by
     * {@link #messageId}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_MESSAGE_ID,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_RECEIPT_REF_MESSAGE))
    private Message messageRef;

    @Column(name = SchemaColumnConstantName.C_RECIPIENT_NAME, length = 100)
    private String recipientName;

    @Column(name = SchemaColumnConstantName.C_RECIPIENT_PROFILE, length = 20)
    private String recipientProfile;

    @Builder.Default
    @ColumnDefault("false")
    @Column(name = SchemaColumnConstantName.C_READ, nullable = false)
    private Boolean read = false;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_READ_DATE)
    private LocalDateTime readDate;
}