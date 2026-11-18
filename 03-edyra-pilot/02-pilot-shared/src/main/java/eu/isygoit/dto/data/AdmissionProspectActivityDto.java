package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumProspectActivityType;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectActivityDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String tenant;

    /** Exactly one of prospectId / groupId is set. */
    private Long prospectId;
    private Long groupId;

    private IEnumProspectActivityType.Types activityType;

    private String subject;
    private String content;
    private LocalDateTime occurredAt;
}