package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaConstantSize;
import eu.isygoit.model.schema.SchemaTableConstantName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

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
public class CalendarEvent extends AuditableEntity<Long> implements ITenantAssignable,
        DayTimeSlot<LocalDateTime, IEnumTimeSlotStatus.Types> ,
        IStatusAssignable<IEnumTimeSlotStatus.Types> {

    @Id
    @SequenceGenerator(name = "calendar_event_seq_generator", sequenceName = "calendar_event_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "calendar_event_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT, length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @Column(name = SchemaColumnConstantName.C_TITLE, nullable = false, length = 200)
    private String title;

    @Column(name = SchemaColumnConstantName.C_DESCRIPTION, length = SchemaConstantSize.DESCRIPTION)
    private String description;

    @Column(name = SchemaColumnConstantName.C_OWNER, length = 100)
    private String owner;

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

    @Column(name = SchemaColumnConstantName.C_LOCATION, length = 255)
    private String location;

    @Column(name = SchemaColumnConstantName.C_COLOR, length = 7)
    private String color;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_CALENDAR_EVENT_PARTICIPANTS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_EVENT))
    @Column(name = SchemaColumnConstantName.C_PARTICIPANT, length = 100)
    private List<String> participants;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_CALENDAR_EVENT_REMINDERS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_EVENT))
    @Column(name = SchemaColumnConstantName.C_REMINDER, length = 255)
    private List<String> reminders;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_CALENDAR_EVENT_DOCUMENTS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_EVENT))
    @Column(name = SchemaColumnConstantName.C_DOCUMENT_URL, length = 500)
    private List<String> documents;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_CATEGORY, length = IEnumEventCategory.STR_ENUM_SIZE, nullable = false)
    private IEnumEventCategory.Types category;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_STATUS, length = IEnumTimeSlotStatus.STR_ENUM_SIZE, nullable = false)
    private IEnumTimeSlotStatus.Types status;

    @Column(name = SchemaColumnConstantName.C_CREATED_BY, length = 100)
    private String createdBy;

    @Override
    public DayOfWeek getDayOfWeek() {
        return startTime.getDayOfWeek();
    }
}