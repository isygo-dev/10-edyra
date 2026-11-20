package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumRiskAssessmentStatus;
import eu.isygoit.enums.IEnumRiskLevel;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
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
@Table(name = SchemaTableConstantName.T_RISK_ASSESSMENT)
public class RiskAssessment extends AuditableEntity<Long> implements ITenantAssignable,
        IStatusAssignable<IEnumRiskAssessmentStatus.Types> {

    @Id
    @SequenceGenerator(name = "risk_assessment_seq_generator", sequenceName = "risk_assessment_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "risk_assessment_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_RISK_LEVEL, length = IEnumRiskLevel.STR_ENUM_SIZE, nullable = false)
    private IEnumRiskLevel.Types riskLevel;

    @Column(name = SchemaColumnConstantName.C_CATEGORY, length = 50)
    private String category;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_ASSESSMENT_DATE)
    private LocalDate assessmentDate;

    @Temporal(TemporalType.DATE)
    @Column(name = SchemaColumnConstantName.C_REVIEW_DATE)
    private LocalDate reviewDate;

    @Lob
    @Column(name = SchemaColumnConstantName.C_MITIGATION_PLAN)
    private String mitigationPlan;

    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE, length = 100)
    private String responsible;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumRiskAssessmentStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumRiskAssessmentStatus.Types status;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = SchemaColumnConstantName.C_NOTES)
    private String notes;
}