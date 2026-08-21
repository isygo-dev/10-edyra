package eu.isygoit.dto.data;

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
public class TimeSlotDto {

    private Long id;
    private Long assignmentId;          // Référence à ClassAssignment
    private DayOfWeek dayOfWeek;        // LUNDI, MARDI, ...
    private LocalTime startTime;
    private LocalTime endTime;
    private String roomId;              // Peut surcharger la salle par défaut
    private String status;              // PLANNED, CANCELLED, COMPLETED
}