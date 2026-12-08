package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import eu.isygoit.model.schema.SchemaUcConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_STUDENT_ATTENDANCE,
        uniqueConstraints = {
                @UniqueConstraint(name = SchemaUcConstantName.UC_STUDENT_ATTENDANCE_TENANT_CODE,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_CODE}),
                @UniqueConstraint(name = SchemaUcConstantName.UC_STUDENT_ATTENDANCE_CODE,
                        columnNames = SchemaColumnConstantName.C_CODE),
                @UniqueConstraint(name = SchemaUcConstantName.UC_STUDENT_ATTENDANCE_LESSON_STUDENT,
                        columnNames = {SchemaColumnConstantName.C_TENANT, SchemaColumnConstantName.C_SCHOOL_CLASS_CODE,
                                SchemaColumnConstantName.C_SLOT_ID, SchemaColumnConstantName.C_ATTENDANCE_DATE,
                                SchemaColumnConstantName.C_STUDENT_CODE})
        })
public class StudentAttendance extends AuditableEntity<Long>
        implements ITenantAssignable, ICodeAssignable, IStatusAssignable<IEnumAttendanceStatus.Types> {

    @Id
    @SequenceGenerator(name = "student_attendance_seq_generator",
            sequenceName = "student_attendance_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_attendance_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE,
            updatable = false, nullable = false)
    private String code;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_STUDENT_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String studentCode;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_SCHOOL_CLASS_CODE, length = SchemaConstantSize.CODE)
    private String classCode;

    @Column(name = SchemaColumnConstantName.C_SLOT_ID)
    private Long slotId;

    @Criteria
    @Column(name = SchemaColumnConstantName.C_ATTENDANCE_DATE, nullable = false)
    private LocalDate attendanceDate;

    @Criteria
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ATTENDANCE_STATUS,
            length = IEnumAttendanceStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumAttendanceStatus.Types status;

    @Column(name = SchemaColumnConstantName.C_ARRIVAL_TIME)
    private LocalTime arrivalTime;

    @Column(name = SchemaColumnConstantName.C_ATTENDANCE_NOTES, length = 500)
    private String notes;

    @Column(name = SchemaColumnConstantName.C_RECORDED_BY, length = SchemaConstantSize.CODE)
    private String recordedBy;
}
