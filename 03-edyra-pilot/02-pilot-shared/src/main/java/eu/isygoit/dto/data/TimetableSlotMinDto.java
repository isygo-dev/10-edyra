package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.TimetableSlotSource;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableSlotMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String title;
    private String location;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer expectedHeadcount;
    private IEnumTimeSlotStatus.Types status;
    private String timetable;
    private String weekPattern;
    private String subject;
    private String teacher;
    private String teachingRequirement;
    private String room;
    private String planTaskId;
    private boolean locked;
    private String lockedBy;
    private Instant lockedAt;
    private TimetableSlotSource source;
}
