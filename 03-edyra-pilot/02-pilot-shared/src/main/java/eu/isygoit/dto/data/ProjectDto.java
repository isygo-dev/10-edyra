package eu.isygoit.dto.data;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDto extends ProjectMinDto {

    private String description;

    @Builder.Default
    private List<MilestoneDto> milestones = new ArrayList<>();

    public void updateProgressFromMilestones() {
        if (milestones == null || milestones.isEmpty()) {
            setProgress(0);
            return;
        }
        long completed = milestones.stream().filter(MilestoneDto::isCompleted).count();
        setProgress((int) ((double) completed / milestones.size() * 100));
    }
}