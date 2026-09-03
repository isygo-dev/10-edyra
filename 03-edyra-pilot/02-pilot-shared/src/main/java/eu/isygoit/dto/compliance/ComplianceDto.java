package eu.isygoit.dto.compliance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for tracking general compliance status (GDPR, etc.).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceDto {
    private Long id;
    private String code;                // e.g., "GDPR-2025"
    private String name;                // e.g., "GDPR Compliance 2025"
    private String description;
    private ComplianceStatus status;    // COMPLIANT, NON_COMPLIANT, IN_PROGRESS, NOT_APPLICABLE
    private LocalDate assessmentDate;
    private LocalDate nextAssessmentDate;
    private String responsible;
    private String notes;

    public enum ComplianceStatus {
        COMPLIANT,
        NON_COMPLIANT,
        IN_PROGRESS,
        NOT_APPLICABLE
    }
}