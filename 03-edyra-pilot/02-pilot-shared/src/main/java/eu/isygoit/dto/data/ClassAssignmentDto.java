package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassAssignmentDto {

    private Long id;
    private Long classId;
    private Long teacherId;
    private Long subjectId;
    private Long roomId;                // Salle attribuée pour cette matière
    private Integer weeklyHours;        // Heures par semaine pour cette matière dans cette classe
    private String status;              // ACTIVE, SUSPENDED, FINISHED

    // Données dénormalisées pour l'affichage
    private String teacherName;
    private String subjectName;
    private String roomName;
    private List<TimeSlotDto> timeSlots; // Créneaux horaires
}