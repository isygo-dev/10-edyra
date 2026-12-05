package eu.isygoit.model;

import eu.isygoit.annotation.Criteria;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumEventPriority;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaFkConstantName;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.validator.constraints.Length;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(name = SchemaTableConstantName.T_CALENDAR_EVENT)
public class CalendarEvent extends AuditableEntity<Long> implements ITenantAssignable, ICodeAssignable,
        DayTimeSlot<LocalDateTime, IEnumTimeSlotStatus.Types>,
        IMultiFileEntity<CalendarEventLinkedFile>,
        IStatusAssignable<IEnumTimeSlotStatus.Types> {

    @Id
    @SequenceGenerator(name = "calendar_event_seq_generator", sequenceName = "calendar_event_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "calendar_event_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @Length(max = SchemaConstantSize.CODE)
    //@Convert(converter = LowerCaseConverter.class)
    @Criteria
    @Column(name = SchemaColumnConstantName.C_CODE, length = SchemaConstantSize.CODE, updatable = false, nullable = false)
    private String code;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    // ── Core ─────────────────────────────────────────────────────────────
    @Column(name = SchemaColumnConstantName.C_TITLE, nullable = false, length = 200)
    private String title;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY,
            length = IEnumEventCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumEventCategory.Types category;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS,
            length = IEnumTimeSlotStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTimeSlotStatus.Types status;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_PRIORITY, length = IEnumEventPriority.STR_ENUM_SIZE)
    private IEnumEventPriority.Types priority;


    @Column(name = SchemaColumnConstantName.C_OWNER, length = 100)
    private String owner;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = SchemaColumnConstantName.C_OWNER,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_CAL_EVENT_REF_OWNER_STAFF)
    )
    private Staff ownerRef;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_START_TIME, nullable = false)
    private LocalDateTime startTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_END_TIME)
    private LocalDateTime endTime;

    @Builder.Default
    @ColumnDefault("'false'")
    @Column(name = SchemaColumnConstantName.C_ALL_DAY, nullable = false)
    private Boolean allDay = false;

    @Column(name = SchemaColumnConstantName.C_RECURRENCE_RULE, length = 500)
    private String recurrenceRule;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = SchemaColumnConstantName.C_RECURRENCE_END)
    private LocalDateTime recurrenceEnd;

    // ── Location / logistics ─────────────────────────────────────────────
    @Column(name = SchemaColumnConstantName.C_LOCATION, length = 255)
    private String location;

    @Column(name = SchemaColumnConstantName.C_EVENT_CLASS_CODE, length = SchemaConstantSize.CODE)
    private String classCode;

    @Column(name = SchemaColumnConstantName.C_EVENT_ROOM_CODE, length = SchemaConstantSize.CODE)
    private String roomCode;

    @Column(name = SchemaColumnConstantName.C_VIDEO_CONFERENCE_URL, length = 500)
    private String videoConferenceUrl;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_CALENDAR_EVENT_PARTICIPANTS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_EVENT))
    @Column(name = SchemaColumnConstantName.C_PARTICIPANT, length = 100)
    private List<String> participants;

    @Column(name = SchemaColumnConstantName.C_COLOR, length = 7)
    private String color;

    // ── Cancellation : portée par status = CANCELLED ─────────────────────
    // (plus de booléen `cancelled` redondant)
    @Column(name = SchemaColumnConstantName.C_CANCELLATION_REASON, length = 500)
    private String cancellationReason;
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = SchemaColumnConstantName.C_CALENDAR_EVENT,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_ADD_FILES_REF_CALENDAR_EVENT))
    private List<CalendarEventLinkedFile> additionalFiles;

    @Override
    public DayOfWeek getDayOfWeek() {
        return startTime.getDayOfWeek();
    }

    public boolean getRecurring() {
        return recurrenceRule != null && !recurrenceRule.isEmpty();
    }
}