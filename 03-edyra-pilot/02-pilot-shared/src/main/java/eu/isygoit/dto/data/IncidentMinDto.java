package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumIncidentSeverity;
import eu.isygoit.enums.IEnumIncidentStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String title;
    @NotBlank
    private String issuer;
    private IEnumIncidentSeverity.Types severity;
    private IEnumIncidentStatus.Types status;
    private LocalDateTime reportedDate;
    private String assignedTo;
}