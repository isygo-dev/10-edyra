package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomUtilizationReportDto {

    private LocalDate periodStart;
    private LocalDate periodEnd;
    private boolean siteFilterAvailable;
    private List<RoomUtilizationRowDto> rooms;
}
