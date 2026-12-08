package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_COVER_LESSON_PLAN,
        uniqueConstraints = @UniqueConstraint(name = "UK_COVER_PLAN_SLOT_DATE",
                columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_SLOT_ID,
                        SchemaColumnConstantName.C_LESSON_DATE}))
public class CoverLessonPlan extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "cover_lesson_plan_seq_generator",
            sequenceName = "cover_lesson_plan_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cover_lesson_plan_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_SLOT_ID, nullable = false, updatable = false)
    private Long slotId;

    @Column(name = SchemaColumnConstantName.C_LESSON_DATE, nullable = false, updatable = false)
    private LocalDate lessonDate;

    @Column(name = SchemaColumnConstantName.C_TEACHER, length = SchemaConstantSize.CODE,
            nullable = false, updatable = false)
    private String teacherCode;

    @Column(name = SchemaColumnConstantName.C_TITLE, length = SchemaConstantSize.S_NAME, nullable = false)
    private String title;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION_LONG)
    private String content;

    @ColumnDefault("false")
    @Column(name = SchemaColumnConstantName.C_SHARED_WITH_COVER, nullable = false)
    private boolean sharedWithCover;
}
