package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumComplianceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;
    private IEnumComplianceStatus.Types status;
    private LocalDate assessmentDate;
    private LocalDate nextAssessmentDate;
    private String responsible;
}