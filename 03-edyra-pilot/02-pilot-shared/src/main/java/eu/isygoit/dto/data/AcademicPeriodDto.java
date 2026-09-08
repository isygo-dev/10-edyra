package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicPeriodDto {

    private Long id;
    private String name;
    private String type;           // "TRIMESTER", "SEMESTER", "TERM"
    private LocalDate startDate;
    private LocalDate endDate;
    private Long schoolYearId;
    private Boolean active;
}