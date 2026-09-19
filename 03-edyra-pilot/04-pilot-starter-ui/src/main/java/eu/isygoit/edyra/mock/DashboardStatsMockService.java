package eu.isygoit.edyra.mock;

import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class DashboardStatsMockService implements DashboardService<DashboardStatsDto> {

    private final MockStore store;

    public DashboardStatsDto getDashboardStats() {
        long totalStudents = store.getStudents().size();
        long totalTeachers = store.getTeachers().size();
        long totalClasses = store.getSchoolClasses().size();
        long activeIncidents = store.getIncidents().stream()
                .filter(i -> i.getStatus() != null
                        && !"RESOLVED".equals(i.getStatus().name())
                        && !"CLOSED".equals(i.getStatus().name()))
                .count();
        double avgSuccess = store.getKpis().stream()
                .filter(k -> "Taux de réussite global".equals(k.getName()))
                .mapToDouble(k -> k.getCurrentValue()).findFirst().orElse(78.5);
        double attendance = store.getKpis().stream()
                .filter(k -> "Taux d'absentéisme".equals(k.getName()))
                .mapToDouble(k -> 100 - k.getCurrentValue()).findFirst().orElse(94.2);
        double budgetUsed = store.getBudgets().stream()
                .filter(b -> b.getExecutionRate() != null)
                .mapToDouble(b -> b.getExecutionRate().doubleValue()).average().orElse(62.3);

        return DashboardStatsDto.builder()
                .totalStudents(totalStudents)
                .totalTeachers(totalTeachers)
                .totalClasses(totalClasses)
                .averageSuccessRate(avgSuccess)
                .attendanceRate(attendance)
                .pendingTasks(12)
                .budgetUsedPercentage(budgetUsed)
                .activeIncidents(activeIncidents)
                .build();
    }
}