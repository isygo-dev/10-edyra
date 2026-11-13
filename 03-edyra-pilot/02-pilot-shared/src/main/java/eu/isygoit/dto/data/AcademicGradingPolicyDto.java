package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import lombok.EqualsAndHashCode;
import eu.isygoit.enums.IEnumGradingAggregationMethod;
import eu.isygoit.enums.IEnumGradingPolicyState;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicGradingPolicyDto extends AuditableDto {
    private Long id;
    private Integer revision;
    private String name;
    private BigDecimal scaleMaximum;
    private BigDecimal passThreshold;
    private IEnumGradingAggregationMethod.Types aggregationMethod;
    private IEnumGradingPolicyState.Types state;
    private String submittedBy;
    private LocalDateTime submittedAt;
    private String approvedBy;
    private LocalDateTime approvedAt;
}
