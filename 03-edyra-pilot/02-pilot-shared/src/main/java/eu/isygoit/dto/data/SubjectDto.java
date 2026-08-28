package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectDto {

    private Long id;
    private String name;                // e.g., "Mathématiques"
    private String code;                // e.g., "MATH"
    private String description;
    private Integer weeklyHours;        // Nombre d'heures par semaine (référence)
    private Integer coefficient;        // coefficient dans la moyenne générale
    private String category;            // e.g. "Scientifique", "Littéraire", "Sportive"
    private SubjectStatus status;

    public enum SubjectStatus {
        ACTIVE, ARCHIVED
    }
}