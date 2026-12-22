package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAcademicPeriodStatus;
import eu.isygoit.enums.IEnumAcademicPeriodType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Minimal view of an academic period for a context selector.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicPeriodContextDto {

    private String code;
    private String name;
    private IEnumAcademicPeriodType.Types type;
    private LocalDate startDate;
    private LocalDate endDate;
    /**
     * {@code CLOSED} means results of this period are locked: screens must be read-only.
     */
    private IEnumAcademicPeriodStatus.Types status;
}
