package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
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
    private List<String> equipment;     // e.g., ["projecteur", "tableau interactif"]
    private String description;
    private String code;           // e.g. "R101", "AMPH-A"
    private IEnumRoomType.Types type;           // e.g. "Classe", "Amphithéâtre", "Laboratoire", "Salle informatique", "Salle de sport"
    private Integer capacity;      // nombre de places
    private String floor;          // e.g. "RDC", "1er étage"
    private String building;       // e.g. "Bâtiment A", "Bâtiment B"
    private Boolean hasProjector;
    private Boolean hasWhiteboard;
    private Boolean hasWiFi;
    private IEnumRoomStatus.Types status;
}