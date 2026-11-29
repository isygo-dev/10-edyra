package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyBriefItemDto {

    private String sourceType;
    private String sourceCode;
    private Long sourceId;
    private String title;
    private String status;
    private String priority;
    private String responsible;
    private LocalDate targetDate;
    private LocalTime targetTime;
    private String sourceRoute;
}
