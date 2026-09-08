package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for security incidents.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentDto {

    private Long id;
    private String code;                // e.g., "INC-2025-001"
    private String title;
    private String description;
    private IEnumIncidentSeverity.Types severity;  // LOW, MEDIUM, HIGH, CRITICAL
    private IEnumIncidentStatus.Types status;      // REPORTED, INVESTIGATING, RESOLVED, CLOSED
    private LocalDateTime reportedDate;
    private LocalDateTime resolvedDate;
    private String reportedBy;
    private String assignedTo;
    private String resolutionNotes;

}