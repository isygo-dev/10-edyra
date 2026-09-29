package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumRiskAssessmentStatus;
import eu.isygoit.enums.IEnumRiskLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessmentMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String name;
    private IEnumRiskLevel.Types riskLevel;
    private String category;
    private LocalDate assessmentDate;
    private LocalDate reviewDate;
    private String responsible;
    private IEnumRiskAssessmentStatus.Types status;
}
