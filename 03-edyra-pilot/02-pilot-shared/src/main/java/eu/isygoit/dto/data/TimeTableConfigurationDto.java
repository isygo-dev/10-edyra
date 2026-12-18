package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregate payload for a school's recurring timetable grid and dated calendar exceptions.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TimeTableConfigurationDto extends AuditableIdAssignableDto<Long> {

    private String code;
    private String name;
    private String schoolYear;
    private String site;
    private String timeZone;
    private Integer slotDurationMinutes;
    private Integer maxDailyAssessments;

    /**
     * Demand level of the generation, 1 (flexible) to 4 (strict); null means 2 (balanced).
     */
    private Integer generationLevel;

    /**
     * Reproducible (but less effective) search; null means false.
     */
    private Boolean generationReproducible;

    /**
     * Plan core load metric of the teachers' daily limit: TICKS, NET_TICKS or NET_TICKS_SPLIT; null means the
     * deployment default (TICKS).
     */
    private String teacherLoadMetric;

    @Builder.Default
    private List<DaySchedule> daySchedules = new ArrayList<>();

    @Builder.Default
    private List<CalendarException> exceptions = new ArrayList<>();

    public enum BreakType {
        LUNCH,
        RECESS,
        OTHER
    }

    public enum CalendarExceptionType {
        HOLIDAY,
        SCHOOL_CLOSED,
        SPECIAL_HOURS,
        PARTIAL_CLOSURE
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DaySchedule {
        private Long id;
        private String weekPattern;
        private DayOfWeek dayOfWeek;
        private Boolean active;
        private LocalTime startTime;
        private LocalTime endTime;
        private List<BreakPeriod> breaks = new ArrayList<>();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BreakPeriod {
        private LocalTime startTime;
        private LocalTime endTime;
        private BreakType type;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CalendarException {
        private Long id;
        private LocalDate exceptionDate;
        private CalendarExceptionType type;
        private LocalTime startTime;
        private LocalTime endTime;
        private String description;
    }
}
