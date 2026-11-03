package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumTimetableReplacementStatus;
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
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = SchemaTableConstantName.T_TIME_TABLE_REPLACEMENT_REQUEST)
public class TimetableReplacementRequest extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "timetable_replacement_request_seq_generator",
            sequenceName = "timetable_replacement_request_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_replacement_request_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_TIME_TABLE, length = SchemaConstantSize.CODE, nullable = false)
    private String timetableCode;

    @Column(name = SchemaColumnConstantName.C_SLOT_ID, nullable = false)
    private Long slotId;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_TEACHER, length = SchemaConstantSize.CODE)
    private String previousTeacher;

    @Column(name = SchemaColumnConstantName.C_NEW_TEACHER, length = SchemaConstantSize.CODE)
    private String newTeacher;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_ROOM, length = SchemaConstantSize.CODE)
    private String previousRoom;

    @Column(name = SchemaColumnConstantName.C_NEW_ROOM, length = SchemaConstantSize.CODE)
    private String newRoom;

    @Column(name = SchemaColumnConstantName.C_REASON, length = SchemaConstantSize.DESCRIPTION, nullable = false)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumTimetableReplacementStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTimetableReplacementStatus.Types status;

    @Column(name = SchemaColumnConstantName.C_REQUESTED_BY, length = 100, nullable = false)
    private String requestedBy;

    @Column(name = SchemaColumnConstantName.C_REQUESTED_AT, nullable = false)
    private LocalDateTime requestedAt;

    @Column(name = SchemaColumnConstantName.C_REVIEWED_BY, length = 100)
    private String reviewedBy;

    @Column(name = SchemaColumnConstantName.C_REVIEWED_AT)
    private LocalDateTime reviewedAt;

    @Column(name = SchemaColumnConstantName.C_REVIEW_COMMENT, length = SchemaConstantSize.DESCRIPTION)
    private String reviewComment;
}
