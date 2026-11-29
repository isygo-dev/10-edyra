package eu.isygoit.dto.data;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeTablePlanGenerationRequestDto {

    @NotBlank
    private String schoolYear;
    private String site;
    @NotBlank
    private String clientRef = UUID.randomUUID().toString();
    /**
     * Optional search time limit in seconds (default 600, kept between 10 and 3600): a longer search can give a
     * better timetable on a large school.
     */
    private Integer maxTimeSeconds;

    public TimeTablePlanGenerationRequestDto(String schoolYear, String site, String clientRef) {
        this(schoolYear, site, clientRef, null);
    }
}
