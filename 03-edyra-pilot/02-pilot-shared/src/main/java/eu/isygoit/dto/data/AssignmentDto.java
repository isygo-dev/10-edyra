package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAssignmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentDto {

    private Long id;
    private Long enrollmentId;
    private Long classId;
    private String className;
    private LocalDate assignmentDate;
    private LocalDate endDate;           // null si encore affectée
    private IEnumAssignmentStatus.Types status;
}