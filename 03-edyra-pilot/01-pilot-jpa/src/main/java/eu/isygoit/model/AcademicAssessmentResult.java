package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaSequenceConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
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
@Table(name = SchemaTableConstantName.T_ACADEMIC_ASSESSMENT_RESULT,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_ACADEMIC_ASSESSMENT_RESULT_STUDENT,
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_ASSESSMENT_ID,
                        SchemaColumnConstantName.C_STUDENT_CODE}),
        indexes = @Index(name = SchemaIndexConstantName.IDX_ACADEMIC_ASSESSMENT_RESULT,
                columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_ASSESSMENT_ID))
public class AcademicAssessmentResult extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = SchemaSequenceConstantName.GEN_ACADEMIC_ASSESSMENT_RESULT,
            sequenceName = SchemaSequenceConstantName.SEQ_ACADEMIC_ASSESSMENT_RESULT, allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = SchemaSequenceConstantName.GEN_ACADEMIC_ASSESSMENT_RESULT)
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_ASSESSMENT_ID, nullable = false)
    private Long assessmentId;

    @Column(name = SchemaColumnConstantName.C_STUDENT_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String studentCode;

    @Column(name = SchemaColumnConstantName.C_ASSESSMENT_SCORE, nullable = false, precision = 8, scale = 3)
    private BigDecimal score;
}
