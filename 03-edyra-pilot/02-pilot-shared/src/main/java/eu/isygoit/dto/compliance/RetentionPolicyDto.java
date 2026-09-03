package eu.isygoit.dto.compliance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for data retention and purging policies.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetentionPolicyDto {
    private Long id;
    private String code;                // e.g., "RET-STUDENT"
    private String name;                // e.g., "Student Data Retention"
    private String dataCategory;        // e.g., "STUDENT_RECORDS", "FINANCIAL"
    private Integer retentionYears;     // Number of years to keep data
    private Boolean autoPurge;          // Whether to auto-purge after retention period
    private String notes;
    private LocalDate effectiveDate;
    private Boolean active;
}