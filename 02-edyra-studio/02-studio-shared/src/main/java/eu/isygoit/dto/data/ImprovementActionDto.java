package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumImprovementActionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImprovementActionDto {
    private Long id;
    private String baselinePeriodCode;
    private String reevaluationPeriodCode;
    private String schoolLevelCode;
    private String classCode;
    private String subjectCode;
    private String responsibleStaffCode;
    private String actionText;
    private BigDecimal baselineAverage;
    private BigDecimal reevaluationAverage;
    private BigDecimal reevaluationChange;
    private String reevaluationComparisonReason;
    private IEnumImprovementActionStatus.Types status;
}
