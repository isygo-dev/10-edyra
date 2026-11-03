package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImprovementActionCreateDto {
    private String baselinePeriodCode;
    private String reevaluationPeriodCode;
    private String schoolLevelCode;
    private String classCode;
    private String subjectCode;
    private String responsibleStaffCode;
    private String actionText;
}
