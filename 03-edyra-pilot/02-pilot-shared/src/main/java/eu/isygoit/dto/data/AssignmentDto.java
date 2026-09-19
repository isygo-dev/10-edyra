package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentDto extends AuditableIdAssignableDto<Long> {

    private Long id;

    /**
     * Write-side of the {@code enrollment} link — id of the parent
     * {@code Enrollment} (non-codifiable).
     */
    private Long enrollment;

    /**
     * Write-side of the {@code schoolClass} link — business code of the
     * {@code SchoolClass} (codifiable).
     */
    private String schoolClass;

    /**
     * Read-only, resolved display name of the school class.
     */
    private String schoolClassName;

    private LocalDate assignmentDate;
    private LocalDate endDate;           // null si encore affectée
    private IEnumAssignmentStatus.Types status;
}