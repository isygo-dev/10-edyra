package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDto {

    private Long id;
    private String name;                // e.g., "Salle 101"
    private String building;            // e.g., "Bâtiment A"
    private Integer capacity;
    private String type;                // e.g., "CLASSROOM", "LAB", "AMPHI", "SPORTS"
    private List<String> equipment;     // e.g., ["projecteur", "tableau interactif"]
    private String status;              // AVAILABLE, MAINTENANCE, UNAVAILABLE
    private String description;
}