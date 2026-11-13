package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumStatusChangeReason;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

/**
 * One entry of the status history of a student or an enrollment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusChangeDto {

    private Long id;

    /** {@code STUDENT} or {@code ENROLLMENT}. */
    private String subjectType;

    /** Business code of the student or the enrollment. */
    private String subjectCode;

    private String fromStatus;

    private String toStatus;

    private IEnumStatusChangeReason.Types reason;

    private String comment;

    /** Date the change took effect. */
    private LocalDate effectiveDate;

    /** User who made the change ({@code system} for changes caused by another status change). */
    private String changedBy;

    private Instant changedAt;
}
