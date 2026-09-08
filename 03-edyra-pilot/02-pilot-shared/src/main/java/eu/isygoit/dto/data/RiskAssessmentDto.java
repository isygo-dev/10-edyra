package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumRiskAssessmentStatus;
import eu.isygoit.enums.IEnumRiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for risk assessments (e.g., data breach risks).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessmentDto {
    private Long id;
    private String name;                // e.g., "Data Breach Risk Assessment 2025"
    private IEnumRiskLevel.Types riskLevel;        // LOW, MEDIUM, HIGH, CRITICAL
    private String category;            // e.g., "CYBERSECURITY", "PHYSICAL"
    private String description;
    private LocalDate assessmentDate;
    private LocalDate reviewDate;
    private String mitigationPlan;
    private String responsible;
    private IEnumRiskAssessmentStatus.Types status;              // OPEN, IN_PROGRESS, CLOSED
    private String notes;
}