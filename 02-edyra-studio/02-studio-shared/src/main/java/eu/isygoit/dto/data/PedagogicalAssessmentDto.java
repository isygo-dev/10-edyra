package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PedagogicalAssessmentDto extends AuditableDto {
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
