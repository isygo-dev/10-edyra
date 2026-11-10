package eu.isygoit.model;

import eu.isygoit.model.schema.SchemaColumnConstantName;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class TeacherWeeklyTimeRule {

    @Column(name = SchemaColumnConstantName.C_WEEK_PATTERN, length = 20, nullable = false)
    private String weekPattern;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_DAY_OF_WEEK, nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(name = SchemaColumnConstantName.C_START_TIME, nullable = false)
    private LocalTime startTime;

    @Column(name = SchemaColumnConstantName.C_END_TIME, nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_TIME_RULE_TYPE, nullable = false, length = 20)
    private Type type;

    @Column(name = SchemaColumnConstantName.C_PREFERENCE_WEIGHT)
    private Integer weight;

    public enum Type {
        UNAVAILABLE,
        PREFERRED
    }
}
