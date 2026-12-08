package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumTeacherAbsenceCategory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAbsenceRequestCreateDto {

    @NotNull
    private LocalDate dateFrom;
    @NotNull
    private LocalDate dateUntil;
    @NotNull
    private IEnumTeacherAbsenceCategory.Types category;
    @Size(max = 500)
    private String note;
    @Size(max = 2000)
    private String coverWork;
}
