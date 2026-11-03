package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalBenchmarkDto {
    private String evaluationKey;
    private BigDecimal score;
    private String source;
    private String sourceUrl;
    private LocalDate referenceDate;
}
