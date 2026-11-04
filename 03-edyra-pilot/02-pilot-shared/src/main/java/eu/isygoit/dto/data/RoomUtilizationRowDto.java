package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumRoomType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomUtilizationRowDto {

    private Long roomId;
    private String code;
    private String name;
    private IEnumRoomType.Types type;
    private IEnumRoomStatus.Types roomStatus;
    private Integer capacity;
    private String building;
    private String site;
    private String siteName;
    private List<String> equipment;
    private Boolean hasProjector;
    private Boolean hasWhiteboard;
    private Boolean hasWiFi;
    private long activeOccurrences;
    private BigDecimal activePlannedHours;
    private long draftOccurrences;
    private BigDecimal draftPlannedHours;
    private boolean plannedHoursAvailable;
    private BigDecimal availableHours;
    private BigDecimal activeTimeUtilizationPercent;
    private BigDecimal activeSeatHourUtilizationPercent;
    private boolean availabilityAvailable;
    private boolean timeUtilizationAvailable;
    private boolean seatHourUtilizationAvailable;
    private Boolean scheduledNow;
}
