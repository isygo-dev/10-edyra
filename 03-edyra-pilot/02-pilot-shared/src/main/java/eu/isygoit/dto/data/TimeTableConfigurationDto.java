package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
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

    @Builder.Default
    private List<DaySchedule> daySchedules = new ArrayList<>();

    @Builder.Default
    private List<CalendarException> exceptions = new ArrayList<>();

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

    public enum BreakType {
        LUNCH,
        RECESS,
        OTHER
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

    public enum CalendarExceptionType {
        HOLIDAY,
        SCHOOL_CLOSED,
        SPECIAL_HOURS,
        PARTIAL_CLOSURE
    }
}
