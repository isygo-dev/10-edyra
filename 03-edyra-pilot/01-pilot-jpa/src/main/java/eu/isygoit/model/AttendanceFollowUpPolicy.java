package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumFollowUpPolicyState;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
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
import jakarta.persistence.UniqueConstraint;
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
@Table(name = SchemaTableConstantName.T_ATTENDANCE_FOLLOW_UP_POLICY,
        uniqueConstraints = @UniqueConstraint(name = "UC_ATTENDANCE_FOLLOW_UP_POLICY_REVISION",
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_POLICY_REVISION}),
        indexes = @Index(name = "IDX_ATTENDANCE_FOLLOW_UP_POLICY_TENANT_STATE",
                columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_POLICY_STATE))
public class AttendanceFollowUpPolicy extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "attendance_follow_up_policy_seq_generator",
            sequenceName = "attendance_follow_up_policy_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "attendance_follow_up_policy_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_POLICY_REVISION, nullable = false)
    private Integer revision;

    @Column(name = SchemaColumnConstantName.C_WINDOW_DAYS, nullable = false)
    private Integer windowDays;

    @Column(name = SchemaColumnConstantName.C_ABSENCE_THRESHOLD, nullable = false)
    private Integer absenceThreshold;

    @Column(name = SchemaColumnConstantName.C_LATE_THRESHOLD, nullable = false)
    private Integer lateThreshold;

    @Column(name = SchemaColumnConstantName.C_ABSENCE_ESCALATION_THRESHOLD, nullable = false)
    private Integer absenceEscalationThreshold;

    @Column(name = SchemaColumnConstantName.C_LATE_ESCALATION_THRESHOLD, nullable = false)
    private Integer lateEscalationThreshold;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_POLICY_STATE, length = 24, nullable = false)
    @Builder.Default
    private IEnumFollowUpPolicyState.Types state = IEnumFollowUpPolicyState.Types.DRAFT;

    @Column(name = SchemaColumnConstantName.C_POLICY_SUBMITTED_BY, length = 150)
    private String submittedBy;

    @Column(name = SchemaColumnConstantName.C_SUBMITTED_AT)
    private LocalDateTime submittedAt;

    @Column(name = SchemaColumnConstantName.C_POLICY_APPROVED_BY, length = 150)
    private String approvedBy;

    @Column(name = SchemaColumnConstantName.C_APPROVED_AT)
    private LocalDateTime approvedAt;
}
