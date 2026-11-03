package eu.isygoit.dto.data;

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
public class PedagogicalReviewDto {
    private String periodCode;
    private String schoolLevelCode;
    private String classCode;
    private String subjectCode;
    private int studentCount;
    private int expectedStudentCount;
    private boolean resultsComplete;
    private String completenessReason;
    private BigDecimal average;
    private BigDecimal passRate;
    private String gradingPolicy;
    private boolean comparable;
    private String comparisonReason;
    private String comparedPeriodCode;
    private BigDecimal comparedAverage;
    private BigDecimal averageChange;
    private List<ExternalBenchmarkDto> externalBenchmarks;
    private List<ImprovementActionDto> improvementActions;
}
