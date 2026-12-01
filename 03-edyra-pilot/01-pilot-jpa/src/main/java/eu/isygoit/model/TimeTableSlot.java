package eu.isygoit.model;

import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.TimetableSlotSource;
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
import java.time.Instant;
import java.time.LocalTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_TIME_TABLE_SLOT,
        indexes = {
                @Index(name = SchemaIndexConstantName.IDX_SLOT_TIME_TABLE, columnList = SchemaColumnConstantName.C_TIME_TABLE),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_SUBJECT, columnList = SchemaColumnConstantName.C_SUBJECT),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_TEACHER, columnList = SchemaColumnConstantName.C_TEACHER),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_TEACHING_REQUIREMENT,
                        columnList = SchemaColumnConstantName.C_TEACHING_REQUIREMENT),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_ROOM, columnList = SchemaColumnConstantName.C_ROOM),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_TIMETABLE_TIME,
                        columnList = SchemaColumnConstantName.C_TIME_TABLE + ","
                                + SchemaColumnConstantName.C_DAY_OF_WEEK + ","
                                + SchemaColumnConstantName.C_START_TIME),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_TEACHER_TIME,
                        columnList = SchemaColumnConstantName.C_TEACHER + ","
                                + SchemaColumnConstantName.C_DAY_OF_WEEK + ","
                                + SchemaColumnConstantName.C_START_TIME),
                @Index(name = SchemaIndexConstantName.IDX_SLOT_ROOM_TIME,
                        columnList = SchemaColumnConstantName.C_ROOM + ","
                                + SchemaColumnConstantName.C_DAY_OF_WEEK + ","
                                + SchemaColumnConstantName.C_START_TIME)
        })
public class TimeTableSlot extends AuditableEntity<Long>
        implements DayTimeSlot<LocalTime, IEnumTimeSlotStatus.Types>,
        IStatusAssignable<IEnumTimeSlotStatus.Types> {

    @Id
    @SequenceGenerator(name = "timetable_slot_seq_generator", sequenceName = "timetable_slot_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_slot_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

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

    @Column(name = SchemaColumnConstantName.C_WEEK_PATTERN, length = 20)
    private String weekPattern = "DEFAULT";

    @Column(name = SchemaColumnConstantName.C_START_TIME, nullable = false)
    private LocalTime startTime;

    @Column(name = SchemaColumnConstantName.C_END_TIME, nullable = false)
    private LocalTime endTime;

    @Column(name = SchemaColumnConstantName.C_EXPECTED_HEADCOUNT)
    private Integer expectedHeadcount;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumTimeSlotStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTimeSlotStatus.Types status;

    /* ==================================================================
     * Timetable — not codifiable → write column Long, ref targets C_ID
     * ================================================================== */

    /**
     * Write-side of the {@code timetable} link: the foreign key id.
     */
    @Column(name = SchemaColumnConstantName.C_TIME_TABLE)
    private String timetable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_TIME_TABLE,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SLOT_REF_TIME_TABLE))
    private TimeTable timeTableRef;

    /* ==================================================================
     * Subject — codifiable → write column String, ref targets C_CODE
     * ================================================================== */

    /**
     * Write-side of the {@code subject} link: the business code of the
     * {@link Subject}. {@code Subject} implements {@code ICodeAssignable}, so
     * the FK targets its {@code C_CODE} column.
     * <p>
     * Example: {@code "MATH-G10"}.
     */
    @Column(name = SchemaColumnConstantName.C_SUBJECT, length = SchemaConstantSize.CODE)
    private String subject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_SUBJECT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SLOT_REF_SUBJECT))
    private Subject subjectRef;

    @Column(name = SchemaColumnConstantName.C_TEACHING_REQUIREMENT, length = SchemaConstantSize.CODE)
    private String teachingRequirement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_TEACHING_REQUIREMENT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SLOT_REF_TEACHING_REQUIREMENT))
    private TeachingRequirement teachingRequirementRef;

    /* ==================================================================
     * Teacher — codifiable → write column String, ref targets C_CODE
     * ================================================================== */

    /**
     * Write-side of the {@code teacher} link: the business code of the
     * {@link Teacher}. {@code Teacher} implements {@code ICodeAssignable}, so
     * the FK targets its {@code C_CODE} column.
     * <p>
     * Example: {@code "TCH-2024-00087"}.
     */
    @Column(name = SchemaColumnConstantName.C_TEACHER, length = SchemaConstantSize.CODE)
    private String teacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_TEACHER,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SLOT_REF_TEACHER))
    private Teacher teacherRef;

    /* ==================================================================
     * Room — codifiable → write column String, ref targets C_CODE
     * ================================================================== */

    /**
     * Write-side of the {@code room} link: the business code of the room.
     * {@link Room} implements {@code ICodeAssignable}, so the FK targets its
     * {@code C_CODE} column.
     * <p>
     * Example: {@code "ROOM-A101"}.
     */
    @Column(name = SchemaColumnConstantName.C_ROOM, length = SchemaConstantSize.CODE)
    private String room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_ROOM,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_SLOT_REF_ROOM))
    private Room roomRef;

    @Column(name = SchemaColumnConstantName.C_PLAN_TASK_ID, length = 128)
    private String planTaskId;

    @ColumnDefault("false")
    @Column(name = SchemaColumnConstantName.C_SLOT_LOCKED, nullable = false)
    private boolean locked;

    @Column(name = SchemaColumnConstantName.C_SLOT_LOCKED_BY, length = 128)
    private String lockedBy;

    @Column(name = SchemaColumnConstantName.C_SLOT_LOCKED_AT)
    private Instant lockedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_SLOT_SOURCE, length = 16)
    private TimetableSlotSource source;
}