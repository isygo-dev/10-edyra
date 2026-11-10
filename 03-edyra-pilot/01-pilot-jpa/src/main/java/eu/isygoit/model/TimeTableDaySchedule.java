package eu.isygoit.model;

import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.jakarta.AuditableEntity;
import eu.isygoit.model.schema.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A recurring day in a timetable week pattern. It deliberately has no calendar date.
 * The display order is Sunday through Saturday.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DynamicUpdate
@Entity
@Table(
        name = SchemaTableConstantName.T_TIME_TABLE_DAY_SCHEDULE,
        uniqueConstraints = @UniqueConstraint(
                name = SchemaUcConstantName.UC_TIME_TABLE_DAY_PATTERN_DAY,
                columnNames = {SchemaColumnConstantName.C_TENANT,
                        SchemaColumnConstantName.C_TIME_TABLE_CONFIGURATION,
                        SchemaColumnConstantName.C_WEEK_PATTERN,
                        SchemaColumnConstantName.C_DAY_OF_WEEK}),
        indexes = @Index(name = SchemaIndexConstantName.IDX_TIME_TABLE_DAY_PATTERN,
                columnList = SchemaColumnConstantName.C_TENANT + ","
                        + SchemaColumnConstantName.C_TIME_TABLE_CONFIGURATION + ","
                        + SchemaColumnConstantName.C_WEEK_PATTERN))
public class TimeTableDaySchedule extends AuditableEntity<Long> implements ITenantAssignable {

    @Id
    @SequenceGenerator(name = "timetable_day_schedule_seq_generator",
            sequenceName = "timetable_day_schedule_sequence", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_day_schedule_seq_generator")
    @Column(name = SchemaColumnConstantName.C_ID, updatable = false, nullable = false)
    private Long id;

    @ColumnDefault("'" + TenantConstants.DEFAULT_TENANT_NAME + "'")
    @Column(name = SchemaColumnConstantName.C_TENANT,
            length = SchemaConstantSize.TENANT, updatable = false, nullable = false)
    private String tenant;

    @NotBlank
    @Column(name = SchemaColumnConstantName.C_TIME_TABLE_CONFIGURATION,
            length = SchemaConstantSize.CODE, nullable = false)
    private String configuration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = SchemaColumnConstantName.C_TIME_TABLE_CONFIGURATION,
            referencedColumnName = SchemaColumnConstantName.C_CODE,
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIME_TABLE_DAY_REF_CONFIG))
    private TimeTableConfiguration configurationRef;

    @NotBlank
    @Builder.Default
    @ColumnDefault("'DEFAULT'")
    @Column(name = SchemaColumnConstantName.C_WEEK_PATTERN, length = 20, nullable = false)
    private String weekPattern = "DEFAULT";

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_DAY_OF_WEEK, nullable = false)
    private DayOfWeek dayOfWeek;

    @Builder.Default
    @NotNull
    @ColumnDefault("'true'")
    @Column(name = SchemaColumnConstantName.C_ACTIVE, nullable = false)
    private Boolean active = true;

    @Column(name = SchemaColumnConstantName.C_START_TIME)
    private LocalTime startTime;

    @Column(name = SchemaColumnConstantName.C_END_TIME)
    private LocalTime endTime;

    @ElementCollection
    @CollectionTable(name = SchemaTableConstantName.T_TIME_TABLE_BREAKS,
            joinColumns = @JoinColumn(name = SchemaColumnConstantName.C_DAY_SCHEDULE,
                    referencedColumnName = SchemaColumnConstantName.C_ID,
                    foreignKey = @ForeignKey(name = SchemaFkConstantName.FK_TIME_TABLE_BREAK_REF_DAY)))
    @OrderColumn(name = SchemaColumnConstantName.C_ORDER_INDEX)
    @Builder.Default
    @ToString.Exclude
    private List<TimeTableBreak> breaks = new ArrayList<>();

    /**
     * Sunday is zero, followed by Monday through Saturday.
     */
    @Transient
    public int getDayOrder() {
        return dayOfWeek == null ? -1 : dayOfWeek.getValue() % DayOfWeek.values().length;
    }

    @AssertTrue(message = "active day hours and breaks must form valid, non-overlapping intervals")
    public boolean isScheduleValid() {
        if (active == null || dayOfWeek == null || weekPattern == null || weekPattern.isBlank()) {
            return false;
        }
        List<TimeTableBreak> configuredBreaks = breaks == null ? List.of() : breaks;
        if (!active) {
            return startTime == null && endTime == null && configuredBreaks.isEmpty();
        }
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            return false;
        }

        LocalTime previousEnd = startTime;
        List<TimeTableBreak> orderedBreaks = new ArrayList<>(configuredBreaks);
        orderedBreaks.sort(Comparator.comparing(TimeTableBreak::getStartTime,
                Comparator.nullsFirst(Comparator.naturalOrder())));
        for (TimeTableBreak dayBreak : orderedBreaks) {
            if (dayBreak == null || dayBreak.getType() == null
                    || dayBreak.getStartTime() == null || dayBreak.getEndTime() == null
                    || !dayBreak.getStartTime().isBefore(dayBreak.getEndTime())
                    || dayBreak.getStartTime().isBefore(startTime)
                    || dayBreak.getEndTime().isAfter(endTime)
                    || dayBreak.getStartTime().isBefore(previousEnd)) {
                return false;
            }
            previousEnd = dayBreak.getEndTime();
        }
        return true;
    }
}
