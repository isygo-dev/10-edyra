package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAssignmentStatus;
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
@Table(name = SchemaTableConstantName.T_ASSIGNMENT,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_ASSIGNMENT_ENROLLMENT, columnList = SchemaColumnConstantName.C_ENROLLMENT_ID),
                @Index(name = SchemaIndexConstantName.IDX_ASSIGNMENT_CLASS, columnList = SchemaColumnConstantName.C_CLASS_ID)
        })
public class Assignment extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "assignment_seq", sequenceName = "assignment_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "assignment_seq")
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
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ASSIGNMENT_REF_ENROLLMENT))
    private Enrollment enrollmentRef;

    /**
     * Write-side of the {@code schoolClass} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_CLASS_ID)
    private Long classId;

    /**
     * Read-only navigation to the full {@link SchoolClass} entity, mapped to the
     * same column as {@link #classId}.
     * <p>
     * Marked {@code insertable = false, updatable = false} so Hibernate does
     * not write the column twice — the write side is handled by
     * {@link #classId}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_CLASS_ID,
            referencedColumnName = SchemaColumnConstantName.C_ID,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ASSIGNMENT_REF_CLASS))
    private SchoolClass classRef;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_ASSIGNMENT_DATE)
    private LocalDate assignmentDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_END_DATE)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumAssignmentStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumAssignmentStatus.Types status;
}