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

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class TeacherWorkingDay {

    @Column(name = SchemaColumnConstantName.C_WEEK_PATTERN, length = 20, nullable = false)
    private String weekPattern;

    @Enumerated(EnumType.STRING)
    @Column(name = SchemaColumnConstantName.C_DAY_OF_WEEK, nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(name = SchemaColumnConstantName.C_WORKING, nullable = false)
    private Boolean working;
}
