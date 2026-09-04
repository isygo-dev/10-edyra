package eu.isygoit.dto.data;

import eu.isygoit.dto.common.DayTimeSlot;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableSlotDto implements DayTimeSlot<LocalTime> {

    private Long id;
    private String description;
    private String owner;
    private String location;

    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;

    private SlotStatus status;

    private Long timetableId;
    private Long subjectId;
    private Long teacherId;
    private Long roomId;

    // Calculé pour l'affichage
    public int getDurationMinutes() {
        if (startTime == null || endTime == null) return 0;
        return (int) java.time.Duration.between(startTime, endTime).toMinutes();
    }

    public enum SlotStatus {
        SCHEDULED, CANCELLED, MOVED
    }
}