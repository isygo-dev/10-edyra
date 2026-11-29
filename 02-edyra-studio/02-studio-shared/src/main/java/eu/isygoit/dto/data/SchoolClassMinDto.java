package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumClassStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolClassMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;
    private String section;
    private Integer maxStudents;
    private String homeRoom;
    private IEnumClassStatus.Types status;

    /**
     * Write-side of the {@code level} link — business code of the
     * {@link eu.isygoit.model.SchoolLevel} (codifiable).
     */
    private String schoolLevel;

    /**
     * Write-side of the {@code schoolYear} link — business code of the
     * {@link eu.isygoit.model.SchoolYear} (codifiable).
     */
    private String schoolYear;

    /**
     * Number of enrolled students (denormalised for display only).
     */
    private Integer studentCount;
}