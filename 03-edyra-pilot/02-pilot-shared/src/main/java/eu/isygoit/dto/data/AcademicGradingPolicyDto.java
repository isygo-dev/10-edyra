package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumGradingAggregationMethod;
import eu.isygoit.enums.IEnumGradingPolicyState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicGradingPolicyDto {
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
