package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumProspectConsentType;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionProspectConsentEventDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String tenant;

    private Long prospectId;

    private IEnumProspectConsentType.Types consentType;

    private Boolean granted;
    private String channel;
    private String sourceIp;
    private LocalDateTime occurredAt;
}