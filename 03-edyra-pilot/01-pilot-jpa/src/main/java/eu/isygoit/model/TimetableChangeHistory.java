package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.enums.IEnumTimetableChangeType;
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
@Table(name = SchemaTableConstantName.T_TIME_TABLE_CHANGE_HISTORY)
public class TimetableChangeHistory extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "timetable_change_history_seq_generator",
            sequenceName = "timetable_change_history_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_change_history_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT,
            updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_TIME_TABLE, length = SchemaConstantSize.CODE, nullable = false)
    private String timetableCode;

    @Column(name = SchemaColumnConstantName.C_SLOT_ID)
    private Long slotId;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CHANGE_TYPE,
            length = IEnumTimetableChangeType.STR_ENUM_SIZE, nullable = false)
    private IEnumTimetableChangeType.Types changeType;

    @Column(name = SchemaColumnConstantName.C_CHANGED_BY, length = 100, nullable = false)
    private String changedBy;

    @Column(name = SchemaColumnConstantName.C_CHANGED_AT, nullable = false)
    private LocalDateTime changedAt;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_TEACHER, length = SchemaConstantSize.CODE)
    private String previousTeacher;

    @Column(name = SchemaColumnConstantName.C_NEW_TEACHER, length = SchemaConstantSize.CODE)
    private String newTeacher;

    @Column(name = SchemaColumnConstantName.C_PREVIOUS_ROOM, length = SchemaConstantSize.CODE)
    private String previousRoom;

    @Column(name = SchemaColumnConstantName.C_NEW_ROOM, length = SchemaConstantSize.CODE)
    private String newRoom;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String details;
}
