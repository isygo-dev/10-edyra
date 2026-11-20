package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperationsStatsDto {
    public static final int DEFAULT_RECENT_ACTIVITIES_PAGE_SIZE = 6;
    public static final int MAX_RECENT_ACTIVITIES_PAGE_SIZE = 50;

    private Double roomUtilizationRate;
    private long activeProjects;
    private Double averageProjectProgress;
    private List<RecentActivity> recentActivities;
    private int recentActivitiesPage;
    private int recentActivitiesTotalPages;
    private long recentActivitiesTotalElements;
    private int recentActivitiesPageSize;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentActivity {
        private String actor;
        private String action;
        private String description;
        private LocalDateTime occurredAt;
        private List<String> targetGroups;
    }
}
