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
public class TimetableSlotDto {

    private Long id;
    private Long timetableId;
    private DayOfWeek dayOfWeek;         // LUNDI, MARDI, ...
    private LocalTime startTime;         // 08:00
    private LocalTime endTime;           // 09:00
    private Long subjectId;              // Référence à la matière
    private String subjectName;          // Dénormalisé
    private Long teacherId;              // Référence à l'enseignant
    private String teacherName;          // Dénormalisé
    private Long roomId;                 // Référence à la salle
    private String roomName;             // Dénormalisé
    private String description;
    private SlotStatus status;

    public enum SlotStatus {
        SCHEDULED, CANCELLED, MOVED
    }
}