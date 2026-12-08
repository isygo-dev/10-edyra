package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumLessonStepType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One step of a lesson plan. The order of the list is the order of the lesson.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherLessonPlanStepDto {

    private String title;
    private IEnumLessonStepType.Types activityType;
    private Integer minutes;
    private String description;
}
