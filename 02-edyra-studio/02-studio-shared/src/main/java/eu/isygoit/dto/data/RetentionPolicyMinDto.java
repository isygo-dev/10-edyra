package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RetentionPolicyMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;
    private String dataCategory;
    private Integer retentionYears;
    private IEnumEnabledBinaryStatus.Types status;
}