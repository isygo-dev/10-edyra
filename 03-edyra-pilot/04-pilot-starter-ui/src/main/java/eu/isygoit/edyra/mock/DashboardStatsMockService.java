package eu.isygoit.edyra.mock;

import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.service.DashboardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service providing dashboard statistics.
 * In a real implementation, these would be aggregated from various services.
 */
@Slf4j
@Service
public class DashboardStatsMockService implements DashboardService<DashboardStatsDto> {

    /**
     * Returns aggregated dashboard statistics.
     *
     * @return DashboardStatsDto containing all KPIs
     */
    public DashboardStatsDto getDashboardStats() {
        // In real implementation: fetch from database/services
        return DashboardStatsDto.builder()
                .totalStudents(1250)
                .totalTeachers(85)
                .totalClasses(42)
                .averageSuccessRate(78.5)
                .attendanceRate(94.2)
                .pendingTasks(12)
                .budgetUsedPercentage(62.3)
                .activeIncidents(3)
                .build();
    }
}