package eu.isygoit.dto.data;

import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEventMinDto extends AuditableIdAssignableDto<Long>
        implements DayTimeSlot<LocalDateTime, IEnumTimeSlotStatus.Types> {

    private Long id;
    private String title;
    private String description;
    private String owner;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean allDay;
    private String location;
    private IEnumEventCategory.Types category;
    private IEnumTimeSlotStatus.Types status;

    private String color;

    @Override
    public DayOfWeek getDayOfWeek() {
        return getStartTime().getDayOfWeek();
    }
}
