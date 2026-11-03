package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedagogicalAssessmentDto {
    private Long id;
    private String periodCode;
    private String schoolLevelCode;
    private String classCode;
    private String subjectCode;
    private String comparisonKey;
    private String name;
    private BigDecimal maximumScore;
    private BigDecimal weight;
    private Long gradingPolicyId;
    private int recordedResultCount;
    private int expectedStudentCount;
}
