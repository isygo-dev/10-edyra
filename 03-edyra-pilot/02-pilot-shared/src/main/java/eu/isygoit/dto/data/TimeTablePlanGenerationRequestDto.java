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
     * Optional search time limit in seconds (default depends on the level, kept between 10 and 3600): a longer
     * search can give a better timetable on a large school.
     */
    private Integer maxTimeSeconds;
    /**
     * No time limit chosen by the school: the search may run up to the maximum the Plan service allows (the server
     * then replaces {@link #maxTimeSeconds} with that maximum). The calculation can still be cancelled at any time.
     */
    private Boolean unlimitedTime;

    public TimeTablePlanGenerationRequestDto(String schoolYear, String site, String clientRef) {
        this(schoolYear, site, clientRef, null, null);
    }

    public TimeTablePlanGenerationRequestDto(String schoolYear, String site, String clientRef,
                                             Integer maxTimeSeconds) {
        this(schoolYear, site, clientRef, maxTimeSeconds, null);
    }

    public boolean isUnlimited() {
        return Boolean.TRUE.equals(unlimitedTime);
    }
}
