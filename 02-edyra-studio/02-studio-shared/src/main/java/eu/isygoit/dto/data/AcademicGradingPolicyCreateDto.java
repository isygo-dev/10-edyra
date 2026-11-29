package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumGradingAggregationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicGradingPolicyCreateDto {
    private String name;
    private BigDecimal scaleMaximum;
    private BigDecimal passThreshold;
    private IEnumGradingAggregationMethod.Types aggregationMethod;
}
