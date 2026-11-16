package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAcademicPeriodStatus;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicPeriodMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;
    private IEnumAcademicPeriodType.Types type;
    private LocalDate startDate;
    private LocalDate endDate;
    private IEnumAcademicPeriodStatus.Types status;

    /**
     * Write-side of the school year link — business code of the
     * {@link eu.isygoit.model.SchoolYear} (codifiable).
     */
    private String schoolYear;
}