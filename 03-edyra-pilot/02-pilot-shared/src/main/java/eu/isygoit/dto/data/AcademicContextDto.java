package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAcademicDefaultReason;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * The school years and periods a user can work in, and the one to propose first.
 * <p>
 * The default is computed once, here, from the school's own dates, so every application proposes the same context.
 * {@link #defaultPeriodCode} is {@code null} when the whole school year is proposed.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicContextDto {

    /**
     * The date the default was computed for (server date).
     */
    private LocalDate today;
    /**
     * Most recent year first.
     */
    private List<AcademicYearContextDto> years;
    private String defaultYearCode;
    private String defaultPeriodCode;
    private IEnumAcademicDefaultReason.Types defaultReason;
}
