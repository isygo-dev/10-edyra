package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_TIMETABLE_SLOT,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SLOT_TIMETABLE, columnList = SchemaColumnConstantName.C_TIMETABLE_ID),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_SUBJECT, columnList = SchemaColumnConstantName.C_SUBJECT_ID),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_TEACHER, columnList = SchemaColumnConstantName.C_TEACHER_ID),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_ROOM, columnList = SchemaColumnConstantName.C_ROOM_ID)
        })
public class TimetableSlot extends AuditableEntity<Long> implements ITenantAssignable, DayTimeSlot<LocalTime, IEnumTimeSlotStatus.Types> {

    @Id
    @SequenceGenerator(name = "timetable_slot_seq", sequenceName = "timetable_slot_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_slot_seq")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_TITLE, length = 100)
    private String title;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Column(name = SchemaColumnConstantName.C_OWNER, length = 100)
    private String owner;

    @Column(name = SchemaColumnConstantName.C_LOCATION, length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_DAY_OF_WEEK, nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(name = SchemaColumnConstantName.C_START_TIME, nullable = false)
    private LocalTime startTime;

    @Column(name = SchemaColumnConstantName.C_END_TIME, nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumTimeSlotStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTimeSlotStatus.Types status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_TIMETABLE_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SLOT_REF_TIMETABLE))
    private Timetable timetable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SUBJECT_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SLOT_REF_SUBJECT))
    private Subject subject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_TEACHER_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SLOT_REF_TEACHER))
    private Teacher teacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_ROOM_ID,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SLOT_REF_ROOM))
    private Room room;
}