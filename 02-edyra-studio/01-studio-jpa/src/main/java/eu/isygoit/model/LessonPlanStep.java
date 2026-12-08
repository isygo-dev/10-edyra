package eu.isygoit.model;

import eu.isygoit.enums.IEnumLessonStepType;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One step of a lesson plan, stored with the plan in its own ordered table.
 */
@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class LessonPlanStep {

    @Column(name = SchemaColumnConstantName.C_STEP_TITLE, length = 100, nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_ACTIVITY_TYPE, length = IEnumLessonStepType.STR_ENUM_SIZE, nullable = false)
    private IEnumLessonStepType.Types activityType;

    @Column(name = SchemaColumnConstantName.C_MINUTES)
    private Integer minutes;

    @Column(name = SchemaColumnConstantName.C_STEP_DESCRIPTION, length = 1000)
    private String description;
}
