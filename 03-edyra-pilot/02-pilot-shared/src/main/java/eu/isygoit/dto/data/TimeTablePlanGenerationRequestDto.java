package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeTablePlanGenerationRequestDto {

    private String schoolYear;
    private String site;
    private String clientRef = UUID.randomUUID().toString();
}
