package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumStatusChangeReason;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.time.LocalDate;

/**
 * One change of status of a student or an enrollment: what it was, what it became, when it took effect, why, and
 * who did it. Written by the status workflow only, never updated or deleted: it is the audit trail of the
 * lifecycle (a leaving student, a cancelled enrollment, a suspension).
 *
 * <p>The statuses are stored as the names of the constants of {@code IEnumStudentStatus.Types} or
 * {@code IEnumEnrollmentStatus.Types}, according to {@link #subjectType}; the subject is identified by its business
 * code, like the other pilot entities.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_STATUS_CHANGE,
        indexes = @Index(name = SchemaIndexConstantName.IDX_STATUS_CHANGE_SUBJECT,
                columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_SUBJECT_TYPE
                        + "," + SchemaColumnConstantName.C_SUBJECT_REF))
public class StatusChange extends AuditableEntity<Long> implements ITenantAssignable {

    /** Subject type of a student status change. */
    public static final String STUDENT = "STUDENT";
    /** Subject type of an enrollment status change. */
    public static final String ENROLLMENT = "ENROLLMENT";

    @Id
    @SequenceGenerator(name = "status_change_seq_generator",
            sequenceName = "status_change_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "status_change_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_TYPE, length = 16, nullable = false, updatable = false)
    private String subjectType;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_REF, length = SchemaConstantSize.CODE,
            nullable = false, updatable = false)
    private String subjectRef;

    @Column(name = SchemaColumnConstantName.C_FROM_STATUS, length = 24, updatable = false)
    private String fromStatus;

    @Column(name = SchemaColumnConstantName.C_TO_STATUS, length = 24, nullable = false, updatable = false)
    private String toStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_REASON, length = IEnumStatusChangeReason.STR_ENUM_SIZE,
            updatable = false)
    private IEnumStatusChangeReason.Types reason;

    @Column(name = SchemaColumnConstantName.C_STATUS_COMMENT, length = 500, updatable = false)
    private String comment;

    @Column(name = SchemaColumnConstantName.C_EFFECTIVE_DATE, nullable = false, updatable = false)
    private LocalDate effectiveDate;

    /** The user, or {@code system} for a change caused by another status change. */
    @Column(name = SchemaColumnConstantName.C_CHANGED_BY, length = 100, nullable = false, updatable = false)
    private String changedBy;

    @Column(name = SchemaColumnConstantName.C_CHANGED_AT, nullable = false, updatable = false)
    private Instant changedAt;
}
