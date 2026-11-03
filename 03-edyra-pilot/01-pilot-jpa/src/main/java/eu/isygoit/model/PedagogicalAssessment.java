package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaSequenceConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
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
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_PEDAGOGICAL_ASSESSMENT,
        uniqueConstraints = @UniqueConstraint(name = SchemaUcConstantName.UC_PEDAGOGICAL_ASSESSMENT_COMPARISON_KEY,
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_PERIOD_CODE,
                        SchemaColumnConstantName.C_CLASS_CODE, SchemaColumnConstantName.C_SUBJECT_CODE,
                        SchemaColumnConstantName.C_COMPARISON_KEY}),
        indexes = @Index(name = SchemaIndexConstantName.IDX_PEDAGOGICAL_ASSESSMENT_TENANT_PERIOD,
                columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_PERIOD_CODE))
public class PedagogicalAssessment extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = SchemaSequenceConstantName.GEN_PEDAGOGICAL_ASSESSMENT,
            sequenceName = SchemaSequenceConstantName.SEQ_PEDAGOGICAL_ASSESSMENT, allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = SchemaSequenceConstantName.GEN_PEDAGOGICAL_ASSESSMENT)
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_PERIOD_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String periodCode;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_LEVEL_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String schoolLevelCode;

    @Column(name = SchemaColumnConstantName.C_CLASS_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String classCode;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_CODE, nullable = false, length = SchemaConstantSize.CODE)
    private String subjectCode;

    @Column(name = SchemaColumnConstantName.C_COMPARISON_KEY, nullable = false, length = 100)
    private String comparisonKey;

    @Column(name = SchemaColumnConstantName.C_NAME, nullable = false, length = 150)
    private String name;

    @Column(name = SchemaColumnConstantName.C_ASSESSMENT_MAXIMUM_SCORE, nullable = false, precision = 8, scale = 3)
    private BigDecimal maximumScore;

    @Column(name = SchemaColumnConstantName.C_ASSESSMENT_WEIGHT, nullable = false, precision = 8, scale = 3)
    private BigDecimal weight;

    @Column(name = SchemaColumnConstantName.C_GRADING_POLICY_ID, nullable = false)
    private Long gradingPolicyId;

    @Column(name = SchemaColumnConstantName.C_BENCHMARK_SCORE, precision = 8, scale = 3)
    private BigDecimal benchmarkScore;

    @Column(name = SchemaColumnConstantName.C_BENCHMARK_SOURCE, length = 200)
    private String benchmarkSource;

    @Column(name = SchemaColumnConstantName.C_BENCHMARK_SOURCE_URL, length = 1000)
    private String benchmarkSourceUrl;

    @Column(name = SchemaColumnConstantName.C_BENCHMARK_REFERENCE_DATE)
    private LocalDate benchmarkReferenceDate;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_PEDAGOGICAL_ASSESSMENT_POPULATION,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_ASSESSMENT_ID,
                    referencedColumnName = SchemaColumnConstantName.C_ID, nullable = false,
                    foreignKey = @jakarta.persistence.ForeignKey(
                            name = SchemaFkConstantName.FK_PED_ASSESSMENT_POPULATION_REF_ASSESSMENT)),
            uniqueConstraints = @UniqueConstraint(
                    name = SchemaUcConstantName.UC_PEDAGOGICAL_ASSESSMENT_POPULATION_STUDENT,
                    columnNames = {SchemaColumnConstantName.C_ASSESSMENT_ID,
                            SchemaColumnConstantName.C_STUDENT_CODE}))
    @Column(name = SchemaColumnConstantName.C_STUDENT_CODE, nullable = false, length = SchemaConstantSize.CODE)
    @Builder.Default
    private Set<String> expectedStudentCodes = new LinkedHashSet<>();
}
