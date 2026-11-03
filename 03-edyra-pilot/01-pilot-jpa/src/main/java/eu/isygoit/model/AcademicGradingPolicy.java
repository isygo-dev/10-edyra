package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumGradingAggregationMethod;
import eu.isygoit.enums.IEnumGradingPolicyState;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaSequenceConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_ACADEMIC_GRADING_POLICY,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_ACADEMIC_GRADING_POLICY_TENANT_REVISION,
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_GRADING_POLICY_REVISION}),
        indexes = @Index(name = SchemaIndexConstantName.IDX_ACADEMIC_GRADING_POLICY_TENANT_STATE,
                columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_GRADING_POLICY_STATE))
public class AcademicGradingPolicy extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = SchemaSequenceConstantName.GEN_ACADEMIC_GRADING_POLICY,
            sequenceName = SchemaSequenceConstantName.SEQ_ACADEMIC_GRADING_POLICY, allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = SchemaSequenceConstantName.GEN_ACADEMIC_GRADING_POLICY)
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_GRADING_POLICY_REVISION, nullable = false)
    private Integer revision;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 100)
    private String name;

    @Column(name = SchemaColumnConstantName.C_GRADING_SCALE_MAXIMUM, nullable = false, precision = 8, scale = 3)
    private BigDecimal scaleMaximum;

    @Column(name = SchemaColumnConstantName.C_GRADING_PASS_THRESHOLD, nullable = false, precision = 8, scale = 3)
    private BigDecimal passThreshold;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_GRADING_AGGREGATION_METHOD, nullable = false, length = 20)
    private IEnumGradingAggregationMethod.Types aggregationMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_GRADING_POLICY_STATE, nullable = false, length = 24)
    @Builder.Default
    private IEnumGradingPolicyState.Types state = IEnumGradingPolicyState.Types.DRAFT;

    @Column(name = SchemaColumnConstantName.C_GRADING_POLICY_SUBMITTED_BY, length = 150)
    private String submittedBy;

    @Column(name = SchemaColumnConstantName.C_GRADING_POLICY_SUBMITTED_AT)
    private LocalDateTime submittedAt;

    @Column(name = SchemaColumnConstantName.C_GRADING_POLICY_APPROVED_BY, length = 150)
    private String approvedBy;

    @Column(name = SchemaColumnConstantName.C_GRADING_POLICY_APPROVED_AT)
    private LocalDateTime approvedAt;
}
