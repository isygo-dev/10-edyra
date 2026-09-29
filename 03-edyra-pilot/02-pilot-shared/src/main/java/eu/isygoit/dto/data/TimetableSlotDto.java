package eu.isygoit.dto.data;

import eu.isygoit.dto.common.DayTimeSlot;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableSlotDto extends TimetableSlotMinDto
        implements DayTimeSlot<LocalTime, IEnumTimeSlotStatus.Types> {

    private String description;
    private String owner;

    public int getDurationMinutes() {
        if (getStartTime() == null || getEndTime() == null) return 0;
        return (int) java.time.Duration.between(getStartTime(), getEndTime()).toMinutes();
    }
}