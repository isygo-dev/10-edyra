package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumLessonPlanStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * A reusable lesson preparation. It is not a dated lesson and carries no roster. Subject and level are PILOT codes.
 * {@code version} must be sent back unchanged on update (optimistic locking).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherLessonPlanDto {

    private Long id;
    private String title;
    private String subjectCode;
    private String subjectName;
    private String levelCode;
    private String objectives;
    /**
     * Free-text notes about the sequence (kept for plans written before steps existed).
     */
    private String sequence;
    /**
     * The steps of the lesson, in order; never null.
     */
    private java.util.List<TeacherLessonPlanStepDto> steps;
    private String materials;
    private String differentiation;
    private Integer durationMinutes;
    private IEnumLessonPlanStatus.Types status;
    private Long sourcePlanId;
    private Long version;
    private LocalDateTime createDate;
    private LocalDateTime updateDate;
}
