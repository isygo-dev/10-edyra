package eu.isygoit.dto.data;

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
public class ProjectDto {

    private Long id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private double budget;
    private String status;          // e.g., "PLANNED", "IN_PROGRESS", "COMPLETED", "ON_HOLD"
    private int progress;           // 0-100
    private String responsible;     // person in charge
    private List<MilestoneDto> milestones = new ArrayList<>();

    // Helper method to compute progress from milestones (if needed)
    public void updateProgressFromMilestones() {
        if (milestones == null || milestones.isEmpty()) {
            progress = 0;
            return;
        }
        long completed = milestones.stream().filter(MilestoneDto::isCompleted).count();
        progress = (int) ((double) completed / milestones.size() * 100);
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MilestoneDto {
        private String name;
        private LocalDate dueDate;
        private boolean completed;
        private String description;
    }
}