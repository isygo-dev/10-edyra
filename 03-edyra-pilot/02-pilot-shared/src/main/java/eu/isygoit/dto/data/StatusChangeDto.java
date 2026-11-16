package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import eu.isygoit.enums.IEnumStatusChangeReason;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.time.LocalDate;

/**
 * One entry of the status history of a student or an enrollment.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StatusChangeDto extends AuditableDto {

    private Long id;

    /**
     * {@code STUDENT} or {@code ENROLLMENT}.
     */
    private String subjectType;

    /**
     * Business code of the student or the enrollment.
     */
    private String subjectCode;

    private String fromStatus;

    private String toStatus;

    private IEnumStatusChangeReason.Types reason;

    private String comment;

    /**
     * Date the change took effect.
     */
    private LocalDate effectiveDate;

    /**
     * User who made the change ({@code system} for changes caused by another status change).
     */
    private String changedBy;

    private Instant changedAt;
}
