package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumTimetableStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;

    /**
     * Write-side of the {@code schoolClass} link — business code of the
     * {@link eu.isygoit.model.SchoolClass} (codifiable).
     */
    private String schoolClass;

    private LocalDate startDate;
    private LocalDate endDate;
    private IEnumTimetableStatus.Types status;
}