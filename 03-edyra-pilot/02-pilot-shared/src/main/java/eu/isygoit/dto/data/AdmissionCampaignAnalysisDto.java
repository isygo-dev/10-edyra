package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAdmissionStage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionCampaignAnalysisDto {
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String cohort;
    private long population;

    @Builder.Default
    private List<CampaignSourceFunnel> breakdown = new ArrayList<>();

    private boolean financialMetricsAvailable;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CampaignSourceFunnel {
        private String cohort;
        private String source;
        private String campaign;
        private long prospectCount;

        @Builder.Default
        private List<StageMetric> stages = new ArrayList<>();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageMetric {
        private IEnumAdmissionStage.Types stage;
        private long reachedCount;
        private Double conversionFromPreviousPercent;
    }
}
