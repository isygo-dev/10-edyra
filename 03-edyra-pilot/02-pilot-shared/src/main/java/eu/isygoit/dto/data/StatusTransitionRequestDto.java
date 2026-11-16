package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumStatusChangeReason;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request to move a student or an enrollment to another status through the workflow. The target is the name of a
 * constant of the status enum of the subject ({@code IEnumStudentStatus.Types} or
 * {@code IEnumEnrollmentStatus.Types}); the reason is mandatory for the statuses that require one.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusTransitionRequestDto {

    /**
     * Target status, e.g. {@code "CONFIRMED"}.
     */
    private String toStatus;

    /**
     * Coded reason, required when the target status requires one.
     */
    private IEnumStatusChangeReason.Types reason;

    /**
     * Free comment completing the reason.
     */
    private String comment;

    /**
     * Date the change takes effect; today when absent.
     */
    private LocalDate effectiveDate;
}
