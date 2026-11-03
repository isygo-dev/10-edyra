package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumImprovementActionStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaSequenceConstantName;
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
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_PEDAGOGICAL_IMPROVEMENT_ACTION,
        indexes = @Index(name = SchemaIndexConstantName.IDX_PEDAGOGICAL_ACTION_REEVALUATION_PERIOD,
                columnList = SchemaColumnConstantName.C_TENANT + ","
                        + SchemaColumnConstantName.C_REEVALUATION_PERIOD_CODE))
public class PedagogicalImprovementAction extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = SchemaSequenceConstantName.GEN_PEDAGOGICAL_IMPROVEMENT_ACTION,
            sequenceName = SchemaSequenceConstantName.SEQ_PEDAGOGICAL_IMPROVEMENT_ACTION, allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = SchemaSequenceConstantName.GEN_PEDAGOGICAL_IMPROVEMENT_ACTION)
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_BASELINE_PERIOD_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String baselinePeriodCode;

    @Column(name = SchemaColumnConstantName.C_REEVALUATION_PERIOD_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String reevaluationPeriodCode;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_LEVEL_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String schoolLevelCode;

    @Column(name = SchemaColumnConstantName.C_CLASS_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String classCode;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String subjectCode;

    @Column(name = SchemaColumnConstantName.C_RESPONSIBLE_STAFF_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String responsibleStaffCode;

    @Column(name = SchemaColumnConstantName.C_ACTION_TEXT, nullable = false, length = 2000)
    private String actionText;

    @Column(name = SchemaColumnConstantName.C_BASELINE_AVERAGE, nullable = false, precision = 8, scale = 3)
    private BigDecimal baselineAverage;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_IMPROVEMENT_ACTION_STATUS, nullable = false, length = 20)
    @Builder.Default
    private IEnumImprovementActionStatus.Types status = IEnumImprovementActionStatus.Types.ASSIGNED;
}
