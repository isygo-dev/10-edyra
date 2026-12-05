package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaIndexConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_STUDENT_ATTENDANCE_CORRECTION_REQUEST,
        indexes = @Index(name = SchemaIndexConstantName.IDX_ATTENDANCE_CORRECTION_PENDING,
                columnList = SchemaColumnConstantName.C_TENANT + ","
                        + SchemaColumnConstantName.C_REQUEST_STATE + ","
                        + SchemaColumnConstantName.C_REQUESTED_AT))
public class StudentAttendanceCorrectionRequest extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "student_attendance_correction_request_seq_generator",
            sequenceName = "student_attendance_correction_request_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "student_attendance_correction_request_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_STUDENT_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String studentCode;

    @Column(name = SchemaColumnConstantName.C_SCHOOL_CLASS_CODE, length = SchemaConstantSize.CODE, nullable = false)
    private String classCode;

    @Column(name = SchemaColumnConstantName.C_SLOT_ID, nullable = false)
    private Long slotId;

    @Column(name = SchemaColumnConstantName.C_ATTENDANCE_DATE, nullable = false)
    private LocalDate attendanceDate;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_FROM_STATUS, length = IEnumAttendanceStatus.STR_ENUM_SIZE)
    private IEnumAttendanceStatus.Types fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TO_STATUS, length = IEnumAttendanceStatus.STR_ENUM_SIZE)
    private IEnumAttendanceStatus.Types toStatus;

    @Column(name = SchemaColumnConstantName.C_FROM_ARRIVAL_TIME)
    private LocalTime fromArrivalTime;

    @Column(name = SchemaColumnConstantName.C_TO_ARRIVAL_TIME)
    private LocalTime toArrivalTime;

    @Column(name = SchemaColumnConstantName.C_REQUEST_STATE, length = 24, nullable = false)
    private String requestState;

    @Column(name = SchemaColumnConstantName.C_REQUESTED_BY, length = SchemaConstantSize.CODE, nullable = false)
    private String requestedBy;

    @Column(name = SchemaColumnConstantName.C_REQUESTED_AT, nullable = false)
    private LocalDateTime requestedAt;

    @Column(name = SchemaColumnConstantName.C_REASON, length = 500)
    private String reason;

    @Column(name = SchemaColumnConstantName.C_REVIEWED_BY, length = SchemaConstantSize.CODE)
    private String reviewedBy;

    @Column(name = SchemaColumnConstantName.C_REVIEWED_AT)
    private LocalDateTime reviewedAt;

    @Column(name = SchemaColumnConstantName.C_REVIEW_REASON, length = 500)
    private String reviewReason;
}
