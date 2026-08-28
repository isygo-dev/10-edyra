package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableDto {

    private Long id;
    private String name;                 // e.g. "Emploi du temps - 6A - Semaine 1"
    private Long classId;                // Référence à la classe
    private String className;            // Dénormalisé pour l'affichage
    private LocalDate weekStartDate;     // Date de début de la semaine (lundi)
    private LocalDate weekEndDate;       // Date de fin (dimanche)
    @Builder.Default
    private List<TimetableSlotDto> slots = new ArrayList<>();
    private TimetableStatus status;

    private LocalDate startDate;         // Date de début de validité
    private LocalDate endDate;           // Date de fin (null si encore actif)
    private String description;          // Optionnel

    public enum TimetableStatus {
        ACTIVE, CLOSED, ARCHIVED
    }
}