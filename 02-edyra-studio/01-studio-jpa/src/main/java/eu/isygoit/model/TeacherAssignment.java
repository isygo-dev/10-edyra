package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.enums.IEnumAssignmentType;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Homework set by a teacher for a class. Distinct from PILOT's enrollment {@code Assignment}. The class is a PILOT
 * code; its members are resolved when needed, never copied here.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_TEACHER_ASSIGNMENT,
        indexes = @Index(name = "IDX_TEACHER_ASSIGNMENT_TEACHER", columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_TEACHER_CODE + ","
                + SchemaColumnConstantName.C_STATUS))
public class TeacherAssignment extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "teacher_assignment_seq_generator", sequenceName = "teacher_assignment_sequence",
            allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "teacher_assignment_seq_generator")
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

    @Column(name = SchemaColumnConstantName.C_INSTRUCTIONS, length = 4000)
    private String instructions;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TYPE, length = IEnumAssignmentType.STR_ENUM_SIZE, nullable = false)
    private IEnumAssignmentType.Types type;

    @Column(name = SchemaColumnConstantName.C_CLASS_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String classCode;

    @Column(name = SchemaColumnConstantName.C_CLASS_NAME, length = SchemaConstantSize.S_NAME)
    private String className;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_CODE, length = SchemaConstantSize.CODE)
    private String subjectCode;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_NAME, length = SchemaConstantSize.S_NAME)
    private String subjectName;

    @Column(name = SchemaColumnConstantName.C_ASSIGNED_DATE)
    private LocalDate assignedDate;

    @Column(name = SchemaColumnConstantName.C_DUE_DATE)
    private LocalDateTime dueDate;

    @Column(name = SchemaColumnConstantName.C_ESTIMATED_MINUTES)
    private Integer estimatedMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumAssignmentStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumAssignmentStatus.Types status;

    /** The diary entry this homework was set in, if any (a reference only). */
    @Column(name = SchemaColumnConstantName.C_DELIVERY_ID)
    private Long deliveryId;

    @Column(name = SchemaColumnConstantName.C_PUBLISHED_AT)
    private LocalDateTime publishedAt;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_DUE_DATE)
    private LocalDateTime previousDueDate;

    @Column(name = SchemaColumnConstantName.C_CANCELLATION_REASON, length = 500)
    private String cancellationReason;

    @Version
    @Column(name = SchemaColumnConstantName.C_ENTITY_VERSION, nullable = false)
    private Long version;
}
