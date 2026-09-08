package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumClassStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolClassDto {

    private Long id;
    private String name;                // e.g., "6A", "Seconde 1"
    private String level;               // e.g., "6ème", "5ème"
    private String schoolYear;          // e.g., "2025-2026"
    private String section;             // e.g., "Générale", "Technologique", "Sportive"
    private String description;
    private Integer maxStudents;        // Capacité maximale
    private IEnumClassStatus.Types status;

    // Relations (avec données dénormalisées pour l'affichage)
    private Integer studentCount;       // Nombre d'élèves inscrits
}