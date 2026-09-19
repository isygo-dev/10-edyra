package eu.isygoit.dto.data;

import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEventDto extends AuditableIdAssignableDto<Long>
        implements DayTimeSlot<LocalDateTime, IEnumTimeSlotStatus.Types> {

    private Long id;
    private String title;
    private String description;
    private String owner;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean allDay;
    private String location;
    private String color;
    private List<String> participants;
    private List<String> reminders;
    private List<String> documents;
    private IEnumEventCategory.Types category;
    private IEnumTimeSlotStatus.Types status;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Override
    public DayOfWeek getDayOfWeek() {
        return startTime.getDayOfWeek();
    }
}