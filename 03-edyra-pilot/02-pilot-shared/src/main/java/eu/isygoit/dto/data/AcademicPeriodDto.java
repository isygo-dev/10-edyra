package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicPeriodDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;
    private IEnumAcademicPeriodType.Types type;   // was String
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean active;

    /**
     * Write-side of the school year link: the school year code
     * (e.g. {@code "SY2026"}). Set directly by the application when
     * creating / updating a class.
     */
    private String schoolYear;

    private List<AcademicPeriodLinkedFileDto> additionalFiles;
}