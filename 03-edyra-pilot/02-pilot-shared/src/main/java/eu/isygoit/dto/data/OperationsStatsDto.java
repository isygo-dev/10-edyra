package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperationsStatsDto {
    private Double roomUtilizationRate;
    private long activeProjects;
    private Double averageProjectProgress;
    private List<RecentActivity> recentActivities;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentActivity {
        private String actor;
        private String action;
        private String description;
        private java.time.LocalDateTime occurredAt;
    }
}
