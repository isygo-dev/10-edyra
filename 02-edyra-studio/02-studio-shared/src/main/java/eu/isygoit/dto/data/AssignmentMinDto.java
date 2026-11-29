package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private Long enrollment;
    private String schoolClass;
    private String schoolClassName;
    /**
     * Name of the school level of the class (read-only).
     */
    private String schoolLevelName;
    private LocalDate assignmentDate;
    private LocalDate endDate;
    private IEnumAssignmentStatus.Types status;
}
