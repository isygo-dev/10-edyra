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
public class StaffStatsDto {
    private long totalStaff;
    private long totalTeachers;
    private List<DepartmentWorkload> workloadByDepartment;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentWorkload {
        private String department;
        private double averageHoursPerWeek;
    }
}
