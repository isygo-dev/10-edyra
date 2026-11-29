package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedagogicalAssessmentCreateDto {
    private String periodCode;
    private String schoolLevelCode;
    private String classCode;
    private String subjectCode;
    private String comparisonKey;
    private String name;
    private BigDecimal maximumScore;
    private BigDecimal weight;
    private Long gradingPolicyId;
    private BigDecimal benchmarkScore;
    private String benchmarkSource;
    private String benchmarkSourceUrl;
    private LocalDate benchmarkReferenceDate;
}
