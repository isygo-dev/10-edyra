package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumLessonDeliveryStatus;
import eu.isygoit.enums.IEnumObjectivesReached;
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
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One diary entry: what was actually taught in a lesson (one per timetable slot and date). Slot, class and subject
 * belong to PILOT and are referenced by id/code, with the display names kept only to read an old entry.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_LESSON_DELIVERY,
        uniqueConstraints = @UniqueConstraint(name = "UK_LESSON_DELIVERY_SLOT_DATE",
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_SLOT_ID,
                        SchemaColumnConstantName.C_LESSON_DATE}),
        indexes = @Index(name = "IDX_LESSON_DELIVERY_TEACHER", columnList = SchemaColumnConstantName.C_TENANT + "," + SchemaColumnConstantName.C_TEACHER_CODE + ","
                + SchemaColumnConstantName.C_LESSON_DATE))
public class LessonDelivery extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "lesson_delivery_seq_generator", sequenceName = "lesson_delivery_sequence",
            allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "lesson_delivery_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_TEACHER_CODE, length = SchemaConstantSize.CODE, nullable = false, updatable = false)
    private String teacherCode;

    @Column(name = SchemaColumnConstantName.C_SLOT_ID, nullable = false, updatable = false)
    private Long slotId;

    @Column(name = SchemaColumnConstantName.C_LESSON_DATE, nullable = false, updatable = false)
    private LocalDate lessonDate;

    @Column(name = SchemaColumnConstantName.C_CLASS_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String classCode;

    @Column(name = SchemaColumnConstantName.C_CLASS_NAME, length = SchemaConstantSize.S_NAME)
    private String className;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_CODE, length = SchemaConstantSize.CODE)
    private String subjectCode;

    @Column(name = SchemaColumnConstantName.C_SUBJECT_NAME, length = SchemaConstantSize.S_NAME)
    private String subjectName;

    /** The lesson plan this lesson was prepared with, if any. */
    @Column(name = SchemaColumnConstantName.C_PLAN_ID)
    private Long planId;

    @Column(name = SchemaColumnConstantName.C_PLAN_TITLE, length = SchemaConstantSize.S_NAME)
    private String planTitle;

    @Column(name = SchemaColumnConstantName.C_CONTENT_COVERED, length = 4000)
    private String contentCovered;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_OBJECTIVES_REACHED, length = IEnumObjectivesReached.STR_ENUM_SIZE)
    private IEnumObjectivesReached.Types objectivesReached;

    @Column(name = SchemaColumnConstantName.C_ADAPTATIONS, length = 1000)
    private String adaptations;

    @Column(name = SchemaColumnConstantName.C_RESOURCES, length = 1000)
    private String resources;

    @Column(name = SchemaColumnConstantName.C_REMARKS, length = 1000)
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumLessonDeliveryStatus.STR_ENUM_SIZE,
            nullable = false)
    private IEnumLessonDeliveryStatus.Types status;

    /** Number of edits made after the entry was published. */
    @ColumnDefault("0")
    @Column(name = SchemaColumnConstantName.C_REVISION, nullable = false)
    private int revision;

    @Column(name = SchemaColumnConstantName.C_PUBLISHED_AT)
    private LocalDateTime publishedAt;

    @Column(name = SchemaColumnConstantName.C_LAST_EDITED_AT)
    private LocalDateTime lastEditedAt;

    @Column(name = SchemaColumnConstantName.C_WITHDRAWAL_REASON, length = 500)
    private String withdrawalReason;

    @Version
    @Column(name = SchemaColumnConstantName.C_ENTITY_VERSION, nullable = false)
    private Long version;
}
