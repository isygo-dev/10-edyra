package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentDto {

    private Long id;
    private Long enrollmentId;
    private Long classId;
    private String className;
    private LocalDate assignmentDate;
    private LocalDate endDate;           // null si encore affectée
    private AssignmentStatus status;

    public enum AssignmentStatus {
        PROVISIONAL,    // Affectation provisoire (en attente de validation)
        DEFINITIVE,     // Affectation définitive
        TRANSFERRED,    // L'élève a été transféré vers une autre classe
        ENDED           // L'affectation est terminée (fin d'année ou départ)
    }
}