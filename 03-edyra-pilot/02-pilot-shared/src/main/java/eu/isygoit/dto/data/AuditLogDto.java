package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAuditResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for audit log entries (access to sensitive data).
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String userId;              // Who performed the action
    private String userName;            // Denormalized name
    private String action;              // e.g., "VIEW_STUDENT_DATA", "EXPORT_REPORT"
    private String target;              // e.g., "Student: ID 12345"
    private LocalDateTime timestamp;
    private String ipAddress;
    private String userAgent;
    private IEnumAuditResult.Types result;              // SUCCESS, FAILURE
    private String details;
}