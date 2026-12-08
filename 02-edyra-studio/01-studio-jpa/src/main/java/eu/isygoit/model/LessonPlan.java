package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumLessonPlanStatus;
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
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

/**
 * A reusable lesson preparation of one teacher (private to its author). Not a dated lesson: it has no roster and no
 * date. Subject and level are PILOT codes, never joined.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_LESSON_PLAN,
        indexes = @Index(name = "IDX_LESSON_PLAN_TEACHER", columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_TEACHER_CODE + ","
                + SchemaColumnConstantName.C_STATUS))
public class LessonPlan extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "lesson_plan_seq_generator", sequenceName = "lesson_plan_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "lesson_plan_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_TEACHER_CODE, length = SchemaConstantSize.CODE, nullable = false, updatable = false)
    private String teacherCode;

    @Column(name = SchemaColumnConstantName.C_TITLE, length = SchemaConstantSize.S_NAME, nullable = false)
    private String title;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_CODE, length = SchemaConstantSize.CODE)
    private String subjectCode;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_NAME, length = SchemaConstantSize.S_NAME)
    private String subjectName;

    @Column(name = SchemaColumnConstantName.C_LEVEL_CODE, length = SchemaConstantSize.CODE)
    private String levelCode;

    @Column(name = SchemaColumnConstantName.C_OBJECTIVES, length = 2000)
    private String objectives;

    @Column(name = SchemaColumnConstantName.C_SEQUENCE_TEXT, length = 4000)
    private String sequence;

    /** The steps of the lesson, in order (their own table, saved and deleted with the plan). */
    @jakarta.persistence.ElementCollection
    @jakarta.persistence.CollectionTable(name = SchemaTableConstantName.T_LESSON_PLAN_STEP,
            joinColumns = @jakarta.persistence.JoinColumn(name = SchemaColumnConstantName.C_PLAN_ID))
    @jakarta.persistence.OrderColumn(name = SchemaColumnConstantName.C_POSITION)
    @org.hibernate.annotations.BatchSize(size = 50)
    @lombok.Builder.Default
    private java.util.List<LessonPlanStep> steps = new java.util.ArrayList<>();

    @Column(name = SchemaColumnConstantName.C_MATERIALS, length = 1000)
    private String materials;

    @Column(name = SchemaColumnConstantName.C_DIFFERENTIATION, length = 1000)
    private String differentiation;

    @Column(name = SchemaColumnConstantName.C_DURATION_MINUTES)
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumLessonPlanStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumLessonPlanStatus.Types status;

    /** The plan this one was duplicated from, kept for traceability only. */
    @Column(name = SchemaColumnConstantName.C_SOURCE_PLAN_ID, updatable = false)
    private Long sourcePlanId;

    @Version
    @Column(name = SchemaColumnConstantName.C_ENTITY_VERSION, nullable = false)
    private Long version;
}
