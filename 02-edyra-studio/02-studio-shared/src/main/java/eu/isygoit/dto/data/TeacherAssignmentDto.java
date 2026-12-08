package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.enums.IEnumAssignmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Homework published to a class. Never confuse with PILOT's enrollment {@code Assignment}. Publish-only in release 1:
 * students do not submit work through this record.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAssignmentDto {

    private Long id;
    private String title;
    private String instructions;
    private IEnumAssignmentType.Types type;
    private String classCode;
    private String className;
    private String subjectCode;
    private String subjectName;
    private LocalDate assignedDate;
    private LocalDateTime dueDate;
    private Integer estimatedMinutes;
    private IEnumAssignmentStatus.Types status;
    private Long deliveryId;
    private LocalDateTime publishedAt;
    private LocalDateTime previousDueDate;
    private String cancellationReason;
    private Long version;
}
