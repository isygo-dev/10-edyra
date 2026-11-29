package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAuditResult;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String userName;
    private String action;
    private String target;
    private LocalDateTime timestamp;
    private IEnumAuditResult.Types result;
}
