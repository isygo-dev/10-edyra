package eu.isygoit.model;

import eu.isygoit.enums.IEnumTeacherAbsenceCategory;
import eu.isygoit.enums.IEnumTeacherAbsenceStatus;
import eu.isygoit.constants.TenantConstants;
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
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = SchemaTableConstantName.T_TEACHER_ABSENCE_REQUEST)
public class TeacherAbsenceRequest extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "teacher_absence_request_seq_generator",
            sequenceName = "teacher_absence_request_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "teacher_absence_request_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_TEACHER_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String teacherCode;

    @Column(name = SchemaColumnConstantName.C_START_DATE, nullable = false)
    private LocalDate dateFrom;

    @Column(name = SchemaColumnConstantName.C_END_DATE, nullable = false)
    private LocalDate dateUntil;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY,
            length = IEnumTeacherAbsenceCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumTeacherAbsenceCategory.Types category;

    @Column(name = SchemaColumnConstantName.C_NOTES, length = 500)
    private String note;

    @Column(name = SchemaColumnConstantName.C_COVER_WORK, length = 2000)
    private String coverWork;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumTeacherAbsenceStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTeacherAbsenceStatus.Types status;

    @Column(name = SchemaColumnConstantName.C_REQUESTED_BY, length = 100, nullable = false)
    private String requestedBy;

    @Column(name = SchemaColumnConstantName.C_REQUESTED_AT, nullable = false)
    private LocalDateTime requestedAt;

    @Column(name = SchemaColumnConstantName.C_REVIEWED_BY, length = 100)
    private String reviewedBy;

    @Column(name = SchemaColumnConstantName.C_REVIEWED_AT)
    private LocalDateTime reviewedAt;

    @Column(name = SchemaColumnConstantName.C_REVIEW_COMMENT, length = 500)
    private String reviewComment;
}
