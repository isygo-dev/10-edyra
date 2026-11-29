package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDto extends RoomMinDto {

    private String description;
    private List<String> equipment;
    private String floor;
    private String building;
    private Boolean hasProjector;
    private Boolean hasWhiteboard;
    private Boolean hasWiFi;
    private List<RoomAvailabilityPeriodDto> availabilityPeriods;
    private List<java.time.LocalDate> closedDates;
    private List<RoomClosedDateDto> schoolYearClosedDates;
}