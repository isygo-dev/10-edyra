package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumSchoolYearStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * A school year with its periods (in chronological order) for a context selector.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicYearContextDto {

    private String code;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private IEnumSchoolYearStatus.Type status;
    /**
     * Periods of this year that subdivide it (full-year periods are not listed: "whole year" is the year itself).
     */
    private List<AcademicPeriodContextDto> periods;
}
