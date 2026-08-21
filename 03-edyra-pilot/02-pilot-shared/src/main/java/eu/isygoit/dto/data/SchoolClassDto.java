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
public class SchoolClassDto {

    private Long id;
    private String name;                // e.g., "6A", "Seconde 1"
    private String level;               // e.g., "6ème", "5ème"
    private String schoolYear;          // e.g., "2025-2026"
    private String section;             // e.g., "Générale", "Technologique", "Sportive"
    private String description;
    private Integer maxStudents;        // Capacité maximale
    private ClassStatus status;

    // Relations (avec données dénormalisées pour l'affichage)
    private Integer studentCount;       // Nombre d'élèves inscrits

    public enum ClassStatus {
        ACTIVE, ARCHIVED, GRADUATED
    }
}