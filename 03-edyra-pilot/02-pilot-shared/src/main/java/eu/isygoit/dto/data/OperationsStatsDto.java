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
    private double roomUtilizationRate;
    private long activeProjects;
    private double averageProjectProgress;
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
