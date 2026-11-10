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

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherPlanningProfileDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String teacher;
    private String schoolYear;
    private Integer maxWeeklyMinutes;
    private Integer maxDailyMinutes;
    private Integer maxDaysPerWeek;
    private Integer maxConsecutiveSessions;

    @Builder.Default
    private List<WorkingDay> workingDays = new ArrayList<>();

    @Builder.Default
    private List<WeeklyRule> weeklyRules = new ArrayList<>();

    @Builder.Default
    private List<DatedUnavailability> datedUnavailabilities = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkingDay {
        private String weekPattern;
        private DayOfWeek dayOfWeek;
        private Boolean working;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeeklyRule {
        private String weekPattern;
        private DayOfWeek dayOfWeek;
        private LocalTime startTime;
        private LocalTime endTime;
        private TimeRuleType type;
        private Integer weight;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DatedUnavailability {
        private LocalDate dateFrom;
        private LocalDate dateUntil;
        private LocalTime startTime;
        private LocalTime endTime;
    }

    public enum TimeRuleType {
        UNAVAILABLE,
        PREFERRED
    }
}
