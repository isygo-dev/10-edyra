package eu.isygoit.dto.data;

import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEventDto extends CalendarEventMinDto
        implements DayTimeSlot<LocalDateTime, IEnumTimeSlotStatus.Types> {

    private String description;
    private String owner;
    private String color;
    private List<String> participants;
    private List<String> reminders;
    private List<String> documents;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Override
    public DayOfWeek getDayOfWeek() {
        return getStartTime().getDayOfWeek();
    }
}